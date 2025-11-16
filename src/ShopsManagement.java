import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class ShopsManagement extends Frame {
    private List shopsList;
    private TextField nameField, ownerField, contactField;
    private Label messageLabel;
    private static final Color THEME_BACKGROUND = new Color(235, 242, 250);
    private static final Color THEME_DARK = new Color(25, 118, 210);
    private static final Color THEME_MEDIUM = new Color(100, 181, 246);
    private static final Color THEME_LIGHT = new Color(187, 222, 251);

    public ShopsManagement() {
        setTitle("Shops Management");
        setSize(700, 500);
        setLayout(new BorderLayout(10, 10));
        setBackground(THEME_BACKGROUND);

        // Left panel for shops list
        Panel leftPanel = new Panel(new BorderLayout());
        shopsList = new List();
        shopsList.addItemListener(e -> loadShopDetails());
        leftPanel.add(new Label("Shops"), BorderLayout.NORTH);
        leftPanel.add(shopsList, BorderLayout.CENTER);
        add(leftPanel, BorderLayout.WEST);

        // Right panel for details
        Panel rightPanel = new Panel(new GridLayout(8, 2, 5, 5));
        rightPanel.add(new Label("Shop Name:"));
        nameField = new TextField();
        rightPanel.add(nameField);

        rightPanel.add(new Label("Owner Name:"));
        ownerField = new TextField();
        rightPanel.add(ownerField);

        rightPanel.add(new Label("Contact Number:"));
        contactField = new TextField();
        rightPanel.add(contactField);

        Button addBtn = new Button("Add New");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");
        Button clearBtn = new Button("Clear");

        rightPanel.add(addBtn);
        rightPanel.add(updateBtn);
        rightPanel.add(deleteBtn);
        rightPanel.add(clearBtn);

        messageLabel = new Label("");
        messageLabel.setForeground(Color.RED);
        rightPanel.add(messageLabel);

        add(rightPanel, BorderLayout.CENTER);

        // Add button actions
        addBtn.addActionListener(e -> addShop());
        updateBtn.addActionListener(e -> updateShop());
        deleteBtn.addActionListener(e -> deleteShop());
        clearBtn.addActionListener(e -> clearFields());

        // Window closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        loadShops();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadShops() {
        try (Connection conn = DBConnect.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM shops ORDER BY shop_name")) {
            
            shopsList.removeAll();
            while (rs.next()) {
                shopsList.add(rs.getString("shop_name") + " (ID: " + rs.getInt("shop_id") + ")");
            }
        } catch (SQLException e) {
            messageLabel.setText("Error loading shops: " + e.getMessage());
        }
    }

    private void loadShopDetails() {
        if (shopsList.getSelectedIndex() == -1) return;
        
        String selected = shopsList.getSelectedItem();
        int shopId = Integer.parseInt(selected.substring(selected.lastIndexOf("ID: ") + 4, selected.length() - 1));

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM shops WHERE shop_id = ?")) {
            
            ps.setInt(1, shopId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nameField.setText(rs.getString("shop_name"));
                    ownerField.setText(rs.getString("owner_name"));
                    contactField.setText(rs.getString("contact_number"));
                }
            }
        } catch (SQLException e) {
            messageLabel.setText("Error loading shop details: " + e.getMessage());
        }
    }

    private void addShop() {
        if (!validateFields()) return;

        // Open product selector dialog
        MultipleProductSelector productSelector = new MultipleProductSelector(this);
        productSelector.setVisible(true);

        if (!productSelector.isConfirmed()) {
            return; // User cancelled
        }

        Vector<MultipleProductSelector.ProductEntry> selectedProducts = productSelector.getSelectedProducts();

        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false); // Start transaction

            try {
                // First insert the shop
                int shopId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO shops (shop_name, owner_name, contact_number) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    
                    ps.setString(1, nameField.getText().trim());
                    ps.setString(2, ownerField.getText().trim());
                    ps.setString(3, contactField.getText().trim());
                    ps.executeUpdate();

                    // Get the generated shop ID
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            shopId = rs.getInt(1);
                        } else {
                            throw new SQLException("Failed to get shop ID");
                        }
                    }
                }

                // Then insert the products
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO products (product_name, price, quantity, shop_id) VALUES (?, ?, ?, ?)")) {
                    
                    for (MultipleProductSelector.ProductEntry product : selectedProducts) {
                        ps.setString(1, product.name);
                        ps.setDouble(2, product.price);
                        ps.setInt(3, product.quantity);
                        ps.setInt(4, shopId);
                        ps.executeUpdate();
                    }
                }

                conn.commit(); // Commit transaction
                messageLabel.setForeground(Color.GREEN);
                messageLabel.setText("Shop and products added successfully!");
                loadShops();
                clearFields();

            } catch (SQLException e) {
                conn.rollback(); // Rollback on error
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Error adding shop and products: " + e.getMessage());
        }
    }

    private void updateShop() {
        if (shopsList.getSelectedIndex() == -1) {
            messageLabel.setText("Please select a shop to update");
            return;
        }
        if (!validateFields()) return;

        String selected = shopsList.getSelectedItem();
        int shopId = Integer.parseInt(selected.substring(selected.lastIndexOf("ID: ") + 4, selected.length() - 1));

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE shops SET shop_name=?, owner_name=?, contact_number=? WHERE shop_id=?")) {
            
            ps.setString(1, nameField.getText().trim());
            ps.setString(2, ownerField.getText().trim());
            ps.setString(3, contactField.getText().trim());
            ps.setInt(4, shopId);
            ps.executeUpdate();

            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("Shop updated successfully!");
            loadShops();
        } catch (SQLException e) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Error updating shop: " + e.getMessage());
        }
    }

    private void deleteShop() {
        if (shopsList.getSelectedIndex() == -1) {
            messageLabel.setText("Please select a shop to delete");
            return;
        }

        String selected = shopsList.getSelectedItem();
        int shopId = Integer.parseInt(selected.substring(selected.lastIndexOf("ID: ") + 4, selected.length() - 1));

        // Create confirmation dialog
        Frame confirmDialog = new Frame("Confirm Delete");
        confirmDialog.setSize(300, 150);
        confirmDialog.setLayout(new BorderLayout(10, 10));
        confirmDialog.setBackground(THEME_BACKGROUND);

        Label confirmMsg = new Label("Are you sure you want to delete this shop?", Label.CENTER);
        confirmDialog.add(confirmMsg, BorderLayout.CENTER);

        Panel buttonPanel = new Panel(new FlowLayout());
        Button yesBtn = new Button("Yes");
        Button noBtn = new Button("No");

        yesBtn.addActionListener(e -> {
            try (Connection conn = DBConnect.getConnection()) {
                // First update products to set shop_id to NULL
                try (PreparedStatement psUpdate = conn.prepareStatement(
                        "UPDATE products SET shop_id = NULL WHERE shop_id = ?")) {
                    psUpdate.setInt(1, shopId);
                    psUpdate.executeUpdate();
                }

                // Then delete the shop
                try (PreparedStatement psDelete = conn.prepareStatement(
                        "DELETE FROM shops WHERE shop_id = ?")) {
                    psDelete.setInt(1, shopId);
                    psDelete.executeUpdate();

                    messageLabel.setForeground(THEME_DARK);
                    messageLabel.setText("Shop deleted successfully!");
                    loadShops();
                    clearFields();
                }
                
                confirmDialog.dispose();
            } catch (SQLException ex) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("Error deleting shop: " + ex.getMessage());
                confirmDialog.dispose();
            }
        });

        noBtn.addActionListener(e -> confirmDialog.dispose());

        buttonPanel.add(yesBtn);
        buttonPanel.add(noBtn);
        confirmDialog.add(buttonPanel, BorderLayout.SOUTH);

        // Window listener for the dialog
        confirmDialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                confirmDialog.dispose();
            }
        });

        confirmDialog.setLocationRelativeTo(this);
        confirmDialog.setVisible(true);
    }

    private void clearFields() {
        nameField.setText("");
        ownerField.setText("");
        contactField.setText("");
        shopsList.deselect(shopsList.getSelectedIndex());
        messageLabel.setText("");
    }

    private boolean validateFields() {
        if (nameField.getText().trim().isEmpty() ||
            ownerField.getText().trim().isEmpty() ||
            contactField.getText().trim().isEmpty()) {
            messageLabel.setText("Please fill all fields");
            return false;
        }
        return true;
    }
}