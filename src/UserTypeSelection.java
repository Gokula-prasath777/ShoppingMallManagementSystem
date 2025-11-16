import java.awt.*;
import java.awt.event.*;

public class UserTypeSelection extends Frame {
    private static final int CARD_WIDTH = 300;
    private static final int CARD_HEIGHT = 200;
    
    public UserTypeSelection() {
        setTitle("Shopping Mall Management System");
        setSize(1000, 600);
        setLayout(new BorderLayout());
        setBackground(UIConstants.PRIMARY_DARK);

        // Create main panel with gradient background
        Panel mainPanel = UIConstants.createStyledPanel(new BorderLayout(0, 30));

        // Header panel
        Panel headerPanel = new Panel(new GridLayout(2, 1, 0, 10));
        headerPanel.setBackground(new Color(0, 0, 0, 0));
        
        Label titleLabel = new Label("Shopping Mall Management System", Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        
        Label subtitleLabel = new Label("Select your role to continue", Label.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));
        
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Cards Panel
        Panel cardsPanel = new Panel(new GridLayout(1, 2, 40, 0));
        cardsPanel.setBackground(new Color(0, 0, 0, 0));

        // Admin Card
        Panel adminCard = createRoleCard(
            "👑 Mall Admin",
            "Manage shops and oversee\nmall operations",
            e -> openAdminLogin()
        );
        
        // Shop Owner Card
        Panel ownerCard = createRoleCard(
            "🏪 Shop Owner",
            "Manage your shop, products,\nand transactions",
            e -> openShopOwnerLogin()
        );

        // Add cards with center alignment
        Panel adminWrapper = new Panel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        adminWrapper.setBackground(new Color(0, 0, 0, 0));
        adminWrapper.add(adminCard);
        
        Panel ownerWrapper = new Panel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        ownerWrapper.setBackground(new Color(0, 0, 0, 0));
        ownerWrapper.add(ownerCard);
        
        cardsPanel.add(adminWrapper);
        cardsPanel.add(ownerWrapper);

        // Center the cards panel
        Panel centerWrapper = new Panel(new FlowLayout(FlowLayout.CENTER, 0, 50));
        centerWrapper.setBackground(new Color(0, 0, 0, 0));
        centerWrapper.add(cardsPanel);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);

        add(mainPanel);

        // Window closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                System.exit(0);
            }
        });

        setLocationRelativeTo(null);
    }

    private Panel createRoleCard(String title, String description, ActionListener action) {
        Panel card = UIConstants.createCard(new GridBagLayout());
        card.setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Title
        Label titleLabel = new Label(title, Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(UIConstants.PRIMARY_DARK);
        gbc.gridy = 0;
        card.add(titleLabel, gbc);

        // Description
        String[] lines = description.split("\\n");
        Panel descPanel = new Panel(new GridLayout(lines.length, 1, 0, 2));
        for (String line : lines) {
            Label descLabel = new Label(line, Label.CENTER);
            descLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            descLabel.setForeground(UIConstants.TEXT_MEDIUM);
            descPanel.add(descLabel);
        }
        gbc.gridy = 1;
        gbc.insets.top = 5;
        card.add(descPanel, gbc);

        // Button
        Button btn = UIConstants.createStyledButton("Continue →");
        btn.addActionListener(action);
        gbc.gridy = 2;
        gbc.insets.top = 20;
        card.add(btn, gbc);

        // Add hover effect to the whole card
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBackground(UIConstants.PRIMARY_LIGHT);
                card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
            public void mouseClicked(MouseEvent e) {
                action.actionPerformed(new ActionEvent(card, ActionEvent.ACTION_PERFORMED, "clicked"));
            }
        });

        return card;
    }

    private void openShopOwnerLogin() {
        new ShopOwnerLogin(this);
        dispose();
    }

    private void openAdminLogin() {
        new AdminLogin(this);
        dispose();
    }
}