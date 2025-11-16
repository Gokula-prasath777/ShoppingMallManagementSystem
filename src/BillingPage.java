import java.awt.*;
import java.awt.List; // Using AWT List
import java.awt.event.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class BillingPage extends Frame {
    private Panel productPanel, cartPanel, totalPanel;
    private List productList, cartList;
    private TextField customerNameField, quantityField, searchField;
    private Label totalLabel, messageLabel;
    private Button addToCartBtn, removeFromCartBtn, generateBillBtn, backBtn;
    private int shopId;
    private Map<String, ProductInfo> productsMap = new HashMap<>();
    private Map<String, CartItem> cartMap = new HashMap<>();
    private double totalAmount = 0.0;

    private static class ProductInfo {
        int id;
        String name;
        double price;
        int availableQty;
        
        ProductInfo(int id, String name, double price, int qty) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.availableQty = qty;
        }
    }

    private static class CartItem {
        int productId;
        String name;
        double pricePerUnit;
        int quantity;
        
        CartItem(int id, String name, double price, int qty) {
            this.productId = id;
            this.name = name;
            this.pricePerUnit = price;
            this.quantity = qty;
        }
        
        double getTotal() {
            return pricePerUnit * quantity;
        }
        
        @Override
        public String toString() {
            return String.format("%s (Qty: %d) - ₹%.2f", name, quantity, getTotal());
        }
    }

    public BillingPage(int shopId) {
        this.shopId = shopId;
        setupUI();
        loadProducts();
    }

    private void setupUI() {
        setTitle("Billing Management");
        setSize(1200, 700);
        setBackground(UIConstants.PRIMARY_LIGHT);
        setLayout(new BorderLayout(10, 10));

        // Top Panel with Title
        Panel titlePanel = UIConstants.createStyledPanel(new BorderLayout());
        titlePanel.setPreferredSize(new Dimension(1200, 60));
        
        Label titleLabel = new Label("Billing Management", Label.LEFT);
        titleLabel.setFont(UIConstants.HEADING_FONT);
        titleLabel.setForeground(UIConstants.PRIMARY_DARK);
        titlePanel.add(titleLabel, BorderLayout.WEST);
        
        Panel searchPanel = new Panel(new FlowLayout(FlowLayout.RIGHT));
        searchField = new TextField(20);
        searchField.setFont(UIConstants.NORMAL_FONT);
        Button searchBtn = createStyledButton("🔍 Search");
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        titlePanel.add(searchPanel, BorderLayout.EAST);
        
        add(titlePanel, BorderLayout.NORTH);

        // Main Content Panel
        Panel mainPanel = new Panel(new GridLayout(1, 2, 10, 0));

        // Left Panel - Products
        Panel leftPanel = new Panel(new BorderLayout(5, 5));
        productPanel = new Panel(new BorderLayout(5, 5));
        productPanel.setBackground(Color.WHITE);
        
        Label productsLabel = new Label("Available Products", Label.CENTER);
        productsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        productPanel.add(productsLabel, BorderLayout.NORTH);
        
        productList = new List();
        productList.setFont(UIConstants.NORMAL_FONT);
        productPanel.add(productList, BorderLayout.CENTER);
        
        Panel productControlPanel = new Panel(new FlowLayout());
        Label qtyLabel = new Label("Quantity:");
        qtyLabel.setFont(UIConstants.NORMAL_FONT);
        quantityField = new TextField("1", 5);
        quantityField.setFont(UIConstants.NORMAL_FONT);
        addToCartBtn = createStyledButton("➕ Add to Cart");
        
        productControlPanel.add(qtyLabel);
        productControlPanel.add(quantityField);
        productControlPanel.add(addToCartBtn);
        productPanel.add(productControlPanel, BorderLayout.SOUTH);
        
        leftPanel.add(productPanel, BorderLayout.CENTER);

        // Right Panel - Cart
        Panel rightPanel = new Panel(new BorderLayout(5, 5));
        cartPanel = new Panel(new BorderLayout(5, 5));
        cartPanel.setBackground(Color.WHITE);
        
        Panel cartHeader = new Panel(new BorderLayout());
        Label cartLabel = new Label("Shopping Cart", Label.LEFT);
        cartLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        Panel customerPanel = new Panel(new FlowLayout(FlowLayout.RIGHT));
        Label customerLabel = new Label("Customer Name:");
        customerLabel.setFont(UIConstants.NORMAL_FONT);
        customerNameField = new TextField(20);
        customerNameField.setFont(UIConstants.NORMAL_FONT);
        customerPanel.add(customerLabel);
        customerPanel.add(customerNameField);
        
        cartHeader.add(cartLabel, BorderLayout.WEST);
        cartHeader.add(customerPanel, BorderLayout.EAST);
        cartPanel.add(cartHeader, BorderLayout.NORTH);
        
        cartList = new List();
        cartList.setFont(UIConstants.NORMAL_FONT);
        cartPanel.add(cartList, BorderLayout.CENTER);
        
        Panel cartControlPanel = new Panel(new FlowLayout());
        removeFromCartBtn = createStyledButton("❌ Remove Item");
        generateBillBtn = createStyledButton("💰 Generate Bill");
        cartControlPanel.add(removeFromCartBtn);
        cartControlPanel.add(generateBillBtn);
        cartPanel.add(cartControlPanel, BorderLayout.SOUTH);
        
        totalPanel = new Panel(new FlowLayout(FlowLayout.RIGHT));
        totalLabel = new Label("Total Amount: ₹0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setForeground(UIConstants.PRIMARY_DARK);
        totalPanel.add(totalLabel);
        
        rightPanel.add(cartPanel, BorderLayout.CENTER);
        rightPanel.add(totalPanel, BorderLayout.SOUTH);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        add(mainPanel, BorderLayout.CENTER);

        // Bottom Panel
        Panel bottomPanel = new Panel(new BorderLayout());
        messageLabel = new Label("", Label.LEFT);
        messageLabel.setForeground(Color.RED);
        messageLabel.setFont(UIConstants.NORMAL_FONT);
        backBtn = createStyledButton("⬅ Back to Dashboard");
        
        bottomPanel.add(messageLabel, BorderLayout.WEST);
        bottomPanel.add(backBtn, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // Add Event Listeners
        addToCartBtn.addActionListener(e -> addToCart());
        removeFromCartBtn.addActionListener(e -> removeFromCart());
        generateBillBtn.addActionListener(e -> generateBill());
        backBtn.addActionListener(e -> goBack());
        searchBtn.addActionListener(e -> searchProducts());
        searchField.addActionListener(e -> searchProducts());

        productList.addItemListener(e -> updateAddButtonState());
        cartList.addItemListener(e -> updateRemoveButtonState());

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        // Initial button states
        updateAddButtonState();
        updateRemoveButtonState();

        setLocationRelativeTo(null);
    }

    private Button createStyledButton(String label) {
        Button btn = new Button(label);
        btn.setBackground(UIConstants.PRIMARY_DARK);
        btn.setForeground(UIConstants.TEXT_LIGHT);
        btn.setFont(UIConstants.NORMAL_FONT);
        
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

    private void loadProducts() {
        productsMap.clear();
        productList.removeAll();
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT product_id, product_name, price, quantity FROM products WHERE shop_id = ? AND quantity > 0")) {
            
            ps.setInt(1, shopId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("product_id");
                String name = rs.getString("product_name");
                double price = rs.getDouble("price");
                int qty = rs.getInt("quantity");
                
                String displayText = String.format("%s - ₹%.2f (Available: %d)", name, price, qty);
                productsMap.put(displayText, new ProductInfo(id, name, price, qty));
                productList.add(displayText);
            }
        } catch (SQLException e) {
            messageLabel.setText("Error loading products: " + e.getMessage());
        }
    }

    private void searchProducts() {
        String searchTerm = searchField.getText().toLowerCase();
        productList.removeAll();
        
        productsMap.keySet().stream()
            .filter(item -> item.toLowerCase().contains(searchTerm))
            .forEach(productList::add);
    }

    private void addToCart() {
        String selected = productList.getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Please select a product");
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityField.getText());
            if (quantity <= 0) {
                messageLabel.setText("Please enter a valid quantity");
                return;
            }

            ProductInfo product = productsMap.get(selected);
            if (product.availableQty < quantity) {
                messageLabel.setText("Not enough quantity available");
                return;
            }

            String cartKey = product.name;
            CartItem existingItem = cartMap.get(cartKey);
            
            if (existingItem != null) {
                if (existingItem.quantity + quantity > product.availableQty) {
                    messageLabel.setText("Not enough quantity available");
                    return;
                }
                existingItem.quantity += quantity;
            } else {
                cartMap.put(cartKey, new CartItem(product.id, product.name, product.price, quantity));
            }

            updateCartDisplay();
            messageLabel.setText("");
        } catch (NumberFormatException e) {
            messageLabel.setText("Please enter a valid quantity");
        }
    }

    private void removeFromCart() {
        String selected = cartList.getSelectedItem();
        if (selected != null) {
            String productName = selected.split(" \\(Qty:")[0];
            cartMap.remove(productName);
            updateCartDisplay();
        }
    }

    private void updateCartDisplay() {
        cartList.removeAll();
        totalAmount = 0.0;
        
        for (CartItem item : cartMap.values()) {
            cartList.add(item.toString());
            totalAmount += item.getTotal();
        }
        
        totalLabel.setText(String.format("Total Amount: ₹%.2f", totalAmount));
    }

    private void generateBill() {
        if (cartMap.isEmpty()) {
            messageLabel.setText("Cart is empty");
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
                // Create bill
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO bills (customer_name, total_amount, shop_id) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, customerName);
                    ps.setDouble(2, totalAmount);
                    ps.setInt(3, shopId);
                    ps.executeUpdate();

                    ResultSet rs = ps.getGeneratedKeys();
                    if (rs.next()) {
                        int billId = rs.getInt(1);
                        
                        // Add bill items
                        try (PreparedStatement psItems = conn.prepareStatement(
                                "INSERT INTO bill_items (bill_id, product_id, quantity, price_per_unit, total_price) VALUES (?, ?, ?, ?, ?)")) {
                            
                            // Update product quantities
                            PreparedStatement psUpdate = conn.prepareStatement(
                                    "UPDATE products SET quantity = quantity - ? WHERE product_id = ?");
                            
                            for (CartItem item : cartMap.values()) {
                                // Add bill item
                                psItems.setInt(1, billId);
                                psItems.setInt(2, item.productId);
                                psItems.setInt(3, item.quantity);
                                psItems.setDouble(4, item.pricePerUnit);
                                psItems.setDouble(5, item.getTotal());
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
                        
                        // Clear cart and reload products
                        cartMap.clear();
                        updateCartDisplay();
                        loadProducts();
                        customerNameField.setText("");
                    }
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Error generating bill: " + e.getMessage());
        }
    }

    private void updateAddButtonState() {
        addToCartBtn.setEnabled(productList.getSelectedIndex() != -1);
    }

    private void updateRemoveButtonState() {
        removeFromCartBtn.setEnabled(cartList.getSelectedIndex() != -1);
    }

    private void goBack() {
        dispose();
    }
}