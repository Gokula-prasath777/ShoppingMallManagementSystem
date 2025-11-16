import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.DecimalFormat;

public class ProductsManagement extends Frame {
    private List productsList;
    private TextField nameField, priceField, quantityField;
    private Choice shopChoice;
    private Label messageLabel;

    private static final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final DecimalFormat PRICE_FORMAT = new DecimalFormat("#,##0.00");

    public ProductsManagement() {
        setTitle("Products Management");
        setSize(1100, 700);
        setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout(20, 20));

        // Header with search and add button
        Panel header = UIConstants.createCard(new BorderLayout(15, 0));
        
        // Left side with title and search
        Panel leftSide = new Panel(new BorderLayout(15, 0));
        leftSide.setBackground(Color.WHITE);
        
        Label title = new Label("Products Management");
        title.setFont(TITLE_FONT);
        title.setForeground(UIConstants.PRIMARY_DARK);
        leftSide.add(title, BorderLayout.WEST);
        
        Panel searchBox = new Panel(new BorderLayout(5, 0));
        searchBox.setBackground(Color.WHITE);
        Label searchIcon = new Label("🔍");
        searchBox.add(searchIcon, BorderLayout.WEST);
        
        TextField searchField = new TextField();
        searchField.addTextListener(e -> filterProducts(searchField.getText()));
        searchBox.add(searchField, BorderLayout.CENTER);
        
        leftSide.add(searchBox, BorderLayout.CENTER);
        header.add(leftSide, BorderLayout.WEST);

        // Add New Product button on right
        Button addBtn = UIConstants.createStyledButton("+ Add New Product");
        header.add(addBtn, BorderLayout.EAST);
        
        add(header, BorderLayout.NORTH);

        // Main content
        Panel mainContent = new Panel(new GridLayout(1, 2, 20, 0));
        mainContent.setBackground(BACKGROUND_COLOR);
        
        // Products list card
        Panel leftPanel = UIConstants.createCard(new BorderLayout(10, 10));
        Label productsTitle = new Label("Product List");
        productsTitle.setFont(UIConstants.HEADING_FONT);
        productsTitle.setForeground(UIConstants.PRIMARY_DARK);
        leftPanel.add(productsTitle, BorderLayout.NORTH);
        
        productsList = new List();
        productsList.addItemListener(e -> loadProductDetails());
        leftPanel.add(productsList, BorderLayout.CENTER);
        mainContent.add(leftPanel);

        // Product details card
        Panel rightPanel = UIConstants.createCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.weightx = 1.0;
        
        Label detailsTitle = new Label("Product Details");
        detailsTitle.setFont(UIConstants.HEADING_FONT);
        detailsTitle.setForeground(UIConstants.PRIMARY_DARK);
        gbc.gridwidth = 2;
        gbc.gridy = 0;
        rightPanel.add(detailsTitle, gbc);

        // Product Name
        gbc.gridy++;
        gbc.gridwidth = 1;
        Label nameLabel = new Label("Product Name:");
        nameLabel.setFont(UIConstants.NORMAL_FONT);
        rightPanel.add(nameLabel, gbc);
        
        nameField = UIConstants.createStyledField(20);
        gbc.gridx = 1;
        rightPanel.add(nameField, gbc);

        // Price
        gbc.gridy++;
        gbc.gridx = 0;
        Label priceLabel = new Label("Price:");
        priceLabel.setFont(UIConstants.NORMAL_FONT);
        rightPanel.add(priceLabel, gbc);
        
        priceField = UIConstants.createStyledField(10);
        gbc.gridx = 1;
        rightPanel.add(priceField, gbc);

        // Quantity
        gbc.gridy++;
        gbc.gridx = 0;
        Label qtyLabel = new Label("Quantity:");
        qtyLabel.setFont(UIConstants.NORMAL_FONT);
        rightPanel.add(qtyLabel, gbc);
        
