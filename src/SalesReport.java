import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.DecimalFormat;
import java.util.*;

public class SalesReport extends Frame {
    private static final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font HEADER_FONT = new Font("Arial", Font.BOLD, 18);
    private static final DecimalFormat PRICE_FORMAT = new DecimalFormat("#,##0.00");
    
    private final int shopId;
    private Choice periodChoice;
    private Panel mainContent;
    private Panel chartPanel;

    public SalesReport(Frame parent, int shopId) {
        this.shopId = shopId;
        
        setTitle("Sales Report");
        setSize(900, 700);
        setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout(20, 20));

        // Header with title and period selector
        Panel header = UIConstants.createCard(new BorderLayout(15, 0));
        
        Label title = new Label("Sales Report", Label.LEFT);
        title.setFont(TITLE_FONT);
        title.setForeground(UIConstants.PRIMARY_DARK);
        header.add(title, BorderLayout.WEST);

        Panel periodPanel = new Panel(new FlowLayout(FlowLayout.RIGHT));
        periodPanel.setBackground(Color.WHITE);
        periodPanel.add(new Label("Period:"));
        
        periodChoice = new Choice();
        periodChoice.add("Today");
        periodChoice.add("This Week");
        periodChoice.add("This Month");
        periodChoice.add("All Time");
        periodChoice.addItemListener(e -> refreshReport());
        periodPanel.add(periodChoice);
        
        header.add(periodPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Main scrollable content
        mainContent = new Panel(new GridBagLayout());
        mainContent.setBackground(BACKGROUND_COLOR);
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.add(mainContent);
        add(scrollPane, BorderLayout.CENTER);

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
        refreshReport();
    }

    private void refreshReport() {
        mainContent.removeAll();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        try (Connection conn = DBConnect.getConnection()) {
            // Summary Card
            Panel summaryCard = createSummaryCard(conn);
            gbc.gridy = 0;
            mainContent.add(summaryCard, gbc);

            // Daily Breakdown Card
            Panel breakdownCard = createBreakdownCard(conn);
            gbc.gridy = 1;
            mainContent.add(breakdownCard, gbc);

            // Top Products Card
            Panel topProductsCard = createTopProductsCard(conn);
            gbc.gridy = 2;
            mainContent.add(topProductsCard, gbc);

            // Chart Panel
            chartPanel = createChartPanel(conn);
            gbc.gridy = 3;
            mainContent.add(chartPanel, gbc);

        } catch (SQLException e) {
            showError("Error generating report: " + e.getMessage());
        }

        mainContent.revalidate();
        mainContent.repaint();
    }

