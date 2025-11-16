import java.awt.*;
import java.awt.event.*;

public class ShopDetailReport extends Frame {
    private static final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private static final Color HEADER_COLOR = new Color(25, 118, 210);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    private static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font SECTION_FONT = new Font("Arial", Font.BOLD, 18);
    private static final Font REGULAR_FONT = new Font("Arial", Font.PLAIN, 14);

    public ShopDetailReport(Frame parent, String shopName, String owner, String email, 
                          String phone, String description, int totalProducts, 
                          double inventoryValue, int totalBills, double totalRevenue) {
        setTitle("Shop Details - " + shopName);
        setSize(800, 600);
        setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout(20, 20));

        // Main scroll pane
        Panel mainContainer = new Panel(new GridBagLayout());
        mainContainer.setBackground(BACKGROUND_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Header card with shop info
        Panel headerCard = createCard("Shop Information");
        Panel infoGrid = new Panel(new GridLayout(5, 1, 10, 10));
        infoGrid.setBackground(CARD_COLOR);
        
        addInfoRow(infoGrid, "Shop Name", shopName);
        addInfoRow(infoGrid, "Owner", owner);
        addInfoRow(infoGrid, "Email", email);
        addInfoRow(infoGrid, "Phone", phone);
        addInfoRow(infoGrid, "Description", description);
        
        headerCard.add(infoGrid);
        gbc.gridy = 0;
        mainContainer.add(headerCard, gbc);

        // Inventory summary card
        Panel inventoryCard = createCard("Inventory Summary");
        Panel inventoryStats = new Panel(new GridLayout(1, 2, 20, 0));
        inventoryStats.setBackground(CARD_COLOR);
        
        inventoryStats.add(createStatPanel("Total Products", 
            String.valueOf(totalProducts), "package"));
        inventoryStats.add(createStatPanel("Inventory Value", 
            String.format("₹%,.2f", inventoryValue), "currency"));
        
        inventoryCard.add(inventoryStats);
        gbc.gridy = 1;
        mainContainer.add(inventoryCard, gbc);

        // Sales summary card
        Panel salesCard = createCard("Sales Summary");
        Panel salesStats = new Panel(new GridLayout(1, 2, 20, 0));
        salesStats.setBackground(CARD_COLOR);
        
        salesStats.add(createStatPanel("Total Bills", 
            String.valueOf(totalBills), "receipt"));
        salesStats.add(createStatPanel("Total Revenue", 
            String.format("₹%,.2f", totalRevenue), "chart"));
        
        salesCard.add(salesStats);
        gbc.gridy = 2;
        mainContainer.add(salesCard, gbc);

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

    private void addInfoRow(Panel container, String label, String value) {
        Panel row = new Panel(new BorderLayout(10, 0));
        row.setBackground(CARD_COLOR);
        
        Label labelComponent = new Label(label + ":", Label.LEFT);
        labelComponent.setFont(REGULAR_FONT);
        labelComponent.setForeground(TEXT_SECONDARY);
        row.add(labelComponent, BorderLayout.WEST);
        
        Label valueComponent = new Label(value, Label.LEFT);
        valueComponent.setFont(REGULAR_FONT);
        valueComponent.setForeground(TEXT_PRIMARY);
        row.add(valueComponent, BorderLayout.CENTER);
        
        container.add(row);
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
}