        quantityField = UIConstants.createStyledField(10);
        gbc.gridx = 1;
        rightPanel.add(quantityField, gbc);

        // Shop
        gbc.gridy++;
        gbc.gridx = 0;
        Label shopLabel = new Label("Shop:");
        shopLabel.setFont(UIConstants.NORMAL_FONT);
        rightPanel.add(shopLabel, gbc);
        
        shopChoice = new Choice();
        gbc.gridx = 1;
        rightPanel.add(shopChoice, gbc);

        // Buttons panel
        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        Button updateBtn = UIConstants.createStyledButton("💾 Update");
        Button deleteBtn = UIConstants.createStyledButton("🗑️ Delete");
        Button clearBtn = UIConstants.createStyledButton("❌ Clear");

        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        rightPanel.add(buttonPanel, gbc);

        // Message label
        messageLabel = new Label("", Label.CENTER);
        messageLabel.setForeground(UIConstants.ERROR);
        gbc.gridy++;
        rightPanel.add(messageLabel, gbc);

        mainContent.add(rightPanel);
        add(mainContent, BorderLayout.CENTER);

        // Add button actions
        addBtn.addActionListener(e -> addProduct());
        updateBtn.addActionListener(e -> updateProduct());
        deleteBtn.addActionListener(e -> deleteProduct());
        clearBtn.addActionListener(e -> clearFields());

        // Window closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        loadShops();
        loadProducts();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadShops() {
        try (Connection conn = DBConnect.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT shop_id, shop_name FROM shops ORDER BY shop_name")) {
            
            shopChoice.removeAll();
            while (rs.next()) {
                shopChoice.add(rs.getString("shop_name") + " (ID: " + rs.getInt("shop_id") + ")");
            }
        } catch (SQLException e) {
            messageLabel.setText("Error loading shops: " + e.getMessage());
        }
    }