    private Panel createSummaryCard(Connection conn) throws SQLException {
        Panel card = UIConstants.createCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Card Title
        Label titleLabel = new Label("Sales Summary");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(UIConstants.PRIMARY_DARK);
        card.add(titleLabel, gbc);

        // Stats Grid
        Panel statsGrid = new Panel(new GridLayout(1, 3, 20, 0));
        statsGrid.setBackground(Color.WHITE);

        // Get summary data
        String dateCondition = getDateCondition();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(DISTINCT b.bill_id) as total_bills, " +
                "COUNT(bi.item_id) as total_items, " +
                "SUM(b.total_amount) as total_revenue " +
                "FROM bills b " +
                "LEFT JOIN bill_items bi ON b.bill_id = bi.bill_id " +
                "WHERE b.shop_id = ? AND " + dateCondition)) {
            
            ps.setInt(1, shopId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                statsGrid.add(createStatPanel("Total Bills", 
                    String.valueOf(rs.getInt("total_bills")), "📋"));
                statsGrid.add(createStatPanel("Items Sold", 
                    String.valueOf(rs.getInt("total_items")), "📦"));
                statsGrid.add(createStatPanel("Total Revenue", 
                    "₹" + PRICE_FORMAT.format(rs.getDouble("total_revenue")), "💰"));
            }
        }

        gbc.insets.top = 20;
        card.add(statsGrid, gbc);
        return card;
    }

    private Panel createBreakdownCard(Connection conn) throws SQLException {
        Panel card = UIConstants.createCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Card Title
        Label titleLabel = new Label("Daily Sales Breakdown");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(UIConstants.PRIMARY_DARK);
        card.add(titleLabel, gbc);

        // Table Header
        Panel headerRow = new Panel(new GridLayout(1, 3));
        headerRow.setBackground(new Color(245, 247, 250));
        addTableHeader(headerRow, new String[]{"Date", "Bills", "Revenue"});
        gbc.insets.top = 20;
        card.add(headerRow, gbc);

        // Table Content
        String dateCondition = getDateCondition();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT DATE(bill_date) as sale_date, " +
                "COUNT(DISTINCT bill_id) as daily_bills, " +
                "SUM(total_amount) as daily_revenue " +
                "FROM bills WHERE shop_id = ? AND " + dateCondition +
                " GROUP BY DATE(bill_date) ORDER BY sale_date DESC")) {
            
            ps.setInt(1, shopId);
            ResultSet rs = ps.executeQuery();
            
            Panel contentPanel = new Panel(new GridLayout(0, 1, 0, 1));
            contentPanel.setBackground(new Color(224, 224, 224));
            
            while (rs.next()) {
                addTableRow(contentPanel, new String[]{
                    rs.getDate("sale_date").toString(),
                    String.valueOf(rs.getInt("daily_bills")),
                    "₹" + PRICE_FORMAT.format(rs.getDouble("daily_revenue"))
                });
            }
            
            gbc.insets.top = 0;
            card.add(contentPanel, gbc);
        }

        return card;
    }

    private Panel createTopProductsCard(Connection conn) throws SQLException {
        Panel card = UIConstants.createCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Card Title
        Label titleLabel = new Label("Top Selling Products");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(UIConstants.PRIMARY_DARK);
        card.add(titleLabel, gbc);

        // Table Header
        Panel headerRow = new Panel(new GridLayout(1, 4));
        headerRow.setBackground(new Color(245, 247, 250));
        addTableHeader(headerRow, new String[]{"Product", "Quantity", "Revenue", "% of Total"});
        gbc.insets.top = 20;
        card.add(headerRow, gbc);

        // Table Content
        String dateCondition = getDateCondition();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT p.product_name, SUM(bi.quantity) as total_quantity, " +
                "SUM(bi.total_price) as product_revenue, " +
                "(SUM(bi.total_price) / (SELECT SUM(total_amount) FROM bills " +
                "WHERE shop_id = ? AND " + dateCondition + ")) * 100 as revenue_percent " +
                "FROM products p " +
                "JOIN bill_items bi ON p.product_id = bi.product_id " +
                "JOIN bills b ON bi.bill_id = b.bill_id " +
                "WHERE b.shop_id = ? AND " + dateCondition +
                " GROUP BY p.product_id " +
                "ORDER BY product_revenue DESC LIMIT 5")) {
            
            ps.setInt(1, shopId);
            ps.setInt(2, shopId);
            ResultSet rs = ps.executeQuery();
            
            Panel contentPanel = new Panel(new GridLayout(0, 1, 0, 1));
            contentPanel.setBackground(new Color(224, 224, 224));
            
            while (rs.next()) {
                addTableRow(contentPanel, new String[]{
                    rs.getString("product_name"),
                    String.valueOf(rs.getInt("total_quantity")),
                    "₹" + PRICE_FORMAT.format(rs.getDouble("product_revenue")),
                    String.format("%.1f%%", rs.getDouble("revenue_percent"))
                });
            }
            
            gbc.insets.top = 0;
            card.add(contentPanel, gbc);
        }

        return card;
    }

    private Panel createChartPanel(Connection conn) throws SQLException {
        // Placeholder for future chart implementation
        Panel panel = new Panel(new BorderLayout());
        panel.setPreferredSize(new Dimension(0, 200));
        panel.setBackground(Color.WHITE);
        return panel;
    }

    private Panel createStatPanel(String label, String value, String icon) {
        Panel panel = new Panel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        Label iconLabel = new Label(icon, Label.CENTER);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 24));
        panel.add(iconLabel, gbc);

        Label valueLabel = new Label(value, Label.CENTER);
        valueLabel.setFont(HEADER_FONT);
        valueLabel.setForeground(UIConstants.PRIMARY_DARK);
        panel.add(valueLabel, gbc);

        Label titleLabel = new Label(label, Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(117, 117, 117));
        panel.add(titleLabel, gbc);

        return panel;
    }

    private void addTableHeader(Panel container, String[] headers) {
        for (String header : headers) {
            Label label = new Label(header, Label.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 14));
            label.setForeground(new Color(117, 117, 117));
            container.add(label);
        }
    }

    private void addTableRow(Panel container, String[] data) {
        Panel row = new Panel(new GridLayout(1, data.length));
        row.setBackground(Color.WHITE);
        
        for (String item : data) {
            Label label = new Label(item, Label.CENTER);
            label.setFont(new Font("Arial", Font.PLAIN, 14));
            label.setForeground(new Color(33, 33, 33));
            row.add(label);
        }
        
        container.add(row);
    }

    private String getDateCondition() {
        return switch (periodChoice.getSelectedItem()) {
            case "Today" -> "DATE(bill_date) = CURDATE()";
            case "This Week" -> "YEARWEEK(bill_date) = YEARWEEK(CURDATE())";
            case "This Month" -> "YEAR(bill_date) = YEAR(CURDATE()) AND MONTH(bill_date) = MONTH(CURDATE())";
            default -> "1=1"; // All Time
        };
    }

    private void showError(String message) {
        Label errorLabel = new Label(message, Label.CENTER);
        errorLabel.setForeground(Color.RED);
        mainContent.removeAll();
        mainContent.add(errorLabel);
        mainContent.revalidate();
        mainContent.repaint();
    }
}