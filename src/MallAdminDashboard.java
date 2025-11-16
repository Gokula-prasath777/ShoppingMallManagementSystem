import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class MallAdminDashboard extends Frame {
    private List shopList;
    private TextArea detailsArea;
    private Button viewShopBtn, deleteShopBtn, reportsBtn, logoutBtn;
    private Label titleLabel, messageLabel;

    public MallAdminDashboard() {
        setTitle("Mall Admin Dashboard");
        setSize(1100, 700);
        setLayout(new BorderLayout(0, 0));
        setBackground(UIConstants.PRIMARY_LIGHT);

        // Top Panel with Title and Controls
        Panel topPanel = UIConstants.createStyledPanel(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(1100, 60));
        
        // Title area
        Panel titleArea = new Panel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        titleArea.setBackground(UIConstants.PRIMARY_LIGHT);
        
        titleLabel = new Label("Mall Administration", Label.LEFT);
        titleLabel.setFont(UIConstants.HEADING_FONT);
        titleLabel.setForeground(UIConstants.PRIMARY_DARK);
        titleArea.add(titleLabel);
        
        // Add admin badge
        Label adminBadge = new Label("👑 Admin");
        adminBadge.setFont(UIConstants.NORMAL_FONT);
        adminBadge.setForeground(UIConstants.TEXT_MEDIUM);
        titleArea.add(adminBadge);
        
        topPanel.add(titleArea, BorderLayout.WEST);
        
        // Separator
        Panel separator = new Panel();
        separator.setBackground(UIConstants.PRIMARY_MEDIUM);
        separator.setPreferredSize(new Dimension(1100, 2));
        topPanel.add(separator, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);

        // Left Panel - Shop List
        Panel leftPanel = UIConstants.createStyledPanel(new BorderLayout(0, 0));
        leftPanel.setPreferredSize(new Dimension(280, 0));
        
        // Shops header
        Panel shopHeader = new Panel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        shopHeader.setBackground(UIConstants.PRIMARY_DARK);
        Label shopsLabel = new Label("🏬 Registered Shops");
        shopsLabel.setFont(UIConstants.HEADING_FONT);
        shopsLabel.setForeground(UIConstants.TEXT_LIGHT);
        shopHeader.add(shopsLabel);
        leftPanel.add(shopHeader, BorderLayout.NORTH);
        
        // Shops list with custom background
        shopList = new List();
        shopList.setBackground(Color.WHITE);
        shopList.setFont(UIConstants.NORMAL_FONT);
        Panel listPanel = new Panel(new BorderLayout());
        listPanel.setBackground(UIConstants.PRIMARY_DARK);
        listPanel.add(shopList, BorderLayout.CENTER);
        leftPanel.add(listPanel, BorderLayout.CENTER);
        
        // Buttons panel
        Panel buttonPanel = new Panel(new GridLayout(4, 1, 0, 1));
        buttonPanel.setBackground(UIConstants.PRIMARY_DARK);
        
        viewShopBtn = createStyledButton("👁 View Details");
        deleteShopBtn = createStyledButton("❌ Delete Shop");
        reportsBtn = createStyledButton("📊 Mall Reports");
        logoutBtn = createStyledButton("🚪 Logout");
        
        buttonPanel.add(viewShopBtn);
        buttonPanel.add(deleteShopBtn);
        buttonPanel.add(reportsBtn);
        buttonPanel.add(logoutBtn);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(leftPanel, BorderLayout.WEST);

        // Center Panel - Details Area
        Panel centerPanel = new Panel(new BorderLayout(5, 5));
        detailsArea = new TextArea();
        detailsArea.setEditable(false);
        centerPanel.add(detailsArea, BorderLayout.CENTER);
        
        messageLabel = new Label("", Label.CENTER);
        messageLabel.setForeground(Color.RED);
        centerPanel.add(messageLabel, BorderLayout.SOUTH);
        
        add(centerPanel, BorderLayout.CENTER);

        // Add Button Actions
        viewShopBtn.addActionListener(e -> viewShopDetails());
        deleteShopBtn.addActionListener(e -> deleteShop());
        reportsBtn.addActionListener(e -> showMallReports());
        logoutBtn.addActionListener(e -> logout());

        // Window closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
                new UserTypeSelection().setVisible(true);
            }
        });

        loadShops();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadShops() {
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT s.*, so.username as owner_username " +
                     "FROM shops s " +
                     "JOIN shop_owners so ON s.shop_owner_id = so.user_id " +
                     "ORDER BY s.shop_name")) {
            
            ResultSet rs = ps.executeQuery();
            shopList.removeAll();
            
            while (rs.next()) {
                shopList.add(rs.getString("shop_name") +
                           " (Owner: " + rs.getString("owner_username") + ")");
            }
        } catch (SQLException e) {
            messageLabel.setText("Error loading shops: " + e.getMessage());
        }
    }

    private void viewShopDetails() {
        if (shopList.getSelectedIndex() == -1) {
            messageLabel.setText("Please select a shop");
            return;
        }

        String shopName = shopList.getSelectedItem().split(" \\(Owner:")[0];

        try (Connection conn = DBConnect.getConnection()) {
            // Get shop details
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT s.*, so.username, so.email, so.phone " +
                    "FROM shops s " +
                    "JOIN shop_owners so ON s.shop_owner_id = so.user_id " +
                    "WHERE s.shop_name = ?")) {
                
                ps.setString(1, shopName);
                ResultSet rs = ps.executeQuery();
                
                if (rs.next()) {
                    String owner = rs.getString("username");
                    String email = rs.getString("email");
                    String phone = rs.getString("phone");
                    String description = rs.getString("description");
                    int shopId = rs.getInt("shop_id");
                    int totalProducts = 0;
                    double inventoryValue = 0.0;
                    int totalBills = 0;
                    double totalRevenue = 0.0;

                    // Get product count and total value
                    try (PreparedStatement psProducts = conn.prepareStatement(
                            "SELECT COUNT(*) as product_count, " +
                            "SUM(price * quantity) as inventory_value " +
                            "FROM products WHERE shop_id = ?")) {
                        
                        psProducts.setInt(1, shopId);
                        ResultSet rsProducts = psProducts.executeQuery();
                        
                        if (rsProducts.next()) {
                            totalProducts = rsProducts.getInt("product_count");
                            inventoryValue = rsProducts.getDouble("inventory_value");
                        }
                    }

                    // Get sales summary
                    try (PreparedStatement psSales = conn.prepareStatement(
                            "SELECT COUNT(*) as total_bills, " +
                            "SUM(total_amount) as total_revenue " +
                            "FROM bills WHERE shop_id = ?")) {
                        
                        psSales.setInt(1, shopId);
                        ResultSet rsSales = psSales.executeQuery();
                        
                        if (rsSales.next()) {
                            totalBills = rsSales.getInt("total_bills");
                            totalRevenue = rsSales.getDouble("total_revenue");
                        }
                    }

                    // Show modern UI report
                    new ShopDetailReport(this, shopName, owner, email, phone, 
                        description, totalProducts, inventoryValue, 
                        totalBills, totalRevenue).setVisible(true);
                }
            }
        } catch (SQLException e) {
            messageLabel.setText("Error loading shop details: " + e.getMessage());
        }
    }

    private void deleteShop() {
        if (shopList.getSelectedIndex() == -1) {
            messageLabel.setText("Please select a shop");
            return;
        }

        String shopName = shopList.getSelectedItem().split(" \\(Owner:")[0];

        // Create confirmation dialog
        Frame confirmDialog = new Frame("Confirm Delete");
        confirmDialog.setSize(300, 150);
        confirmDialog.setLayout(new BorderLayout(10, 10));
        confirmDialog.setBackground(UIConstants.PRIMARY_LIGHT);

        Label confirmMsg = new Label("Are you sure you want to delete " + shopName + "?", Label.CENTER);
        confirmDialog.add(confirmMsg, BorderLayout.CENTER);

        Panel buttonPanel = new Panel(new FlowLayout());
        Button yesBtn = new Button("Yes");
        Button noBtn = new Button("No");

        yesBtn.addActionListener(e -> {
            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "DELETE FROM shops WHERE shop_name = ?")) {
                
                ps.setString(1, shopName);
                ps.executeUpdate();

                messageLabel.setForeground(Color.GREEN);
                messageLabel.setText("Shop deleted successfully!");
                detailsArea.setText("");
                loadShops();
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

        confirmDialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                confirmDialog.dispose();
            }
        });

        confirmDialog.setLocationRelativeTo(this);
        confirmDialog.setVisible(true);
    }

    private void showMallReports() {
        new MallPerformanceReport(this).setVisible(true);
    }

    private Button createStyledButton(String label) {
        Button btn = new Button(label);
        btn.setBackground(UIConstants.PRIMARY_DARK);
        btn.setForeground(UIConstants.TEXT_LIGHT);
        btn.setFont(UIConstants.NORMAL_FONT);
        btn.setPreferredSize(new Dimension(260, 45));
        
        // Add hover effect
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
}