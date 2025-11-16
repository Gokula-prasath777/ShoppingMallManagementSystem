import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import static java.lang.String.format;

public class MallPerformanceReport extends Frame {
    private static final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private static final Color HEADER_COLOR = new Color(25, 118, 210);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    private static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    private static final int CARD_PADDING = 20;
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font HEADER_FONT = new Font("Arial", Font.BOLD, 18);
    private static final Font REGULAR_FONT = new Font("Arial", Font.PLAIN, 14);
    public MallPerformanceReport(Frame parent) {
        setTitle("Mall Performance Report");
        setSize(900, 700);
        setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout(20, 20));

        // Main container with padding
        Panel mainContainer = new Panel(new GridBagLayout());
        mainContainer.setBackground(BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        // Mall Overview Section
        gbc.gridy = 0;
        mainContainer.add(createOverviewPanel(), gbc);

        // Shop Performance Section
        gbc.gridy = 1;
        mainContainer.add(createShopPerformancePanel(), gbc);

        // Top Products Section
        gbc.gridy = 2;
        mainContainer.add(createTopProductsPanel(), gbc);

        add(mainContainer, BorderLayout.CENTER);

        // Close button at bottom
        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        Button closeButton = UIConstants.createStyledButton("Close Report");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Window closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        setLocationRelativeTo(parent);
    }

