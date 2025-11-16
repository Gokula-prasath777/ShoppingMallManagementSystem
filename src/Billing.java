import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Billing extends Frame {
    private TextField customerNameField;
    private Choice productChoice;
    private TextField quantityField;
    private TextArea billArea;
    private Label totalLabel;
    private double total = 0.0;

    public Billing() {
        setTitle("Billing");
        setSize(700, 500);
        setLayout(new BorderLayout(10, 10));

        // Top panel for customer info
        Panel topPanel = new Panel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.add(new Label("Customer Name:"));
        customerNameField = new TextField(30);
        topPanel.add(customerNameField);
        add(topPanel, BorderLayout.NORTH);

        // Center panel split into left and right
        Panel centerPanel = new Panel(new GridLayout(1, 2, 10, 0));

        // Left side - Add items
        Panel leftPanel = new Panel(new GridLayout(6, 2, 5, 5));
        leftPanel.add(new Label("Select Product:"));
        productChoice = new Choice();
        leftPanel.add(productChoice);

        leftPanel.add(new Label("Quantity:"));
        quantityField = new TextField("1");
        leftPanel.add(quantityField);

        Button addItemBtn = new Button("Add Item");
        addItemBtn.addActionListener(e -> addItemToBill());
        leftPanel.add(addItemBtn);

        centerPanel.add(leftPanel);

        // Right side - Bill preview
        Panel rightPanel = new Panel(new BorderLayout(5, 5));
        billArea = new TextArea();
        billArea.setEditable(false);
        rightPanel.add(billArea, BorderLayout.CENTER);
        
        totalLabel = new Label("Total: $0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        rightPanel.add(totalLabel, BorderLayout.SOUTH);
        
        centerPanel.add(rightPanel);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom panel for buttons
        Panel bottomPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        Button generateBillBtn = new Button("Generate Bill");
        Button clearBtn = new Button("Clear");
        Button closeBtn = new Button("Close");

        generateBillBtn.addActionListener(e -> generateBill());
        clearBtn.addActionListener(e -> clearBill());
        closeBtn.addActionListener(e -> dispose());

        bottomPanel.add(generateBillBtn);
        bottomPanel.add(clearBtn);
        bottomPanel.add(closeBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // Window closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        loadProducts();
        initializeBillArea();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadProducts() {
        try (Connection conn = DBConnect.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT p.*, s.shop_name FROM products p " +
                     "JOIN shops s ON p.shop_id = s.shop_id " +
                     "WHERE p.quantity > 0 " +
                     "ORDER BY p.product_name")) {
            
            productChoice.removeAll();
            while (rs.next()) {
                String item = String.format("%s - $%.2f (%d available) [ID: %d]",
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getInt("product_id"));
                productChoice.add(item);
            }
        } catch (SQLException e) {
            billArea.setText("Error loading products: " + e.getMessage());
        }
    }

    private void initializeBillArea() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        billArea.setText("===== SHOPPING MALL BILLING =====\n");
        billArea.append("Date: " + sdf.format(new Date()) + "\n");
        billArea.append("==============================\n\n");
    }

    private void addItemToBill() {
        if (productChoice.getItemCount() == 0) {
            billArea.append("No products available!\n");
            return;
        }
        String selected = productChoice.getSelectedItem();
        int productId;
        try {
            int idStart = selected.lastIndexOf("[ID: ");
            if (idStart == -1) throw new NumberFormatException("Product ID marker not found");
            idStart += 5; // skip "[ID: "
            int idEnd = selected.lastIndexOf("]");
            String idStr = selected.substring(idStart, idEnd).trim();
            productId = Integer.parseInt(idStr);
        } catch (NumberFormatException nfe) {
            billArea.append("Error parsing selected product ID. Please reselect the product.\n");
            return;
        }

        int quantity;
        try {
            String qText = quantityField.getText().trim();
            if (qText.isEmpty()) throw new NumberFormatException("empty");
            quantity = Integer.parseInt(qText);
        } catch (NumberFormatException nfe) {
            billArea.append("Invalid quantity format! Enter a positive integer.\n");
            return;
        }

        if (quantity <= 0) {
            billArea.append("Invalid quantity! Quantity must be greater than zero.\n");
            return;
        }

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM products WHERE product_id = ? AND quantity >= ?")) {
            
            ps.setInt(1, productId);
            ps.setInt(2, quantity);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String productName = rs.getString("product_name");
                    double price = rs.getDouble("price");
                    double itemTotal = price * quantity;
                    total += itemTotal;

                    billArea.append(String.format("%s x %d @ $%.2f = $%.2f\n",
                        productName, quantity, price, itemTotal));
                    totalLabel.setText(String.format("Total: $%.2f", total));

                    // Update stock
                    try (PreparedStatement updatePs = conn.prepareStatement(
                            "UPDATE products SET quantity = quantity - ? WHERE product_id = ?")) {
                        updatePs.setInt(1, quantity);
                        updatePs.setInt(2, productId);
                        updatePs.executeUpdate();
                    }

                    loadProducts(); // Refresh product list
                } else {
                    billArea.append("Insufficient stock!\n");
                }
            }
        } catch (SQLException e) {
            billArea.append("Error: " + e.getMessage() + "\n");
        }
    }

    private void generateBill() {
        String customerName = customerNameField.getText().trim();
        if (customerName.isEmpty()) {
            billArea.append("Please enter customer name!\n");
            return;
        }
        if (total <= 0) {
            billArea.append("No items in bill!\n");
            return;
        }

        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            conn.setAutoCommit(false);  // Start transaction

            // Insert bill
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO bills (customer_name, total_amount) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                
                ps.setString(1, customerName);
                ps.setDouble(2, total);
                ps.executeUpdate();

                int billId;
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        billId = rs.getInt(1);
                        
                        // Parse bill items from bill area text
                        String[] lines = billArea.getText().split("\n");
                        PreparedStatement psItems = conn.prepareStatement(
                            "INSERT INTO bill_items (bill_id, product_id, quantity, price_per_unit, total_price) " +
                            "VALUES (?, ?, ?, ?, ?)");
                        
                        for (String line : lines) {
                            if (line.contains(" x ") && line.contains(" @ $")) {
                                String[] parts = line.split(" x | @ \\$| = \\$");
                                String productName = parts[0].trim();
                                int quantity = Integer.parseInt(parts[1].trim());
                                double pricePerUnit = Double.parseDouble(parts[2].trim());
                                double totalPrice = Double.parseDouble(parts[3].trim());
                                
                                // Get product_id for the product name
                                try (PreparedStatement psProduct = conn.prepareStatement(
                                        "SELECT product_id FROM products WHERE product_name = ?")) {
                                    psProduct.setString(1, productName);
                                    ResultSet rsProduct = psProduct.executeQuery();
                                    if (rsProduct.next()) {
                                        int productId = rsProduct.getInt("product_id");
                                        
                                        psItems.setInt(1, billId);
                                        psItems.setInt(2, productId);
                                        psItems.setInt(3, quantity);
                                        psItems.setDouble(4, pricePerUnit);
                                        psItems.setDouble(5, totalPrice);
                                        psItems.executeUpdate();
                                    }
                                }
                            }
                        }
                        
                        // Commit transaction
                        conn.commit();
                        
                        billArea.append("\n==============================\n");
                        billArea.append("Bill generated successfully!\n");
                        billArea.append("Bill ID: " + billId + "\n");
                        billArea.append("Customer: " + customerName + "\n");
                        billArea.append(String.format("Total Amount: $%.2f\n", total));
                        billArea.append("==============================\n");
                        
                        // Clear after successful generation
                        customerNameField.setText("");
                        quantityField.setText("1");
                        total = 0.0;
                        totalLabel.setText("Total: $0.00");
                    }
                }
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();  // Rollback on error
                } catch (SQLException ex) {
                    billArea.append("Error rolling back transaction: " + ex.getMessage() + "\n");
                }
            }
            billArea.append("Error generating bill: " + e.getMessage() + "\n");
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);  // Reset auto-commit
                    conn.close();
                } catch (SQLException e) {
                    billArea.append("Error closing connection: " + e.getMessage() + "\n");
                }
            }
        }
    }

    private void clearBill() {
        customerNameField.setText("");
        quantityField.setText("1");
        total = 0.0;
        totalLabel.setText("Total: $0.00");
        initializeBillArea();
    }
}