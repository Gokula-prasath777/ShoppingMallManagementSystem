import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.DecimalFormat;

public class ShopOwnerDashboard extends Frame {
    private int userId;
    private String ownerName;
    private Panel mainPanel;
    private CardLayout cardLayout;
    private Button shopProfileBtn, reportsBtn, logoutBtn;

    public ShopOwnerDashboard(int userId, String ownerName) {
        this.userId = userId;
        this.ownerName = ownerName;
        
        setTitle("Shop Owner Dashboard - " + ownerName);
        setSize(1100, 700);
        setLayout(new BorderLayout(0, 0));
        setBackground(UIConstants.PRIMARY_LIGHT);

        // Top Panel with Title and User Info
        Panel topPanel = UIConstants.createStyledPanel(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(1100, 60));
        
        // Title
        Label titleLabel = new Label("Shop Owner Dashboard", Label.LEFT);
        titleLabel.setFont(UIConstants.HEADING_FONT);
        titleLabel.setForeground(UIConstants.PRIMARY_DARK);
        titleLabel.setBackground(UIConstants.PRIMARY_LIGHT);
        Panel titlePanel = new Panel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        titlePanel.setBackground(UIConstants.PRIMARY_LIGHT);
        titlePanel.add(titleLabel);
        topPanel.add(titlePanel, BorderLayout.WEST);
        
        // User Info
        Panel userPanel = new Panel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        userPanel.setBackground(UIConstants.PRIMARY_LIGHT);
        Label userLabel = new Label("👤 " + ownerName);
        userLabel.setFont(UIConstants.NORMAL_FONT);
        userLabel.setForeground(UIConstants.TEXT_MEDIUM);
        userPanel.add(userLabel);
        topPanel.add(userPanel, BorderLayout.EAST);
        
        add(topPanel, BorderLayout.NORTH);

        // Create left panel with menu buttons
        Panel menuPanel = new Panel(new GridLayout(6, 1, 0, 1));
        menuPanel.setBackground(UIConstants.PRIMARY_DARK);
        menuPanel.setPreferredSize(new Dimension(220, 0));

        // Create menu buttons with icons
        shopProfileBtn = createMenuButton("🏪 Shop Profile");
        reportsBtn = createMenuButton("📊 Reports");
        logoutBtn = createMenuButton("🚪 Logout");

        // Add logo/brand section at top
        Panel logoPanel = new Panel(new BorderLayout());
        logoPanel.setBackground(UIConstants.PRIMARY_DARK);
        Label brandLabel = new Label("Mall Manager", Label.CENTER);
        brandLabel.setFont(new Font("Arial", Font.BOLD, 16));
        brandLabel.setForeground(UIConstants.TEXT_LIGHT);
        logoPanel.add(brandLabel, BorderLayout.CENTER);
        
        // Add separator under logo
        Panel separator = new Panel();
        separator.setBackground(UIConstants.PRIMARY_MEDIUM);
        separator.setPreferredSize(new Dimension(220, 2));
        logoPanel.add(separator, BorderLayout.SOUTH);

        menuPanel.add(logoPanel);
        menuPanel.add(shopProfileBtn);
        menuPanel.add(reportsBtn);
        menuPanel.add(logoutBtn);

        add(menuPanel, BorderLayout.WEST);

        // Create main panel with card layout
        cardLayout = new CardLayout();
        mainPanel = new Panel(cardLayout);
        mainPanel.setBackground(UIConstants.BACKGROUND_LIGHT);

        // Add panels for different sections
        mainPanel.add("shopProfile", new ShopProfilePanel(userId));
        mainPanel.add("products", new ProductsManagementPanel(userId));

        mainPanel.add("reports", new ReportsPanel(userId));

        add(mainPanel, BorderLayout.CENTER);

        // Add button actions
        shopProfileBtn.addActionListener(e -> cardLayout.show(mainPanel, "shopProfile"));
        reportsBtn.addActionListener(e -> cardLayout.show(mainPanel, "reports"));
        logoutBtn.addActionListener(e -> logout());

        // Window closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                logout();
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private Button createMenuButton(String label) {
        Button btn = new Button(label);
        btn.setBackground(UIConstants.PRIMARY_DARK);
        btn.setForeground(UIConstants.TEXT_LIGHT);
        btn.setFont(UIConstants.NORMAL_FONT);
        btn.setPreferredSize(new Dimension(200, 45));
        
        // Add hover effect using cursor
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(UIConstants.PRIMARY_MEDIUM);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(UIConstants.PRIMARY_DARK);
            }
        });
        return btn;
    }

    private void logout() {
        dispose();
        new UserTypeSelection().setVisible(true);
    }

    // Inner panel classes
    class ShopProfilePanel extends Panel {
        private TextField shopNameField;
        private TextArea descriptionArea;
        private Button saveBtn;
        private Label messageLabel;
        private int shopId = -1;

        public ShopProfilePanel(int ownerId) {
            setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Title
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.gridwidth = 2;
            Label titleLabel = new Label("Shop Profile", Label.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
            add(titleLabel, gbc);

            // Shop Name
            gbc.gridy = 1;
            gbc.gridwidth = 1;
            add(new Label("Shop Name:"), gbc);

            gbc.gridx = 1;
            shopNameField = new TextField(30);
            add(shopNameField, gbc);

            // Description
            gbc.gridx = 0;
            gbc.gridy = 2;
            add(new Label("Description:"), gbc);

            gbc.gridx = 1;
            descriptionArea = new TextArea(4, 30);
            add(descriptionArea, gbc);

            // Save Button
            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.gridwidth = 2;
            saveBtn = new Button("Save Profile");
            add(saveBtn, gbc);

            // Message Label
            gbc.gridy = 4;
            messageLabel = new Label("", Label.CENTER);
            messageLabel.setForeground(Color.RED);
            add(messageLabel, gbc);

            saveBtn.addActionListener(e -> saveProfile());

            // Load existing profile
            loadProfile(ownerId);
        }

        private void loadProfile(int ownerId) {
            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT * FROM shops WHERE shop_owner_id = ?")) {
                
                ps.setInt(1, ownerId);
                ResultSet rs = ps.executeQuery();
                
                if (rs.next()) {
                    shopId = rs.getInt("shop_id");
                    shopNameField.setText(rs.getString("shop_name"));
                    descriptionArea.setText(rs.getString("description"));
                }
            } catch (SQLException e) {
                messageLabel.setText("Error loading profile: " + e.getMessage());
            }
        }

        private void saveProfile() {
            String shopName = shopNameField.getText().trim();
            String description = descriptionArea.getText().trim();

            if (shopName.isEmpty()) {
                messageLabel.setText("Please enter a shop name");
                return;
            }

            try (Connection conn = DBConnect.getConnection()) {
                if (shopId == -1) {
                    // Insert new shop
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO shops (shop_name, description, shop_owner_id) VALUES (?, ?, ?)")) {
                        ps.setString(1, shopName);
                        ps.setString(2, description);
                        ps.setInt(3, userId);
                        ps.executeUpdate();
                        messageLabel.setForeground(Color.GREEN);
                        messageLabel.setText("Shop profile created successfully!");
                    }
                } else {
                    // Update existing shop
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE shops SET shop_name = ?, description = ? WHERE shop_id = ?")) {
                        ps.setString(1, shopName);
                        ps.setString(2, description);
                        ps.setInt(3, shopId);
                        ps.executeUpdate();
                        messageLabel.setForeground(Color.GREEN);
                        messageLabel.setText("Shop profile updated successfully!");
                    }
                }
            } catch (SQLException e) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("Error saving profile: " + e.getMessage());
            }
        }
    }

    class ProductsManagementPanel extends Panel {
        private int ownerId;
        private List productsList;
        private TextField nameField, priceField, quantityField;
        private Choice categoryChoice;
        private TextArea descriptionArea;
        private Button addBtn, updateBtn, deleteBtn, clearBtn;
        private Label messageLabel;

        public ProductsManagementPanel(int ownerId) {
            this.ownerId = ownerId;
            setLayout(new BorderLayout(10, 10));

            // Left panel for product list
            Panel leftPanel = new Panel(new BorderLayout());
            productsList = new List();
            productsList.addItemListener(e -> loadProductDetails());
            leftPanel.add(new Label("Products"), BorderLayout.NORTH);
            leftPanel.add(productsList, BorderLayout.CENTER);
            add(leftPanel, BorderLayout.WEST);

            // Right panel for details
            Panel rightPanel = new Panel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Product details fields
            gbc.gridx = 0;
            gbc.gridy = 0;
            rightPanel.add(new Label("Product Name:"), gbc);

            gbc.gridx = 1;
            nameField = new TextField(20);
            rightPanel.add(nameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            rightPanel.add(new Label("Category:"), gbc);

            gbc.gridx = 1;
            categoryChoice = new Choice();
            categoryChoice.add("Electronics");
            categoryChoice.add("Clothing");
            categoryChoice.add("Food");
            categoryChoice.add("Books");
            categoryChoice.add("Other");
            rightPanel.add(categoryChoice, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            rightPanel.add(new Label("Price:"), gbc);

            gbc.gridx = 1;
            priceField = new TextField(10);
            rightPanel.add(priceField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 3;
            rightPanel.add(new Label("Quantity:"), gbc);

            gbc.gridx = 1;
            quantityField = new TextField(10);
            rightPanel.add(quantityField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 4;
            rightPanel.add(new Label("Description:"), gbc);

            gbc.gridx = 1;
            descriptionArea = new TextArea(3, 20);
            rightPanel.add(descriptionArea, gbc);

            // Buttons
            Panel buttonPanel = new Panel(new FlowLayout());
            addBtn = new Button("Add");
            updateBtn = new Button("Update");
            deleteBtn = new Button("Delete");
            clearBtn = new Button("Clear");

            buttonPanel.add(addBtn);
            buttonPanel.add(updateBtn);
            buttonPanel.add(deleteBtn);
            buttonPanel.add(clearBtn);

            gbc.gridx = 0;
            gbc.gridy = 5;
            gbc.gridwidth = 2;
            rightPanel.add(buttonPanel, gbc);

            // Message Label
            gbc.gridy = 6;
            messageLabel = new Label("", Label.CENTER);
            messageLabel.setForeground(Color.RED);
            rightPanel.add(messageLabel, gbc);

            add(rightPanel, BorderLayout.CENTER);

            // Add button actions
            addBtn.addActionListener(e -> addProduct());
            updateBtn.addActionListener(e -> updateProduct());
            deleteBtn.addActionListener(e -> deleteProduct());
            clearBtn.addActionListener(e -> clearFields());

            loadProducts();
        }

        private void loadProducts() {
            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT p.* FROM products p " +
                         "JOIN shops s ON p.shop_id = s.shop_id " +
                         "WHERE s.shop_owner_id = ?")) {
                
                ps.setInt(1, ownerId);
                ResultSet rs = ps.executeQuery();
                
                productsList.removeAll();
                while (rs.next()) {
                    productsList.add(rs.getString("product_name") +
                                   " (ID: " + rs.getInt("product_id") + ")");
                }
            } catch (SQLException e) {
                messageLabel.setText("Error loading products: " + e.getMessage());
            }
        }

        private void loadProductDetails() {
            if (productsList.getSelectedIndex() == -1) return;
            
            String selected = productsList.getSelectedItem();
            int productId = Integer.parseInt(
                selected.substring(selected.lastIndexOf("ID: ") + 4, selected.length() - 1));

            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT * FROM products WHERE product_id = ?")) {
                
                ps.setInt(1, productId);
                ResultSet rs = ps.executeQuery();
                
                if (rs.next()) {
                    nameField.setText(rs.getString("product_name"));
                    priceField.setText(rs.getString("price"));
                    quantityField.setText(rs.getString("quantity"));
                    categoryChoice.select(rs.getString("category"));
                    descriptionArea.setText(rs.getString("description"));
                }
            } catch (SQLException e) {
                messageLabel.setText("Error loading product details: " + e.getMessage());
            }
        }

        private void addProduct() {
            if (!validateFields()) return;

            try (Connection conn = DBConnect.getConnection()) {
                // Get shop_id for the owner
                int shopId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT shop_id FROM shops WHERE shop_owner_id = ?")) {
                    ps.setInt(1, ownerId);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) {
                        messageLabel.setText("Please create a shop profile first");
                        return;
                    }
                    shopId = rs.getInt("shop_id");
                }

                // Insert the product
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO products (product_name, description, price, quantity, category, shop_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, nameField.getText().trim());
                    ps.setString(2, descriptionArea.getText().trim());
                    ps.setDouble(3, Double.parseDouble(priceField.getText().trim()));
                    ps.setInt(4, Integer.parseInt(quantityField.getText().trim()));
                    ps.setString(5, categoryChoice.getSelectedItem());
                    ps.setInt(6, shopId);
                    ps.executeUpdate();

                    messageLabel.setForeground(Color.GREEN);
                    messageLabel.setText("Product added successfully!");
                    loadProducts();
                    clearFields();
                }
            } catch (SQLException e) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("Error adding product: " + e.getMessage());
            }
        }

        private void updateProduct() {
            if (productsList.getSelectedIndex() == -1) {
                messageLabel.setText("Please select a product to update");
                return;
            }
            if (!validateFields()) return;

            String selected = productsList.getSelectedItem();
            int productId = Integer.parseInt(
                selected.substring(selected.lastIndexOf("ID: ") + 4, selected.length() - 1));

            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "UPDATE products SET product_name=?, description=?, price=?, " +
                         "quantity=?, category=? WHERE product_id=?")) {
                
                ps.setString(1, nameField.getText().trim());
                ps.setString(2, descriptionArea.getText().trim());
                ps.setDouble(3, Double.parseDouble(priceField.getText().trim()));
                ps.setInt(4, Integer.parseInt(quantityField.getText().trim()));
                ps.setString(5, categoryChoice.getSelectedItem());
                ps.setInt(6, productId);
                ps.executeUpdate();

                messageLabel.setForeground(Color.GREEN);
                messageLabel.setText("Product updated successfully!");
                loadProducts();
            } catch (SQLException e) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("Error updating product: " + e.getMessage());
            }
        }

        private void deleteProduct() {
            if (productsList.getSelectedIndex() == -1) {
                messageLabel.setText("Please select a product to delete");
                return;
            }

            String selected = productsList.getSelectedItem();
            int productId = Integer.parseInt(
                selected.substring(selected.lastIndexOf("ID: ") + 4, selected.length() - 1));

            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "DELETE FROM products WHERE product_id = ?")) {
                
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
            descriptionArea.setText("");
            categoryChoice.select(0);
            productsList.deselect(productsList.getSelectedIndex());
            messageLabel.setText("");
        }

        private boolean validateFields() {
            if (nameField.getText().trim().isEmpty() ||
                priceField.getText().trim().isEmpty() ||
                quantityField.getText().trim().isEmpty()) {
                messageLabel.setText("Please fill all required fields");
                return false;
            }

            try {
                double price = Double.parseDouble(priceField.getText().trim());
                if (price <= 0) {
                    messageLabel.setText("Price must be greater than 0");
                    return false;
                }
            } catch (NumberFormatException e) {
                messageLabel.setText("Invalid price format");
                return false;
            }

            try {
                int quantity = Integer.parseInt(quantityField.getText().trim());
                if (quantity < 0) {
                    messageLabel.setText("Quantity cannot be negative");
                    return false;
                }
            } catch (NumberFormatException e) {
                messageLabel.setText("Invalid quantity format");
                return false;
            }

            return true;
        }
    }

    class BillingPanel extends Panel {
        private int ownerId;
        private int shopId;
        private List productList;
        private TextField customerNameField, quantityField, searchField;
        private Label totalLabel, messageLabel;
        private TextArea billArea;
        private Button addItemBtn, generateBillBtn, clearBtn;
        private java.util.Vector<BillItem> billItems;
        private DecimalFormat df = new DecimalFormat("#,##0.00");
        private double total = 0.0;

        private class BillItem {
            int productId;
            String productName;
            double price;
            int quantity;
            double total;

            public BillItem(int productId, String productName, double price, int quantity) {
                this.productId = productId;
                this.productName = productName;
                this.price = price;
                this.quantity = quantity;
                this.total = price * quantity;
            }
        }

        public BillingPanel(int ownerId) {
            this.ownerId = ownerId;
            this.billItems = new java.util.Vector<>();
            setLayout(new BorderLayout(10, 10));

            // Get shop_id for the owner
            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT shop_id FROM shops WHERE shop_owner_id = ?")) {
                ps.setInt(1, ownerId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    shopId = rs.getInt("shop_id");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

            // Left Panel - Product Selection
            Panel leftPanel = new Panel(new BorderLayout(5, 5));
            
            // Search field at top
            Panel searchPanel = new Panel(new BorderLayout(5, 5));
            searchPanel.add(new Label("Search:"), BorderLayout.WEST);
            searchField = new TextField();
            searchField.addTextListener(e -> filterProducts());
            searchPanel.add(searchField, BorderLayout.CENTER);
            leftPanel.add(searchPanel, BorderLayout.NORTH);

            // Product list
            productList = new List(15);
            loadProducts();
            leftPanel.add(productList, BorderLayout.CENTER);

            // Quantity panel
            Panel quantityPanel = new Panel(new FlowLayout(FlowLayout.LEFT));
            quantityPanel.add(new Label("Quantity:"));
            quantityField = new TextField("1", 5);
            quantityPanel.add(quantityField);
            addItemBtn = new Button("Add Item");
            addItemBtn.addActionListener(e -> addItemToBill());
            quantityPanel.add(addItemBtn);
            leftPanel.add(quantityPanel, BorderLayout.SOUTH);

            add(leftPanel, BorderLayout.WEST);

            // Right Panel - Bill Display
            Panel rightPanel = new Panel(new BorderLayout(5, 5));
            
            // Customer details at top
            Panel customerPanel = new Panel(new FlowLayout(FlowLayout.LEFT));
            customerPanel.add(new Label("Customer Name:"));
            customerNameField = new TextField(20);
            customerPanel.add(customerNameField);
            rightPanel.add(customerPanel, BorderLayout.NORTH);

            // Bill display area
            billArea = new TextArea(20, 40);
            billArea.setEditable(false);
            rightPanel.add(billArea, BorderLayout.CENTER);

            // Bottom panel with total and buttons
            Panel bottomPanel = new Panel(new BorderLayout());
            
            totalLabel = new Label("Total: ₹0.00", Label.RIGHT);
            totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
            bottomPanel.add(totalLabel, BorderLayout.NORTH);

            Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 10, 5));
            generateBillBtn = new Button("Generate Bill");
            clearBtn = new Button("Clear");
            buttonPanel.add(generateBillBtn);
            buttonPanel.add(clearBtn);
            bottomPanel.add(buttonPanel, BorderLayout.CENTER);

            messageLabel = new Label("", Label.CENTER);
            messageLabel.setForeground(Color.RED);
            bottomPanel.add(messageLabel, BorderLayout.SOUTH);

            rightPanel.add(bottomPanel, BorderLayout.SOUTH);

            add(rightPanel, BorderLayout.CENTER);

            // Add button actions
            generateBillBtn.addActionListener(e -> generateBill());
            clearBtn.addActionListener(e -> clearBill());

            updateBillDisplay();
        }

        private void loadProducts() {
            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT * FROM products WHERE shop_id = ? AND quantity > 0")) {
                
                ps.setInt(1, shopId);
                ResultSet rs = ps.executeQuery();
                
                productList.removeAll();
                while (rs.next()) {
                    String display = String.format("%s - ₹%.2f (Stock: %d) [ID: %d]",
                        rs.getString("product_name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"),
                        rs.getInt("product_id"));
                    productList.add(display);
                }
            } catch (SQLException e) {
                messageLabel.setText("Error loading products: " + e.getMessage());
            }
        }

        private void filterProducts() {
            String searchTerm = searchField.getText().toLowerCase().trim();
            
            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT * FROM products WHERE shop_id = ? AND quantity > 0 " +
                         "AND LOWER(product_name) LIKE ?")) {
                
                ps.setInt(1, shopId);
                ps.setString(2, "%" + searchTerm + "%");
                ResultSet rs = ps.executeQuery();
                
                productList.removeAll();
                while (rs.next()) {
                    String display = String.format("%s - ₹%.2f (Stock: %d) [ID: %d]",
                        rs.getString("product_name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"),
                        rs.getInt("product_id"));
                    productList.add(display);
                }
            } catch (SQLException e) {
                messageLabel.setText("Error filtering products: " + e.getMessage());
            }
        }

        private void addItemToBill() {
            if (productList.getSelectedIndex() == -1) {
                messageLabel.setText("Please select a product");
                return;
            }

            String selected = productList.getSelectedItem();
            int productId = Integer.parseInt(selected.substring(
                selected.lastIndexOf("[ID: ") + 5,
                selected.lastIndexOf("]")));

            try {
                int quantity = Integer.parseInt(quantityField.getText().trim());
                if (quantity <= 0) {
                    messageLabel.setText("Quantity must be greater than 0");
                    return;
                }

                // Check stock availability and get product details
                try (Connection conn = DBConnect.getConnection();
                     PreparedStatement ps = conn.prepareStatement(
                             "SELECT * FROM products WHERE product_id = ? AND quantity >= ?")) {
                    
                    ps.setInt(1, productId);
                    ps.setInt(2, quantity);
                    ResultSet rs = ps.executeQuery();
                    
                    if (rs.next()) {
                        String productName = rs.getString("product_name");
                        double price = rs.getDouble("price");

                        // Check if product already in bill
                        for (BillItem item : billItems) {
                            if (item.productId == productId) {
                                messageLabel.setText("Product already in bill. Clear bill to modify.");
                                return;
                            }
                        }

                        // Add to bill items
                        billItems.add(new BillItem(productId, productName, price, quantity));
                        updateBillDisplay();
                        messageLabel.setText("");
                    } else {
                        messageLabel.setText("Insufficient stock");
                    }
                }
            } catch (NumberFormatException e) {
                messageLabel.setText("Invalid quantity");
            } catch (SQLException e) {
                messageLabel.setText("Error adding item: " + e.getMessage());
            }
        }

        private void updateBillDisplay() {
            StringBuilder bill = new StringBuilder();
            bill.append("===============================\n");
            bill.append("           BILL              \n");
            bill.append("===============================\n");
            bill.append(String.format("%-20s %8s %8s %8s\n", "Product", "Price", "Qty", "Total"));
            bill.append("-------------------------------\n");

            total = 0.0;
            for (BillItem item : billItems) {
                bill.append(String.format("%-20s %8s %8d %8s\n",
                    item.productName.substring(0, Math.min(20, item.productName.length())),
                    df.format(item.price),
                    item.quantity,
                    df.format(item.total)));
                total += item.total;
            }

            bill.append("===============================\n");
            bill.append(String.format("Total Amount: ₹%s\n", df.format(total)));

            billArea.setText(bill.toString());
            billArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            totalLabel.setText(String.format("Total: ₹%s", df.format(total)));
        }

        private void generateBill() {
            if (billItems.isEmpty()) {
                messageLabel.setText("Please add items to the bill");
                return;
            }

            String customerName = customerNameField.getText().trim();
            if (customerName.isEmpty()) {
                messageLabel.setText("Please enter customer name");
                return;
            }

            try (Connection conn = DBConnect.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    // Insert bill
                    int billId;
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO bills (customer_name, total_amount, shop_id) VALUES (?, ?, ?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        
                        ps.setString(1, customerName);
                        ps.setDouble(2, total);
                        ps.setInt(3, shopId);
                        ps.executeUpdate();

                        ResultSet rs = ps.getGeneratedKeys();
                        if (!rs.next()) {
                            throw new SQLException("Failed to get bill ID");
                        }
                        billId = rs.getInt(1);
                    }

                    // Insert bill items and update product quantities
                    try (PreparedStatement psItems = conn.prepareStatement(
                            "INSERT INTO bill_items (bill_id, product_id, quantity, price_per_unit, total_price) " +
                            "VALUES (?, ?, ?, ?, ?)");
                         PreparedStatement psUpdate = conn.prepareStatement(
                            "UPDATE products SET quantity = quantity - ? WHERE product_id = ?")) {
                        
                        for (BillItem item : billItems) {
                            // Add to bill_items
                            psItems.setInt(1, billId);
                            psItems.setInt(2, item.productId);
                            psItems.setInt(3, item.quantity);
                            psItems.setDouble(4, item.price);
                            psItems.setDouble(5, item.total);
                            psItems.executeUpdate();

                            // Update product quantity
                            psUpdate.setInt(1, item.quantity);
                            psUpdate.setInt(2, item.productId);
                            psUpdate.executeUpdate();
                        }
                    }

                    conn.commit();
                    messageLabel.setForeground(Color.GREEN);
                    messageLabel.setText("Bill generated successfully!");
                    clearBill();
                    loadProducts(); // Refresh product list with new quantities

                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                } finally {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("Error generating bill: " + e.getMessage());
            }
        }

        private void clearBill() {
            billItems.clear();
            customerNameField.setText("");
            quantityField.setText("1");
            updateBillDisplay();
            messageLabel.setText("");
        }
    }

    class ReportsPanel extends Panel {
        private int ownerId;
        private int shopId;
        private Choice reportTypeChoice;
        private Choice periodChoice;
        private TextArea reportArea;
        private Label totalRevenueLabel;
        private Button generateBtn;
        private Panel chartPanel;
        private DecimalFormat df = new DecimalFormat("#,##0.00");

        public ReportsPanel(int ownerId) {
            this.ownerId = ownerId;
            setLayout(new BorderLayout(10, 10));
            setBackground(UIConstants.BACKGROUND_LIGHT);

            // Get shop_id for the owner
            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT shop_id FROM shops WHERE shop_owner_id = ?")) {
                ps.setInt(1, ownerId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    shopId = rs.getInt("shop_id");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

            // Create stylish header panel
            Panel headerPanel = UIConstants.createStyledPanel(new BorderLayout());
            headerPanel.setPreferredSize(new Dimension(0, 80));
            
            // Header title
            Label headerLabel = new Label("Reports Dashboard", Label.LEFT);
            headerLabel.setFont(UIConstants.HEADING_FONT);
            headerLabel.setForeground(UIConstants.PRIMARY_DARK);
            Panel titlePanel = new Panel(new FlowLayout(FlowLayout.LEFT, 20, 25));
            titlePanel.setBackground(UIConstants.PRIMARY_LIGHT);
            titlePanel.add(headerLabel);
            headerPanel.add(titlePanel, BorderLayout.WEST);

            add(headerPanel, BorderLayout.NORTH);

            // Create main content panel
            Panel mainContent = new Panel(new BorderLayout(15, 15));
            mainContent.setBackground(UIConstants.BACKGROUND_LIGHT);

            // Controls Panel with modern styling
            Panel controlsCard = UIConstants.createStyledPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
            controlsCard.setBackground(Color.WHITE);

            // Report Type Selector with icon
            Panel typePanel = new Panel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            typePanel.setBackground(Color.WHITE);
            Label typeIcon = new Label("📊");
            typeIcon.setFont(new Font("Dialog", Font.PLAIN, 16));
            typePanel.add(typeIcon);
            typePanel.add(new Label("Report Type:"));
            reportTypeChoice = new Choice();
            reportTypeChoice.add("Sales Summary");
            reportTypeChoice.add("Top Products");
            reportTypeChoice.add("Stock Status");
            reportTypeChoice.add("Revenue Analysis");
            typePanel.add(reportTypeChoice);
            controlsCard.add(typePanel);

            // Period Selector with icon
            Panel periodPanel = new Panel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            periodPanel.setBackground(Color.WHITE);
            Label periodIcon = new Label("📅");
            periodIcon.setFont(new Font("Dialog", Font.PLAIN, 16));
            periodPanel.add(periodIcon);
            periodPanel.add(new Label("Period:"));
            periodChoice = new Choice();
            periodChoice.add("Today");
            periodChoice.add("This Week");
            periodChoice.add("This Month");
            periodChoice.add("All Time");
            periodPanel.add(periodChoice);
            controlsCard.add(periodPanel);

            // Generate Button with modern styling
            generateBtn = new Button("Generate Report");
            generateBtn.setBackground(UIConstants.PRIMARY_DARK);
            generateBtn.setForeground(Color.WHITE);
            generateBtn.setFont(UIConstants.NORMAL_FONT);
            generateBtn.addActionListener(e -> generateReport());
            
            // Add hover effect
            generateBtn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    generateBtn.setBackground(UIConstants.PRIMARY_MEDIUM);
                    generateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                }
                public void mouseExited(MouseEvent e) {
                    generateBtn.setBackground(UIConstants.PRIMARY_DARK);
                }
            });
            
            controlsCard.add(generateBtn);
            mainContent.add(controlsCard, BorderLayout.NORTH);

            // Report Content Panel
            Panel reportContent = UIConstants.createStyledPanel(new BorderLayout(10, 10));
            reportContent.setBackground(Color.WHITE);

            // Revenue Card with shadow and rounded corners
            Panel revenueCard = UIConstants.createStyledPanel(new BorderLayout());
            revenueCard.setBackground(UIConstants.PRIMARY_DARK);
            revenueCard.setPreferredSize(new Dimension(0, 60));
            
            totalRevenueLabel = new Label("Total Revenue: ₹0.00", Label.CENTER);
            totalRevenueLabel.setFont(UIConstants.HEADING_FONT);
            totalRevenueLabel.setForeground(Color.WHITE);
            revenueCard.add(totalRevenueLabel, BorderLayout.CENTER);
            
            reportContent.add(revenueCard, BorderLayout.NORTH);

            // Report Area with custom styling
            reportArea = new TextArea(20, 60);
            reportArea.setEditable(false);
            reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            reportArea.setBackground(Color.WHITE);
            reportContent.add(reportArea, BorderLayout.CENTER);

            // Chart Panel for future use
            chartPanel = UIConstants.createStyledPanel(new BorderLayout());
            chartPanel.setPreferredSize(new Dimension(0, 200));
            reportContent.add(chartPanel, BorderLayout.SOUTH);

            mainContent.add(reportContent, BorderLayout.CENTER);
            add(mainContent, BorderLayout.CENTER);

            // Add some padding around the main content
            Panel paddingPanel = new Panel();
            paddingPanel.setBackground(UIConstants.BACKGROUND_LIGHT);
            paddingPanel.setPreferredSize(new Dimension(20, 0));
            add(paddingPanel, BorderLayout.WEST);
            
            Panel paddingPanelRight = new Panel();
            paddingPanelRight.setBackground(UIConstants.BACKGROUND_LIGHT);
            paddingPanelRight.setPreferredSize(new Dimension(20, 0));
            add(paddingPanelRight, BorderLayout.EAST);
            
            Panel paddingPanelBottom = new Panel();
            paddingPanelBottom.setBackground(UIConstants.BACKGROUND_LIGHT);
            paddingPanelBottom.setPreferredSize(new Dimension(0, 20));
            add(paddingPanelBottom, BorderLayout.SOUTH);

            // Generate initial report
            generateReport();
        }

        private void generateReport() {
            String reportType = reportTypeChoice.getSelectedItem();
            String period = periodChoice.getSelectedItem();
            
            // Show loading indicator
            reportArea.setText("Generating report...");
            reportArea.setForeground(UIConstants.TEXT_MEDIUM);

            // Create loader animation in a separate thread
            Thread loader = new Thread(() -> {
                String[] frames = {"/", "-", "\\", "|"};
                int frame = 0;
                while (!Thread.interrupted()) {
                    final String dot = frames[frame];
                    try {
                        EventQueue.invokeLater(() -> {
                            reportArea.setText("Generating report " + dot);
                        });
                        Thread.sleep(150);
                        frame = (frame + 1) % frames.length;
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            });

            // Generate report in background
            Thread reportThread = new Thread(() -> {
                String dateCondition = switch (period) {
                    case "Today" -> "DATE(bill_date) = CURDATE()";
                    case "This Week" -> "YEARWEEK(bill_date) = YEARWEEK(CURDATE())";
                    case "This Month" -> "YEAR(bill_date) = YEAR(CURDATE()) AND MONTH(bill_date) = MONTH(CURDATE())";
                    default -> "1=1"; // All Time
                };

                try {
                    // Start loading animation
                    loader.start();

                    // Generate report based on type
                    switch (reportType) {
                        case "Sales Summary" -> generateSalesSummary(dateCondition);
                        case "Top Products" -> generateTopProducts(dateCondition);
                        case "Stock Status" -> generateStockStatus();
                        case "Revenue Analysis" -> generateRevenueAnalysis(dateCondition);
                    }
                } finally {
                    // Stop loading animation
                    loader.interrupt();
                    try {
                        loader.join();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            });
            
            reportThread.start();
        }

        private void generateSalesSummary(String dateCondition) {
            StringBuilder report = new StringBuilder();
            report.append("📊 SALES SUMMARY REPORT\n");
            report.append("═════════════════════════════════════\n\n");

            try (Connection conn = DBConnect.getConnection()) {
                // Get total sales and revenue
                String query = "SELECT COUNT(DISTINCT b.bill_id) as total_bills, " +
                             "SUM(b.total_amount) as total_revenue, " +
                             "COUNT(bi.item_id) as total_items, " +
                             "AVG(b.total_amount) as avg_bill_amount " +
                             "FROM bills b " +
                             "LEFT JOIN bill_items bi ON b.bill_id = bi.bill_id " +
                             "WHERE b.shop_id = ? AND " + dateCondition;
                
                try (PreparedStatement ps = conn.prepareStatement(query)) {
                    ps.setInt(1, shopId);
                    ResultSet rs = ps.executeQuery();
                    
                    if (rs.next()) {
                        int totalBills = rs.getInt("total_bills");
                        double totalRevenue = rs.getDouble("total_revenue");
                        int totalItems = rs.getInt("total_items");
                        double avgBillAmount = rs.getDouble("avg_bill_amount");
                        
                        report.append("📈 OVERVIEW\n");
                        report.append("─────────────────────────────────────\n");
                        report.append(String.format("🧾 Total Bills:      %d\n", totalBills));
                        report.append(String.format("📦 Total Items Sold: %d\n", totalItems));
                        report.append(String.format("💰 Total Revenue:    ₹%s\n", df.format(totalRevenue)));
                        report.append(String.format("📊 Average Bill:     ₹%s\n\n", df.format(avgBillAmount)));
                        
                        totalRevenueLabel.setText(String.format("Total Revenue: ₹%s", df.format(totalRevenue)));
                    }
                }

                // Get daily breakdown
          query = "SELECT DATE(b.bill_date) as sale_date, " +
              "COUNT(DISTINCT b.bill_id) as daily_bills, " +
              "SUM(b.total_amount) as daily_revenue, " +
              "COUNT(bi.item_id) as daily_items " +
              "FROM bills b " +
              "LEFT JOIN bill_items bi ON b.bill_id = bi.bill_id " +
              "WHERE b.shop_id = ? AND " + dateCondition +
              " GROUP BY DATE(b.bill_date) ORDER BY sale_date DESC";
                
                try (PreparedStatement ps = conn.prepareStatement(query)) {
                    ps.setInt(1, shopId);
                    ResultSet rs = ps.executeQuery();
                    
                    report.append("📅 DAILY BREAKDOWN\n");
                    report.append("─────────────────────────────────────\n");
                    report.append(String.format("%-12s %-8s %-8s %12s\n", "Date", "Bills", "Items", "Revenue"));
                    report.append("─────────────────────────────────────\n");
                    
                    boolean hasData = false;
                    while (rs.next()) {
                        hasData = true;
                        report.append(String.format("%-12s %-8d %-8d ₹%10s\n",
                            rs.getDate("sale_date").toString(),
                            rs.getInt("daily_bills"),
                            rs.getInt("daily_items"),
                            df.format(rs.getDouble("daily_revenue"))));
                    }
                    
                    if (!hasData) {
                        report.append("No sales data found for this period.\n");
                    }
                }
            } catch (SQLException e) {
                report.append("❌ Error generating sales summary: ").append(e.getMessage());
                totalRevenueLabel.setText("Error loading data");
            }

                // Only set error label if there was an exception
                if (!report.toString().contains("❌ Error generating sales summary")) {
                    if (report.toString().contains("No sales data found for this period.")) {
                        totalRevenueLabel.setText("No sales data");
                    }
                }
                reportArea.setText(report.toString());
                reportArea.setForeground(UIConstants.TEXT_DARK);
        }

        private void generateTopProducts(String dateCondition) {
            StringBuilder report = new StringBuilder();
            report.append("🏆 TOP SELLING PRODUCTS REPORT\n");
            report.append("═════════════════════════════════════\n\n");

            try (Connection conn = DBConnect.getConnection()) {
                String query = "SELECT p.product_name, p.category, " +
                             "SUM(bi.quantity) as total_quantity, " +
                             "SUM(bi.total_price) as total_revenue, " +
                             "AVG(bi.price_per_unit) as avg_price, " +
                             "COUNT(DISTINCT b.bill_id) as total_bills " +
                             "FROM products p " +
                             "JOIN bill_items bi ON p.product_id = bi.product_id " +
                             "JOIN bills b ON bi.bill_id = b.bill_id " +
                             "WHERE b.shop_id = ? AND " + dateCondition +
                             " GROUP BY p.product_id " +
                             "ORDER BY total_revenue DESC " +
                             "LIMIT 10";
                
                try (PreparedStatement ps = conn.prepareStatement(query)) {
                    ps.setInt(1, shopId);
                    ResultSet rs = ps.executeQuery();
                    
                    report.append("🔝 TOP 10 PERFORMERS\n");
                    report.append("─────────────────────────────────────\n");
                    report.append(String.format("%-25s %-10s %-8s %-10s %12s\n",
                        "Product", "Category", "Sold", "Bills", "Revenue"));
                    report.append("─────────────────────────────────────\n");
                    
                    double totalRevenue = 0;
                    int rank = 1;
                    boolean hasData = false;
                    while (rs.next()) {
                        hasData = true;
                        String productName = rs.getString("product_name");
                        String category = rs.getString("category");
                        int quantity = rs.getInt("total_quantity");
                        int bills = rs.getInt("total_bills");
                        double revenue = rs.getDouble("total_revenue");
                        totalRevenue += revenue;
                        
                        String rankEmoji = switch (rank) {
                            case 1 -> "🥇 ";
                            case 2 -> "🥈 ";
                            case 3 -> "🥉 ";
                            default -> String.format("%2d. ", rank);
                        };
                        
                        report.append(String.format("%s%-23s %-10s %-8d %-10d ₹%10s\n",
                            rankEmoji,
                            truncateString(productName, 23),
                            truncateString(category, 10),
                            quantity,
                            bills,
                            df.format(revenue)));
                        rank++;
                    }
                    
                    if (!hasData) {
                        report.append("No sales data found for this period.\n");
                        totalRevenueLabel.setText("No sales data");
                    } else {
                        report.append("─────────────────────────────────────\n");
                        report.append(String.format("💰 Total Revenue: ₹%s\n", df.format(totalRevenue)));
                        totalRevenueLabel.setText(String.format("Total Revenue: ₹%s", df.format(totalRevenue)));
                    }
                }
            } catch (SQLException e) {
                report.append("❌ Error generating top products report: ").append(e.getMessage());
                totalRevenueLabel.setText("Error loading data");
            }

            reportArea.setText(report.toString());
            reportArea.setForeground(UIConstants.TEXT_DARK);
        }

        private String truncateString(String str, int length) {
            if (str == null) return "";
            return str.length() > length ? str.substring(0, length - 2) + ".." : str;
        }

        private void generateStockStatus() {
            StringBuilder report = new StringBuilder();
            report.append("📦 STOCK STATUS REPORT\n");
            report.append("═════════════════════════════════════\n\n");

            try (Connection conn = DBConnect.getConnection()) {
                String query = "SELECT p.product_name, p.quantity, p.price, p.category, " +
                                 "CASE " +
                                 "  WHEN p.quantity = 0 THEN 'Out of Stock' " +
                                 "  WHEN p.quantity < 10 THEN 'Low Stock' " +
                                 "  ELSE 'In Stock' " +
                                 "END as stock_status, " +
                                 "COALESCE(SUM(bi.quantity), 0) as total_sold " +
                                 "FROM products p " +
                                 "LEFT JOIN bill_items bi ON p.product_id = bi.product_id " +
                                 "WHERE p.shop_id = ? " +
                                 "GROUP BY p.product_id " +
                                 "ORDER BY p.quantity ASC, total_sold DESC";
                
                try (PreparedStatement ps = conn.prepareStatement(query)) {
                    ps.setInt(1, shopId);
                    ResultSet rs = ps.executeQuery();
                    
                    report.append("📊 INVENTORY STATUS\n");
                    report.append("─────────────────────────────────────\n");
                    report.append(String.format("%-25s %-10s %-8s %-10s %s\n",
                        "Product", "Category", "Stock", "Price", "Status"));
                    report.append("─────────────────────────────────────\n");
                    
                    int outOfStock = 0;
                    int lowStock = 0;
                    int inStock = 0;
                    double totalValue = 0;
                    
                    while (rs.next()) {
                        String productName = rs.getString("product_name");
                        String category = rs.getString("category");
                        int quantity = rs.getInt("quantity");
                        double price = rs.getDouble("price");
                        String status = rs.getString("stock_status");
                        int totalSold = rs.getInt("total_sold");
                        
                        String statusEmoji = switch (status) {
                            case "Out of Stock" -> "❌";
                            case "Low Stock" -> "⚠️";
                            default -> "✅";
                        };
                        
                        report.append(String.format("%-25s %-10s %-8d ₹%-9s %s %s\n",
                            truncateString(productName, 25),
                            truncateString(category, 10),
                            quantity,
                            df.format(price),
                            statusEmoji,
                            status));
                        
                        totalValue += quantity * price;
                        
                        switch (status) {
                            case "Out of Stock" -> outOfStock++;
                            case "Low Stock" -> lowStock++;
                            case "In Stock" -> inStock++;
                        }
                    }
                    
                    report.append("\n📈 INVENTORY SUMMARY\n");
                    report.append("─────────────────────────────────────\n");
                    report.append(String.format("❌ Out of Stock:    %d items\n", outOfStock));
                    report.append(String.format("⚠️ Low Stock:       %d items\n", lowStock));
                    report.append(String.format("✅ Well Stocked:    %d items\n", inStock));
                    report.append(String.format("💰 Total Value:     ₹%s\n", df.format(totalValue)));
                }

                // Add category breakdown
                query = "SELECT category, " +
                       "COUNT(*) as total_items, " +
                       "SUM(CASE WHEN quantity = 0 THEN 1 ELSE 0 END) as out_of_stock, " +
                       "SUM(CASE WHEN quantity < 10 AND quantity > 0 THEN 1 ELSE 0 END) as low_stock, " +
                       "SUM(CASE WHEN quantity >= 10 THEN 1 ELSE 0 END) as in_stock, " +
                       "SUM(quantity * price) as category_value " +
                       "FROM products " +
                       "WHERE shop_id = ? " +
                       "GROUP BY category " +
                       "ORDER BY category_value DESC";

                try (PreparedStatement ps = conn.prepareStatement(query)) {
                    ps.setInt(1, shopId);
                    ResultSet rs = ps.executeQuery();

                    report.append("\n📊 CATEGORY BREAKDOWN\n");
                    report.append("─────────────────────────────────────\n");
                    report.append(String.format("%-12s %-8s %-8s %-8s %12s\n",
                        "Category", "Total", "Out", "Low", "Value"));
                    report.append("─────────────────────────────────────\n");

                    while (rs.next()) {
                        report.append(String.format("%-12s %-8d %-8d %-8d ₹%10s\n",
                            truncateString(rs.getString("category"), 12),
                            rs.getInt("total_items"),
                            rs.getInt("out_of_stock"),
                            rs.getInt("low_stock"),
                            df.format(rs.getDouble("category_value"))));
                    }
                }

            } catch (SQLException e) {
                report.append("❌ Error generating stock status report: ").append(e.getMessage());
                totalRevenueLabel.setText("Error loading data");
            }

            reportArea.setText(report.toString());
            reportArea.setForeground(UIConstants.TEXT_DARK);
            totalRevenueLabel.setText("Inventory Status Overview");
        }

        private void generateRevenueAnalysis(String dateCondition) {
            StringBuilder report = new StringBuilder();
            report.append("💰 REVENUE ANALYSIS REPORT\n");
            report.append("═════════════════════════════════════\n\n");

            try (Connection conn = DBConnect.getConnection()) {
                // Overall revenue metrics
                String query = "SELECT " +
                             "COUNT(DISTINCT b.bill_id) as total_transactions, " +
                             "COUNT(DISTINCT bi.product_id) as unique_products, " +
                             "SUM(bi.quantity) as total_items, " +
                             "SUM(b.total_amount) as total_revenue, " +
                             "AVG(b.total_amount) as avg_transaction, " +
                             "MAX(b.total_amount) as max_transaction, " +
                             "MIN(b.total_amount) as min_transaction " +
                             "FROM bills b " +
                             "LEFT JOIN bill_items bi ON b.bill_id = bi.bill_id " +
                             "WHERE b.shop_id = ? AND " + dateCondition;

                try (PreparedStatement ps = conn.prepareStatement(query)) {
                    ps.setInt(1, shopId);
                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        double totalRevenue = rs.getDouble("total_revenue");
                        int transactions = rs.getInt("total_transactions");
                        int uniqueProducts = rs.getInt("unique_products");
                        int totalItems = rs.getInt("total_items");
                        
                        report.append("📈 PERFORMANCE METRICS\n");
                        report.append("─────────────────────────────────────\n");
                        report.append(String.format("💰 Total Revenue:      ₹%s\n", df.format(totalRevenue)));
                        report.append(String.format("🧾 Total Bills:        %d\n", transactions));
                        report.append(String.format("📦 Unique Products:    %d\n", uniqueProducts));
                        report.append(String.format("🛍️  Total Items Sold:   %d\n\n", totalItems));

                        report.append("💳 TRANSACTION INSIGHTS\n");
                        report.append("─────────────────────────────────────\n");
                        report.append(String.format("📊 Average Bill:       ₹%s\n", df.format(rs.getDouble("avg_transaction"))));
                        report.append(String.format("⭐ Highest Bill:       ₹%s\n", df.format(rs.getDouble("max_transaction"))));
                        report.append(String.format("📌 Lowest Bill:        ₹%s\n", df.format(rs.getDouble("min_transaction"))));
                        if (transactions > 0) {
                            report.append(String.format("🛒 Items per Bill:     %.1f\n\n", (double)totalItems/transactions));
                        }

                        totalRevenueLabel.setText(String.format("Total Revenue: ₹%s", df.format(totalRevenue)));
                    }
                }

                // Revenue by category with growth
                query = "SELECT p.category, " +
                       "COUNT(DISTINCT bi.product_id) as unique_products, " +
                       "SUM(bi.quantity) as total_items, " +
                       "SUM(bi.total_price) as category_revenue, " +
                       "COUNT(DISTINCT b.bill_id) as category_transactions " +
                       "FROM products p " +
                       "JOIN bill_items bi ON p.product_id = bi.product_id " +
                       "JOIN bills b ON bi.bill_id = b.bill_id " +
                       "WHERE b.shop_id = ? AND " + dateCondition +
                       " GROUP BY p.category " +
                       "ORDER BY category_revenue DESC";

                try (PreparedStatement ps = conn.prepareStatement(query)) {
                    ps.setInt(1, shopId);
                    ResultSet rs = ps.executeQuery();

                    report.append("📊 CATEGORY PERFORMANCE\n");
                    report.append("─────────────────────────────────────\n");
                    report.append(String.format("%-15s %-8s %-8s %-8s %12s\n",
                        "Category", "Products", "Items", "Bills", "Revenue"));
                    report.append("─────────────────────────────────────\n");

                    boolean hasData = false;
                    while (rs.next()) {
                        hasData = true;
                        String category = rs.getString("category");
                        int uniqueProducts = rs.getInt("unique_products");
                        int totalItems = rs.getInt("total_items");
                        int categoryTransactions = rs.getInt("category_transactions");
                        double revenue = rs.getDouble("category_revenue");

                        report.append(String.format("%-15s %-8d %-8d %-8d ₹%10s\n",
                            truncateString(category, 15),
                            uniqueProducts,
                            totalItems,
                            categoryTransactions,
                            df.format(revenue)));
                    }

                    if (!hasData) {
                        report.append("No revenue data found for this period.\n");
                    }
                }

                // Time-based analysis
                if (!dateCondition.equals("1=1")) { // Not "All Time"
                    query = "SELECT " +
                           "HOUR(bill_date) as hour_of_day, " +
                           "COUNT(*) as num_transactions, " +
                           "SUM(total_amount) as hourly_revenue " +
                           "FROM bills " +
                           "WHERE shop_id = ? AND " + dateCondition +
                           " GROUP BY HOUR(bill_date) " +
                           "ORDER BY hour_of_day";

                    try (PreparedStatement ps = conn.prepareStatement(query)) {
                        ps.setInt(1, shopId);
                        ResultSet rs = ps.executeQuery();

                        report.append("\n⏰ PEAK HOURS ANALYSIS\n");
                        report.append("─────────────────────────────────────\n");
                        report.append(String.format("%-12s %-8s %12s\n", "Hour", "Bills", "Revenue"));
                        report.append("─────────────────────────────────────\n");

                        while (rs.next()) {
                            int hour = rs.getInt("hour_of_day");
                            String timeSlot = String.format("%02d:00-%02d:00", hour, (hour + 1) % 24);
                            report.append(String.format("%-12s %-8d ₹%10s\n",
                                timeSlot,
                                rs.getInt("num_transactions"),
                                df.format(rs.getDouble("hourly_revenue"))));
                        }
                    }
                }

            } catch (SQLException e) {
                report.append("❌ Error generating revenue analysis: ").append(e.getMessage());
                totalRevenueLabel.setText("Error loading data");
            }

            reportArea.setText(report.toString());
            reportArea.setForeground(UIConstants.TEXT_DARK);
        }
    }
}