    private Panel createOverviewPanel() {
        Panel card = createCard("Mall Overview");
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = 1;
        gbc.weightx = 1;

        // Stats in a grid
        Panel statsGrid = new Panel(new GridLayout(1, 3, 20, 0));
        statsGrid.setBackground(CARD_COLOR);

        try (Connection conn = DBConnect.getConnection()) {
            // Get overview statistics
            String query = "SELECT " +
                         "(SELECT COUNT(*) FROM shops) as total_shops, " +
                         "(SELECT COUNT(*) FROM bills) as total_bills, " +
                         "(SELECT COALESCE(SUM(total_amount), 0) FROM bills) as total_revenue";
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                if (rs.next()) {
                    int totalShops = rs.getInt("total_shops");
                    int totalBills = rs.getInt("total_bills");
                    double totalRevenue = rs.getDouble("total_revenue");
                    
                    statsGrid.add(createStatPanel("Total Shops", String.valueOf(totalShops), "store"));
                    statsGrid.add(createStatPanel("Total Bills", String.valueOf(totalBills), "receipt"));
                    statsGrid.add(createStatPanel("Total Revenue", String.format("₹%,.2f", totalRevenue), "currency"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Add default panels in case of error
            statsGrid.add(createStatPanel("Total Shops", "0", "store"));
            statsGrid.add(createStatPanel("Total Bills", "0", "receipt"));
            statsGrid.add(createStatPanel("Total Revenue", "₹0.00", "currency"));
        }

        card.add(statsGrid);
        return card;
    }

    private Panel createShopPerformancePanel() {
        Panel card = createCard("Shop-wise Performance");
        card.setLayout(new BorderLayout(0, 15));

        // Table Header
        Panel header = new Panel(new GridLayout(1, 4));
        header.setBackground(CARD_COLOR);
        addTableHeader(header, new String[]{"Shop", "Products", "Bills", "Revenue"});
        card.add(header, BorderLayout.NORTH);

        // Table Content
        Panel content = new Panel(new GridLayout(0, 1, 0, 5));
        content.setBackground(CARD_COLOR);

        try (Connection conn = DBConnect.getConnection()) {
            String query = "SELECT s.shop_name, " +
                         "(SELECT COUNT(*) FROM products p WHERE p.shop_id = s.shop_id) as product_count, " +
                         "(SELECT COUNT(*) FROM bills b WHERE b.shop_id = s.shop_id) as bill_count, " +
                         "(SELECT COALESCE(SUM(total_amount), 0) FROM bills b WHERE b.shop_id = s.shop_id) as total_revenue " +
                         "FROM shops s " +
                         "ORDER BY total_revenue DESC";

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                
                boolean hasData = false;
                while (rs.next()) {
                    hasData = true;
                    String shopName = rs.getString("shop_name");
                    int productCount = rs.getInt("product_count");
                    int billCount = rs.getInt("bill_count");
                    double revenue = rs.getDouble("total_revenue");
                    
                    addTableRow(content, new String[]{
                        shopName,
                        String.valueOf(productCount),
                        String.valueOf(billCount),
                        String.format("₹%,.2f", revenue)
                    });
                }

                if (!hasData) {
                    addTableRow(content, new String[]{"No shops found", "-", "-", "-"});
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            addTableRow(content, new String[]{"Error loading data", "-", "-", "-"});
        }

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private Panel createTopProductsPanel() {
        Panel card = createCard("Top 10 Selling Products");
        card.setLayout(new BorderLayout(0, 15));

        // Table Header
        Panel header = new Panel(new GridLayout(1, 4));
        header.setBackground(CARD_COLOR);
        addTableHeader(header, new String[]{"Product", "Shop", "Quantity", "Revenue"});
        card.add(header, BorderLayout.NORTH);

        // Table Content
        Panel content = new Panel(new GridLayout(0, 1, 0, 5));
        content.setBackground(CARD_COLOR);

        try (Connection conn = DBConnect.getConnection()) {
            String query = "SELECT p.product_name, s.shop_name, " +
                         "SUM(bi.quantity) as total_quantity, " +
                         "SUM(bi.total_price) as total_revenue " +
                         "FROM products p " +
                         "JOIN bill_items bi ON p.product_id = bi.product_id " +
                         "JOIN bills b ON bi.bill_id = b.bill_id " +
                         "JOIN shops s ON b.shop_id = s.shop_id " +
                         "GROUP BY p.product_id, p.product_name, s.shop_name " +
                         "ORDER BY total_revenue DESC " +
                         "LIMIT 10";

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                
                boolean hasData = false;
                while (rs.next()) {
                    hasData = true;
                    String productName = rs.getString("product_name");
                    String shopName = rs.getString("shop_name");
                    int quantity = rs.getInt("total_quantity");
                    double revenue = rs.getDouble("total_revenue");
                    
                    addTableRow(content, new String[]{
                        productName,
                        shopName,
                        String.valueOf(quantity),
                        String.format("₹%,.2f", revenue)
                    });
                }

                if (!hasData) {
                    addTableRow(content, new String[]{"No sales data", "-", "-", "-"});
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            addTableRow(content, new String[]{"Error loading data", "-", "-", "-"});
        }

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private Panel createCard(String title) {
        Panel card = UIConstants.createCard(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Title
        Label titleLabel = new Label(title);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(HEADER_COLOR);
        gbc.gridy = 0;
        card.add(titleLabel, gbc);

        return card;
    }

    private Panel createStatPanel(String label, String value, String icon) {
        Panel panel = new Panel(new GridBagLayout());
        panel.setBackground(CARD_COLOR);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        Label valueLabel = new Label(value, Label.CENTER);
        valueLabel.setFont(TITLE_FONT);
        valueLabel.setForeground(HEADER_COLOR);
        panel.add(valueLabel, gbc);

        Label titleLabel = new Label(label, Label.CENTER);
        titleLabel.setFont(REGULAR_FONT);
        titleLabel.setForeground(TEXT_SECONDARY);
        panel.add(titleLabel, gbc);

        return panel;
    }

    private void addTableHeader(Panel container, String[] headers) {
        for (String header : headers) {
            Label label = new Label(header, Label.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 14));
            label.setForeground(TEXT_SECONDARY);
            container.add(label);
        }
    }

    private void addTableRow(Panel container, String[] data) {
        Panel row = new Panel(new GridLayout(1, data.length));
        row.setBackground(new Color(252, 252, 252));
        
        for (String item : data) {
            Label label = new Label(item, Label.CENTER);
            label.setFont(REGULAR_FONT);
            label.setForeground(TEXT_PRIMARY);
            row.add(label);
        }
        
        container.add(row);
    }
}