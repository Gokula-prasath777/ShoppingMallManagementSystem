import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginPage extends Frame {
    private TextField tfUsername;
    private TextField tfPassword;
    private Label lblMessage;
    private Button btnLogin;
    private Button btnSignup;
    private Button btnBack;
    private boolean isAdmin;
    private CardLayout cardLayout;
    private Panel mainContent;

    public LoginPage(boolean isAdmin) {
        this.isAdmin = isAdmin;
        setTitle("Shopping Mall Management System - " + (isAdmin ? "Admin Login" : "Shop Owner Login"));
        setSize(900, 600);
        setLayout(new BorderLayout(0, 0));
        setBackground(UIConstants.BACKGROUND_LIGHT);

        // Top Panel with Title and Back Button
        Panel topPanel = UIConstants.createStyledPanel(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(900, 80));
        
        // Back button in top-left
        Panel leftPanel = new Panel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        leftPanel.setBackground(UIConstants.PRIMARY_LIGHT);
        btnBack = new Button("← Back");
        btnBack.setFont(UIConstants.NORMAL_FONT);
        btnBack.setForeground(UIConstants.PRIMARY_DARK);
        btnBack.addActionListener(e -> {
            new UserTypeSelection().setVisible(true);
            dispose();
        });
        leftPanel.add(btnBack);
        topPanel.add(leftPanel, BorderLayout.WEST);
        
        // Main heading in center
        Label heading = new Label("Shopping Mall Management System", Label.CENTER);
        heading.setFont(UIConstants.TITLE_FONT);
        heading.setForeground(UIConstants.PRIMARY_DARK);
        topPanel.add(heading, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);

        // Main content with left and right panels
        mainContent = new Panel(new GridLayout(1, 2, 0, 0));
        
        // Left panel with decorative image/pattern
        Panel leftImagePanel = new Panel() {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient background
                GradientPaint gp = new GradientPaint(
                    0, 0, UIConstants.PRIMARY_DARK,
                    getWidth(), getHeight(), UIConstants.PRIMARY_MEDIUM
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                
                // Draw decorative circles
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillOval(-50, -50, 200, 200);
                g2.fillOval(getWidth()-100, getHeight()-100, 200, 200);
                
                // Draw welcome text
                g2.setColor(Color.WHITE);
                g2.setFont(UIConstants.TITLE_FONT);
                String welcomeText = isAdmin ? "Mall Admin" : "Shop Owner";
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
        loginCard.setLayout(null); // For precise control
        loginCard.setBackground(Color.WHITE);
        loginCard.setPreferredSize(new Dimension(400, 400));

        // Icon and title
        Label iconLabel = new Label(isAdmin ? "👑" : "🏪", Label.CENTER);
        iconLabel.setFont(new Font("Dialog", Font.PLAIN, 48));
        iconLabel.setBounds(0, 30, 400, 50);
        loginCard.add(iconLabel);
        
        Label welcomeLabel = new Label(isAdmin ? "Admin Login" : "Shop Owner Login", Label.CENTER);
        welcomeLabel.setFont(UIConstants.HEADING_FONT);
        welcomeLabel.setForeground(UIConstants.PRIMARY_DARK);
        welcomeLabel.setBounds(0, 90, 400, 30);
        loginCard.add(welcomeLabel);
        
        // Username field with icon-like label
        Panel usernamePanel = new Panel(null);
        usernamePanel.setBounds(50, 140, 300, 60);
        usernamePanel.setBackground(Color.WHITE);
        
        Label lblUsername = new Label("👤 Username");
        lblUsername.setFont(UIConstants.NORMAL_FONT);
        lblUsername.setForeground(UIConstants.TEXT_MEDIUM);
        lblUsername.setBounds(0, 0, 300, 25);
        usernamePanel.add(lblUsername);

        tfUsername = new TextField();
        UIConstants.styleTextField(tfUsername);
        tfUsername.setBounds(0, 25, 300, UIConstants.FIELD_HEIGHT);
        usernamePanel.add(tfUsername);
        loginCard.add(usernamePanel);

        // Password field with icon-like label
        Panel passwordPanel = new Panel(null);
        passwordPanel.setBounds(50, 210, 300, 60);
        passwordPanel.setBackground(Color.WHITE);
        
        Label lblPassword = new Label("🔒 Password");
        lblPassword.setFont(UIConstants.NORMAL_FONT);
        lblPassword.setForeground(UIConstants.TEXT_MEDIUM);
        lblPassword.setBounds(0, 0, 300, 25);
        passwordPanel.add(lblPassword);

        tfPassword = new TextField();
        tfPassword.setEchoChar('●');
        UIConstants.styleTextField(tfPassword);
        tfPassword.setBounds(0, 25, 300, UIConstants.FIELD_HEIGHT);
        passwordPanel.add(tfPassword);
        loginCard.add(passwordPanel);

        // Message label
        lblMessage = new Label("", Label.CENTER);
        lblMessage.setForeground(UIConstants.ERROR);
        lblMessage.setFont(UIConstants.SMALL_FONT);
        lblMessage.setBounds(50, 280, 300, 25);
        loginCard.add(lblMessage);

        // Buttons
        btnLogin = UIConstants.createStyledButton("Login");
        btnLogin.setBounds(50, 315, 300, UIConstants.BUTTON_HEIGHT);
        btnLogin.addActionListener(e -> handleLogin());
        btnLogin.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btnLogin.setBackground(UIConstants.PRIMARY_MEDIUM);
                btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(MouseEvent e) {
                btnLogin.setBackground(UIConstants.PRIMARY_DARK);
            }
        });
        loginCard.add(btnLogin);

        // Sign up text and button
        Label signupText = new Label("Don't have an account?", Label.CENTER);
        signupText.setFont(UIConstants.SMALL_FONT);
        signupText.setForeground(UIConstants.TEXT_MEDIUM);
        signupText.setBounds(50, 355, 300, 25);
        loginCard.add(signupText);

        btnSignup = new Button("Sign Up");
        btnSignup.setFont(UIConstants.NORMAL_FONT);
        btnSignup.setBackground(Color.WHITE);
        btnSignup.setForeground(UIConstants.PRIMARY_DARK);
        btnSignup.setBounds(150, 380, 100, 25);
        btnSignup.addActionListener(e -> {
            new SignupPage();
            dispose();
        });
        btnSignup.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btnSignup.setForeground(UIConstants.PRIMARY_MEDIUM);
                btnSignup.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(MouseEvent e) {
                btnSignup.setForeground(UIConstants.PRIMARY_DARK);
            }
        });
        loginCard.add(btnSignup);

        rightPanel.add(loginCard);
        mainContent.add(rightPanel);
        add(mainContent, BorderLayout.CENTER);

        // Window closing handler
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
                System.exit(0);
            }
        });

        // Enter key handler for login
        tfPassword.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent ke) {
                if (ke.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }
        });

        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private void handleLogin() {
        String username = tfUsername.getText().trim();
        String password = tfPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblMessage.setText("Please enter both username and password");
            return;
        }

        // Show loading state
        btnLogin.setEnabled(false);
        btnLogin.setLabel("Logging in...");
        lblMessage.setForeground(UIConstants.TEXT_MEDIUM);
        lblMessage.setText("Verifying credentials...");

        // Run login in background
        new Thread(() -> {
            try (Connection conn = DBConnect.getConnection()) {
                boolean loginSuccess = false;
                
                if (isAdmin) {
                    // Admin login check
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT * FROM users WHERE username=? AND password=? AND is_admin=1")) {
                        ps.setString(1, username);
                        ps.setString(2, password);
                        ResultSet rs = ps.executeQuery();
                        
                        if (rs.next()) {
                            EventQueue.invokeLater(() -> {
                                new AdminDashboard();
                                dispose();
                            });
                            loginSuccess = true;
                        }
                    }
                } else {
                    // Shop owner login check
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT id, username FROM users WHERE username=? AND password=? AND is_admin=0")) {
                        ps.setString(1, username);
                        ps.setString(2, password);
                        ResultSet rs = ps.executeQuery();
                        
                        if (rs.next()) {
                            final int userId = rs.getInt("id");
                            final String ownerName = rs.getString("username");
                            
                            EventQueue.invokeLater(() -> {
                                new ShopOwnerDashboard(userId, ownerName);
                                dispose();
                            });
                            loginSuccess = true;
                        }
                    }
                }
                
                if (!loginSuccess) {
                    EventQueue.invokeLater(() -> {
                        lblMessage.setForeground(UIConstants.ERROR);
                        lblMessage.setText("Invalid username or password");
                        tfPassword.setText(""); // Clear password field
                        btnLogin.setEnabled(true);
                        btnLogin.setLabel("Login");
                    });
                }
            } catch (SQLException ex) {
                EventQueue.invokeLater(() -> {
                    lblMessage.setForeground(UIConstants.ERROR);
                    lblMessage.setText("Database error: " + ex.getMessage());
                    btnLogin.setEnabled(true);
                    btnLogin.setLabel("Login");
                });
                ex.printStackTrace();
            }
        }).start();
    }
}