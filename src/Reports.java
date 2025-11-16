import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Reports extends Frame {
    private Choice reportType;
    private TextArea reportArea;
    private Label titleLabel;
    private static final Color THEME_BACKGROUND = new Color(235, 242, 250);
    private static final Color THEME_DARK = new Color(25, 118, 210);
    private static final Color THEME_MEDIUM = new Color(100, 181, 246);
    private static final Color THEME_LIGHT = new Color(187, 222, 251);

    public Reports() {
        setTitle("Reports");
        setSize(800, 600);
        setLayout(new BorderLayout(10, 10));
        setBackground(THEME_BACKGROUND);

        // North panel for controls
        Panel northPanel = new Panel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        northPanel.add(new Label("Select Report:"));
        
        reportType = new Choice();
        reportType.add("Daily Sales");
        reportType.add("Low Stock Products");
        reportType.add("Shop Revenue");
        reportType.add("Top Selling Products");
        northPanel.add(reportType);

        Button generateBtn = new Button("Generate Report");
        generateBtn.addActionListener(e -> generateReport());
        northPanel.add(generateBtn);

        add(northPanel, BorderLayout.NORTH);

        // Center panel for report display
        Panel centerPanel = new Panel(new BorderLayout(5, 5));
        
        titleLabel = new Label("", Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        centerPanel.add(titleLabel, BorderLayout.NORTH);

        reportArea = new TextArea();
        reportArea.setEditable(false);
        centerPanel.add(reportArea, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // South panel for close button
        Panel southPanel = new Panel(new FlowLayout(FlowLayout.RIGHT));
        Button closeBtn = new Button("Close");
        closeBtn.addActionListener(e -> dispose());
        southPanel.add(closeBtn);
        add(southPanel, BorderLayout.SOUTH);

        // Window closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void generateReport() {
        String type = reportType.getSelectedItem();
        titleLabel.setText(type);
        reportArea.setText("Generating " + type + " report...\n\n");

        switch (type) {
            case "Daily Sales":
                generateDailySalesReport();
                break;
            case "Low Stock Products":
                generateLowStockReport();
                break;
            case "Shop Revenue":
                generateShopRevenueReport();
                break;
            case "Top Selling Products":
                generateTopSellingReport();
                break;
        }
    }

    private void generateDailySalesReport() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String today = sdf.format(new Date());
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT DATE(bill_date) as date, COUNT(*) as bill_count, " +
                     "SUM(total_amount) as total_sales " +
                     "FROM bills " +
                     "WHERE DATE(bill_date) = ? " +
                     "GROUP BY DATE(bill_date)")) {
            
            ps.setString(1, today);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    reportArea.setText(String.format(
                        "DAILY SALES REPORT FOR %s\n\n" +
                        "Total Number of Bills: %d\n" +
                        "Total Sales Amount: $%.2f\n",
                        today,
                        rs.getInt("bill_count"),
                        rs.getDouble("total_sales")
                    ));
                } else {
                    reportArea.setText("No sales recorded for today (" + today + ")");
                }
            }
        } catch (SQLException e) {
            reportArea.setText("Error generating daily sales report: " + e.getMessage());
        }
    }

    private void generateLowStockReport() {
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT p.*, s.shop_name " +
                     "FROM products p " +
                     "JOIN shops s ON p.shop_id = s.shop_id " +
                     "WHERE p.quantity <= 5 " +
                     "ORDER BY p.quantity")) {
            
            try (ResultSet rs = ps.executeQuery()) {
                StringBuilder report = new StringBuilder("LOW STOCK PRODUCTS REPORT\n\n");
                report.append(String.format("%-30s %-20s %-10s %-15s\n",
                    "Product Name", "Shop", "Price", "Quantity"));
                report.append("=".repeat(75)).append("\n");

                boolean hasData = false;
                while (rs.next()) {
                    hasData = true;
                    report.append(String.format("%-30s %-20s $%-9.2f %d\n",
                        rs.getString("product_name"),
                        rs.getString("shop_name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")));
                }

                if (!hasData) {
                    report.append("No low stock products found.");
                }

                reportArea.setText(report.toString());
            }
        } catch (SQLException e) {
            reportArea.setText("Error generating low stock report: " + e.getMessage());
        }
    }

    private void generateShopRevenueReport() {
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT s.shop_name, COUNT(p.product_id) as product_count, " +
                     "SUM(p.price * p.quantity) as inventory_value " +
                     "FROM shops s " +
                     "LEFT JOIN products p ON s.shop_id = p.shop_id " +
                     "GROUP BY s.shop_id, s.shop_name " +
                     "ORDER BY inventory_value DESC")) {
            
            try (ResultSet rs = ps.executeQuery()) {
                StringBuilder report = new StringBuilder("SHOP REVENUE REPORT\n\n");
                report.append(String.format("%-30s %-15s %-20s\n",
                    "Shop Name", "Products", "Inventory Value"));
                report.append("=".repeat(65)).append("\n");

                boolean hasData = false;
                while (rs.next()) {
                    hasData = true;
                    report.append(String.format("%-30s %-15d $%-19.2f\n",
                        rs.getString("shop_name"),
                        rs.getInt("product_count"),
                        rs.getDouble("inventory_value")));
                }

                if (!hasData) {
                    report.append("No shops found in the system.");
                }

                reportArea.setText(report.toString());
            }
        } catch (SQLException e) {
            reportArea.setText("Error generating shop revenue report: " + e.getMessage());
        }
    }

    private void generateTopSellingReport() {
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT p.product_name, s.shop_name, " +
                     "SUM(bi.quantity) as total_quantity, " +
                     "SUM(bi.total_price) as total_revenue " +
                     "FROM bill_items bi " +
                     "JOIN products p ON bi.product_id = p.product_id " +
                     "LEFT JOIN shops s ON p.shop_id = s.shop_id " +
                     "GROUP BY p.product_id, p.product_name, s.shop_name " +
                     "ORDER BY total_quantity DESC " +
                     "LIMIT 10")) {
            
            try (ResultSet rs = ps.executeQuery()) {
                StringBuilder report = new StringBuilder("TOP SELLING PRODUCTS REPORT\n\n");
                report.append(String.format("%-30s %-20s %-15s %-15s\n",
                    "Product Name", "Shop", "Units Sold", "Revenue"));
                report.append("=".repeat(80)).append("\n");

                boolean hasData = false;
                while (rs.next()) {
                    hasData = true;
                    report.append(String.format("%-30s %-20s %-15d $%-14.2f\n",
                        rs.getString("product_name"),
                        rs.getString("shop_name") != null ? rs.getString("shop_name") : "N/A",
                        rs.getInt("total_quantity"),
                        rs.getDouble("total_revenue")));
                }

                if (!hasData) {
                    report.append("\nNo sales data available yet.\n");
                    report.append("Start adding items to bills to see them appear here.\n");
                } else {
                    report.append("\nNote: This report shows the top 10 products by quantity sold.\n");
                }

                reportArea.setForeground(THEME_DARK);
                reportArea.setText(report.toString());
            }
        } catch (SQLException e) {
            reportArea.setForeground(Color.RED);
            reportArea.setText("Error generating top selling products report: " + e.getMessage());
        }
    }
}