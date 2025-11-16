import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SignupPage extends Frame {
    private TextField tfUsername;
    private TextField tfPassword;
    private TextField tfConfirmPassword;
    private Label lblMessage;
    private Button btnSignup;
    private Button btnBack;

    public SignupPage() {
        setTitle("Shopping Mall Management System - Shop Owner Signup");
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
            new LoginPage(false);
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
        Panel mainContent = new Panel(new GridLayout(1, 2, 0, 0));
        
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
                String welcomeText = "Shop Owner";
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(welcomeText);
                g2.drawString(welcomeText, (getWidth()-textWidth)/2, getHeight()/2);
                
                String signupText = "Registration";
                textWidth = fm.stringWidth(signupText);
                g2.setFont(UIConstants.HEADING_FONT);
                g2.drawString(signupText, (getWidth()-textWidth)/2, getHeight()/2 + 40);
            }
        };
        leftImagePanel.setBackground(UIConstants.PRIMARY_DARK);
        mainContent.add(leftImagePanel);
        
        // Right panel with signup form
        Panel rightPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 0, 50));
        rightPanel.setBackground(UIConstants.BACKGROUND_LIGHT);
        
        // Signup card panel
        Panel signupCard = UIConstants.createCard(null);
        signupCard.setLayout(null); // For precise control
        signupCard.setBackground(Color.WHITE);
        signupCard.setPreferredSize(new Dimension(400, 450));

        // Icon and title
        Label iconLabel = new Label("🏪", Label.CENTER);
        iconLabel.setFont(new Font("Dialog", Font.PLAIN, 48));
        iconLabel.setBounds(0, 30, 400, 50);
        signupCard.add(iconLabel);
        
        Label titleLabel = new Label("Create Shop Owner Account", Label.CENTER);
        titleLabel.setFont(UIConstants.HEADING_FONT);
        titleLabel.setForeground(UIConstants.PRIMARY_DARK);
        titleLabel.setBounds(0, 90, 400, 30);
        signupCard.add(titleLabel);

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
        signupCard.add(usernamePanel);

        // Password field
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
        signupCard.add(passwordPanel);

        // Confirm Password field
        Panel confirmPanel = new Panel(null);
        confirmPanel.setBounds(50, 280, 300, 60);
        confirmPanel.setBackground(Color.WHITE);
        
        Label lblConfirm = new Label("🔒 Confirm Password");
        lblConfirm.setFont(UIConstants.NORMAL_FONT);
        lblConfirm.setForeground(UIConstants.TEXT_MEDIUM);
        lblConfirm.setBounds(0, 0, 300, 25);
        confirmPanel.add(lblConfirm);

        tfConfirmPassword = new TextField();
        tfConfirmPassword.setEchoChar('●');
        UIConstants.styleTextField(tfConfirmPassword);
        tfConfirmPassword.setBounds(0, 25, 300, UIConstants.FIELD_HEIGHT);
        confirmPanel.add(tfConfirmPassword);
        signupCard.add(confirmPanel);

        // Message label
        lblMessage = new Label("", Label.CENTER);
        lblMessage.setForeground(UIConstants.ERROR);
        lblMessage.setFont(UIConstants.SMALL_FONT);
        lblMessage.setBounds(50, 350, 300, 25);
        signupCard.add(lblMessage);

        // Sign up button
        btnSignup = UIConstants.createStyledButton("Create Account");
        btnSignup.setBounds(50, 385, 300, UIConstants.BUTTON_HEIGHT);
        btnSignup.addActionListener(e -> handleSignup());
        btnSignup.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btnSignup.setBackground(UIConstants.PRIMARY_MEDIUM);
                btnSignup.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(MouseEvent e) {
                btnSignup.setBackground(UIConstants.PRIMARY_DARK);
            }
        });
        signupCard.add(btnSignup);

        rightPanel.add(signupCard);
        mainContent.add(rightPanel);
        add(mainContent, BorderLayout.CENTER);

        // Event handlers
        btnSignup.addActionListener(e -> handleSignup());
        btnBack.addActionListener(e -> {
            new LoginPage(false);  // Open shop owner login
            dispose();
        });

        // Window close
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
                System.exit(0);
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void handleSignup() {
        String username = tfUsername.getText().trim();
        String password = tfPassword.getText().trim();
        String confirmPassword = tfConfirmPassword.getText().trim();

        // Validation
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            lblMessage.setForeground(UIConstants.ERROR);
            lblMessage.setText("Please fill all fields");
            return;
        }

        if (!password.equals(confirmPassword)) {
            lblMessage.setForeground(UIConstants.ERROR);
            lblMessage.setText("Passwords do not match");
            return;
        }

        // Show loading state
        btnSignup.setEnabled(false);
        btnSignup.setLabel("Creating Account...");
        lblMessage.setForeground(UIConstants.TEXT_MEDIUM);
        lblMessage.setText("Checking availability...");

        // Run signup in background
        new Thread(() -> {
            try (Connection conn = DBConnect.getConnection()) {
                // First check if username exists
                try (PreparedStatement checkPs = conn.prepareStatement(
                        "SELECT username FROM users WHERE username = ?")) {
                    checkPs.setString(1, username);
                    ResultSet rs = checkPs.executeQuery();
                    if (rs.next()) {
                        EventQueue.invokeLater(() -> {
                            lblMessage.setForeground(UIConstants.ERROR);
                            lblMessage.setText("Username already exists");
                            btnSignup.setEnabled(true);
                            btnSignup.setLabel("Create Account");
                        });
                        return;
                    }
                }

                // Update status
                EventQueue.invokeLater(() -> {
                    lblMessage.setForeground(UIConstants.TEXT_MEDIUM);
                    lblMessage.setText("Creating your account...");
                });

                // Insert new user as shop owner (is_admin = 0)
                try (PreparedStatement insertPs = conn.prepareStatement(
                        "INSERT INTO users (username, password, is_admin) VALUES (?, ?, 0)")) {
                    insertPs.setString(1, username);
                    insertPs.setString(2, password);
                    insertPs.executeUpdate();
                    
                    EventQueue.invokeLater(() -> {
                        lblMessage.setForeground(UIConstants.SUCCESS);
                        lblMessage.setText("Account created successfully!");
                        btnSignup.setLabel("✓ Success!");
                    });
                    
                    // Wait for 2 seconds then go to login page
                    Thread.sleep(2000);
                    EventQueue.invokeLater(() -> {
                        new LoginPage(false);  // Open shop owner login
                        dispose();
                    });
                }
            } catch (SQLException ex) {
                EventQueue.invokeLater(() -> {
                    lblMessage.setForeground(UIConstants.ERROR);
                    lblMessage.setText("Error: " + ex.getMessage());
                    btnSignup.setEnabled(true);
                    btnSignup.setLabel("Create Account");
                });
                ex.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}