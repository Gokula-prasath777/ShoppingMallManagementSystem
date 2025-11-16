import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AdminLogin extends Frame {
    private TextField usernameField, passwordField;
    private Button loginBtn;
    private Label messageLabel;
    private static final Color THEME_BACKGROUND = new Color(235, 242, 250);

    public AdminLogin(Frame parent) {
        setTitle("Mall Admin Login");
        setSize(900, 600);
        setLayout(new BorderLayout(0, 0));
        setBackground(UIConstants.BACKGROUND_LIGHT);

        // Top Panel with Title
        Panel topPanel = UIConstants.createStyledPanel(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(900, 80));
        Label heading = new Label("Shopping Mall Management System", Label.CENTER);
        heading.setFont(UIConstants.TITLE_FONT);
        heading.setForeground(UIConstants.PRIMARY_DARK);
        topPanel.add(heading, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Main content with left and right panels
        Panel mainContent = new Panel(new GridLayout(1, 2, 0, 0));

        // Left panel with decorative image/pattern
        Panel leftImagePanel = new Panel() {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0, UIConstants.PRIMARY_DARK,
                    getWidth(), getHeight(), UIConstants.PRIMARY_MEDIUM
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillOval(-50, -50, 200, 200);
                g2.fillOval(getWidth()-100, getHeight()-100, 200, 200);
                g2.setColor(Color.WHITE);
                g2.setFont(UIConstants.TITLE_FONT);
                String welcomeText = "Mall Admin";
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(welcomeText);
                g2.drawString(welcomeText, (getWidth()-textWidth)/2, getHeight()/2);
                String loginText = "Login Portal";
                textWidth = fm.stringWidth(loginText);
                g2.setFont(UIConstants.HEADING_FONT);
                g2.drawString(loginText, (getWidth()-textWidth)/2, getHeight()/2 + 40);
            }
        };
        leftImagePanel.setBackground(UIConstants.PRIMARY_DARK);
        mainContent.add(leftImagePanel);

        // Right panel with login form
        Panel rightPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 0, 50));
        rightPanel.setBackground(UIConstants.BACKGROUND_LIGHT);

        // Login card panel
        Panel loginCard = UIConstants.createCard(null);
        loginCard.setLayout(null);
        loginCard.setBackground(Color.WHITE);
        loginCard.setPreferredSize(new Dimension(400, 400));

        // Icon and title
        Label iconLabel = new Label("👑", Label.CENTER);
        iconLabel.setFont(new Font("Dialog", Font.PLAIN, 48));
        iconLabel.setBounds(0, 30, 400, 50);
        loginCard.add(iconLabel);
        Label welcomeLabel = new Label("Mall Admin Login", Label.CENTER);
        welcomeLabel.setFont(UIConstants.HEADING_FONT);
        welcomeLabel.setForeground(UIConstants.PRIMARY_DARK);
        welcomeLabel.setBounds(0, 90, 400, 30);
        loginCard.add(welcomeLabel);

        // Username field
        Panel usernamePanel = new Panel(null);
        usernamePanel.setBounds(50, 140, 300, 60);
        usernamePanel.setBackground(Color.WHITE);
        Label lblUsername = new Label("👤 Username");
        lblUsername.setFont(UIConstants.NORMAL_FONT);
        lblUsername.setForeground(UIConstants.TEXT_MEDIUM);
        lblUsername.setBounds(0, 0, 300, 25);
        usernamePanel.add(lblUsername);
        usernameField = new TextField();
        UIConstants.styleTextField(usernameField);
        usernameField.setBounds(0, 25, 300, UIConstants.FIELD_HEIGHT);
        usernamePanel.add(usernameField);
        loginCard.add(usernamePanel);

        // Password field
        Panel passwordPanel = new Panel(null);
        passwordPanel.setBounds(50, 210, 300, 60);
        passwordPanel.setBackground(Color.WHITE);
        Label lblPassword = new Label("🔒 Password");
        lblPassword.setFont(UIConstants.NORMAL_FONT);
        lblPassword.setForeground(UIConstants.TEXT_MEDIUM);
        lblPassword.setBounds(0, 0, 300, 25);
        passwordPanel.add(lblPassword);
        passwordField = new TextField();
        passwordField.setEchoChar('●');
        UIConstants.styleTextField(passwordField);
        passwordField.setBounds(0, 25, 300, UIConstants.FIELD_HEIGHT);
        passwordPanel.add(passwordField);
        loginCard.add(passwordPanel);

        // Message label
        messageLabel = new Label("", Label.CENTER);
        messageLabel.setForeground(UIConstants.ERROR);
        messageLabel.setFont(UIConstants.SMALL_FONT);
        messageLabel.setBounds(50, 280, 300, 25);
        loginCard.add(messageLabel);

        // Login button
        loginBtn = UIConstants.createStyledButton("Login");
        loginBtn.setBounds(50, 315, 300, UIConstants.BUTTON_HEIGHT);
        loginBtn.addActionListener(e -> login());
        loginBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                loginBtn.setBackground(UIConstants.PRIMARY_MEDIUM);
                loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(MouseEvent e) {
                loginBtn.setBackground(UIConstants.PRIMARY_DARK);
            }
        });
        loginCard.add(loginBtn);

        rightPanel.add(loginCard);
        mainContent.add(rightPanel);
        add(mainContent, BorderLayout.CENTER);

        // Window closing
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        setLocationRelativeTo(parent);
        setVisible(true);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please fill all fields");
            return;
        }

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id FROM users WHERE username = ? AND password = ? AND is_admin = true")) {
            
            ps.setString(1, username);
            ps.setString(2, password);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    dispose();
                    new MallAdminDashboard();
                } else {
                    messageLabel.setText("Invalid admin credentials");
                }
            }
        } catch (SQLException e) {
            messageLabel.setText("Error: " + e.getMessage());
        }
    }
}