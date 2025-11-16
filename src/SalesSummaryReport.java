import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Map;

public class SalesSummaryReport extends Frame {
    private static final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private static final Color HEADER_COLOR = new Color(25, 118, 210);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    private static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    private static final Color TABLE_HEADER = new Color(243, 246, 249);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font SECTION_FONT = new Font("Arial", Font.BOLD, 18);
    private static final Font REGULAR_FONT = new Font("Arial", Font.PLAIN, 14);

    public SalesSummaryReport(Frame parent, int totalBills, int totalItems, 
                            double totalRevenue, Map<String, DailySales> dailySales) {
        setTitle("Sales Summary Report");
        setSize(800, 600);
        setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout(20, 20));

        // Main container
        Panel mainContainer = new Panel(new GridBagLayout());
        mainContainer.setBackground(BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Summary Stats Card
        Panel summaryCard = createCard("Overview");
        Panel statsGrid = new Panel(new GridLayout(1, 3, 20, 0));
        statsGrid.setBackground(CARD_COLOR);
        
        statsGrid.add(createStatPanel("Total Bills", 
            String.valueOf(totalBills), "receipt"));
        statsGrid.add(createStatPanel("Items Sold", 
            String.valueOf(totalItems), "package"));
        statsGrid.add(createStatPanel("Total Revenue", 
            String.format("₹%,.2f", totalRevenue), "chart"));
        
        summaryCard.add(statsGrid);
        gbc.gridy = 0;
        mainContainer.add(summaryCard, gbc);

        // Daily Breakdown Card
        Panel breakdownCard = createCard("Daily Sales Breakdown");
        Panel tablePanel = new Panel(new BorderLayout(0, 10));
        tablePanel.setBackground(CARD_COLOR);

        // Table Header
        Panel headerRow = new Panel(new GridLayout(1, 3));
        headerRow.setBackground(TABLE_HEADER);
        addTableHeader(headerRow, new String[]{"Date", "Bills", "Revenue"});
        tablePanel.add(headerRow, BorderLayout.NORTH);

        // Table Content
        Panel contentPanel = new Panel(new GridLayout(0, 1, 0, 1));
        contentPanel.setBackground(TEXT_SECONDARY);
        
        for (Map.Entry<String, DailySales> entry : dailySales.entrySet()) {
            DailySales sales = entry.getValue();
            addTableRow(contentPanel, new String[]{
                entry.getKey(),
                String.valueOf(sales.getBills()),
                String.format("₹%,.2f", sales.getRevenue())
            });
        }
        
        tablePanel.add(contentPanel, BorderLayout.CENTER);
        breakdownCard.add(tablePanel);
        
        gbc.gridy = 1;
        mainContainer.add(breakdownCard, gbc);

        // Add scrolling
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.add(mainContainer);
        add(scrollPane, BorderLayout.CENTER);

        // Close button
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

    private Panel createCard(String title) {
        Panel card = UIConstants.createCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        Label titleLabel = new Label(title);
        titleLabel.setFont(SECTION_FONT);
        titleLabel.setForeground(HEADER_COLOR);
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
        row.setBackground(CARD_COLOR);
        
        for (String item : data) {
            Label label = new Label(item, Label.CENTER);
            label.setFont(REGULAR_FONT);
            label.setForeground(TEXT_PRIMARY);
            row.add(label);
        }
        
        container.add(row);
    }

    // Helper class for daily sales data
    public static class DailySales {
        private int bills;
        private double revenue;

        public DailySales(int bills, double revenue) {
            this.bills = bills;
            this.revenue = revenue;
        }

        public int getBills() { return bills; }
        public double getRevenue() { return revenue; }
    }
}