    private void loadProducts() {
        try (Connection conn = DBConnect.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT p.*, s.shop_name FROM products p " +
                     "LEFT JOIN shops s ON p.shop_id = s.shop_id " +
                     "ORDER BY p.product_name")) {
            
            productsList.removeAll();
            while (rs.next()) {
                String shopName = rs.getString("shop_name");
                productsList.add(String.format("%s - ₹%s (Stock: %d) [ID: %d]",
                    rs.getString("product_name"),
                    PRICE_FORMAT.format(rs.getDouble("price")),
                    rs.getInt("quantity"),
                    rs.getInt("product_id")));
            }
        } catch (SQLException e) {
            messageLabel.setText("Error loading products: " + e.getMessage());
        }
    }

    private void filterProducts(String searchTerm) {
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT p.*, s.shop_name FROM products p " +
                     "LEFT JOIN shops s ON p.shop_id = s.shop_id " +
                     "WHERE LOWER(p.product_name) LIKE ? OR " +
                     "LOWER(p.description) LIKE ? " +
                     "ORDER BY p.product_name")) {
            
            String term = "%" + searchTerm.toLowerCase() + "%";
            ps.setString(1, term);
            ps.setString(2, term);
            ResultSet rs = ps.executeQuery();
            
            productsList.removeAll();
            while (rs.next()) {
                String shopName = rs.getString("shop_name");
                productsList.add(String.format("%s - ₹%s (Stock: %d) [ID: %d]",
                    rs.getString("product_name"),
                    PRICE_FORMAT.format(rs.getDouble("price")),
                    rs.getInt("quantity"),
                    rs.getInt("product_id")));
            }
        } catch (SQLException e) {
            messageLabel.setText("Error filtering products: " + e.getMessage());
        }
    }

    private void loadProductDetails() {
        if (productsList.getSelectedIndex() == -1) return;
        
        String selected = productsList.getSelectedItem();
        int productId = Integer.parseInt(selected.substring(selected.lastIndexOf("ID: ") + 4, selected.length() - 1));

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT p.*, s.shop_name FROM products p " +
                     "LEFT JOIN shops s ON p.shop_id = s.shop_id " +
                     "WHERE p.product_id = ?")) {
            
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nameField.setText(rs.getString("product_name"));
                    priceField.setText(String.valueOf(rs.getDouble("price")));
                    quantityField.setText(String.valueOf(rs.getInt("quantity")));
                    
                    String shopName = rs.getString("shop_name");
                    if (shopName != null) {
                        for (int i = 0; i < shopChoice.getItemCount(); i++) {
                            if (shopChoice.getItem(i).startsWith(shopName)) {
                                shopChoice.select(i);
                                break;
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            messageLabel.setText("Error loading product details: " + e.getMessage());
        }
    }

    private void addProduct() {
        if (!validateFields()) return;

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO products (product_name, price, quantity, shop_id) VALUES (?, ?, ?, ?)")) {
            
            ps.setString(1, nameField.getText().trim());
            ps.setDouble(2, Double.parseDouble(priceField.getText().trim()));
            ps.setInt(3, Integer.parseInt(quantityField.getText().trim()));
            ps.setInt(4, getSelectedShopId());
            ps.executeUpdate();

            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("Product added successfully!");
            loadProducts();
            clearFields();
        } catch (SQLException e) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Error adding product: " + e.getMessage());
        } catch (NumberFormatException e) {
            messageLabel.setText("Invalid price or quantity format");
        }
    }

    private void updateProduct() {
        if (productsList.getSelectedIndex() == -1) {
            messageLabel.setText("Please select a product to update");
            return;
        }
        if (!validateFields()) return;

        String selected = productsList.getSelectedItem();
        int productId = Integer.parseInt(selected.substring(selected.lastIndexOf("ID: ") + 4, selected.length() - 1));

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE products SET product_name=?, price=?, quantity=?, shop_id=? WHERE product_id=?")) {
            
            ps.setString(1, nameField.getText().trim());
            ps.setDouble(2, Double.parseDouble(priceField.getText().trim()));
            ps.setInt(3, Integer.parseInt(quantityField.getText().trim()));
            ps.setInt(4, getSelectedShopId());
            ps.setInt(5, productId);
            ps.executeUpdate();

            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("Product updated successfully!");
            loadProducts();
        } catch (SQLException e) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Error updating product: " + e.getMessage());
        } catch (NumberFormatException e) {
            messageLabel.setText("Invalid price or quantity format");
        }
    }

    private void deleteProduct() {
        if (productsList.getSelectedIndex() == -1) {
            messageLabel.setText("Please select a product to delete");
            return;
        }

        String selected = productsList.getSelectedItem();
        int productId = Integer.parseInt(selected.substring(selected.lastIndexOf("ID: ") + 4, selected.length() - 1));

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE product_id=?")) {
            
            ps.setInt(1, productId);
            ps.executeUpdate();

            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("Product deleted successfully!");
            loadProducts();
            clearFields();
        } catch (SQLException e) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Error deleting product: " + e.getMessage());
        }
    }

    private void clearFields() {
        nameField.setText("");
        priceField.setText("");
        quantityField.setText("");
        if (shopChoice.getItemCount() > 0) {
            shopChoice.select(0);
        }
        productsList.deselect(productsList.getSelectedIndex());
        messageLabel.setText("");
    }

    private boolean validateFields() {
        if (nameField.getText().trim().isEmpty() ||
            priceField.getText().trim().isEmpty() ||
            quantityField.getText().trim().isEmpty()) {
            messageLabel.setText("Please fill all fields");
            return false;
        }
        try {
            Double.parseDouble(priceField.getText().trim());
            Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            messageLabel.setText("Invalid price or quantity format");
            return false;
        }
        return true;
    }

    private int getSelectedShopId() {
        String selected = shopChoice.getSelectedItem();
        return Integer.parseInt(selected.substring(selected.lastIndexOf("ID: ") + 4, selected.length() - 1));
    }
}