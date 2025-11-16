import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ShopOwnerSignup extends Frame {
    private TextField usernameField, passwordField, confirmPasswordField, emailField, phoneField;
    private Button signupBtn, backBtn;
    private Label messageLabel;
    private static final Color THEME_BACKGROUND = new Color(235, 242, 250);
    private Frame parent;

    public ShopOwnerSignup(Frame parent) {
        this.parent = parent;
        setTitle("Shop Owner Registration");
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
        signupCard.setLayout(null);
        signupCard.setBackground(Color.WHITE);
        signupCard.setPreferredSize(new Dimension(400, 580));

        // Icon and title
        Label iconLabel = new Label("🏪", Label.CENTER);
        iconLabel.setFont(new Font("Dialog", Font.PLAIN, 48));
        iconLabel.setBounds(0, 30, 400, 50);
        signupCard.add(iconLabel);
        Label titleLabel = new Label("Shop Owner Registration", Label.CENTER);
        titleLabel.setFont(UIConstants.HEADING_FONT);
        titleLabel.setForeground(UIConstants.PRIMARY_DARK);
        titleLabel.setBounds(0, 90, 400, 30);
        signupCard.add(titleLabel);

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
        passwordField = new TextField();
        passwordField.setEchoChar('●');
        UIConstants.styleTextField(passwordField);
        passwordField.setBounds(0, 25, 300, UIConstants.FIELD_HEIGHT);
        passwordPanel.add(passwordField);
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
        confirmPasswordField = new TextField();
        confirmPasswordField.setEchoChar('●');
        UIConstants.styleTextField(confirmPasswordField);
        confirmPasswordField.setBounds(0, 25, 300, UIConstants.FIELD_HEIGHT);
        confirmPanel.add(confirmPasswordField);
        signupCard.add(confirmPanel);

        // Email field
        Panel emailPanel = new Panel(null);
        emailPanel.setBounds(50, 350, 300, 60);
        emailPanel.setBackground(Color.WHITE);
        Label lblEmail = new Label("✉️ Email");
        lblEmail.setFont(UIConstants.NORMAL_FONT);
        lblEmail.setForeground(UIConstants.TEXT_MEDIUM);
        lblEmail.setBounds(0, 0, 300, 25);
        emailPanel.add(lblEmail);
        emailField = new TextField();
        UIConstants.styleTextField(emailField);
        emailField.setBounds(0, 25, 300, UIConstants.FIELD_HEIGHT);
        emailPanel.add(emailField);
        signupCard.add(emailPanel);

        // Phone field
        Panel phonePanel = new Panel(null);
        phonePanel.setBounds(50, 420, 300, 60);
        phonePanel.setBackground(Color.WHITE);
        Label lblPhone = new Label("📞 Phone");
        lblPhone.setFont(UIConstants.NORMAL_FONT);
        lblPhone.setForeground(UIConstants.TEXT_MEDIUM);
        lblPhone.setBounds(0, 0, 300, 25);
        phonePanel.add(lblPhone);
        phoneField = new TextField();
        UIConstants.styleTextField(phoneField);
        phoneField.setBounds(0, 25, 300, UIConstants.FIELD_HEIGHT);
        phonePanel.add(phoneField);
        signupCard.add(phonePanel);

        // Message label
        messageLabel = new Label("", Label.CENTER);
messageLabel.setForeground(UIConstants.ERROR);
messageLabel.setFont(UIConstants.SMALL_FONT);
messageLabel.setBounds(50, 455, 300, 25);
signupCard.add(messageLabel);

// Buttons
Panel buttonPanel = new Panel(new GridLayout(1, 2, 10, 0));
buttonPanel.setBounds(50, 490, 300, 40);

signupBtn = new Button("Sign Up");
signupBtn.setFont(new Font("Arial", Font.PLAIN, 14));
signupBtn.setBackground(UIConstants.PRIMARY_DARK);
signupBtn.setForeground(Color.WHITE);
signupBtn.addActionListener(e -> signup());
buttonPanel.add(signupBtn);

backBtn = new Button("Back");
backBtn.setFont(new Font("Arial", Font.PLAIN, 14));
backBtn.setBackground(Color.LIGHT_GRAY);
backBtn.setForeground(Color.BLACK);
backBtn.addActionListener(e -> dispose());
buttonPanel.add(backBtn);

signupCard.add(buttonPanel);

        rightPanel.add(signupCard);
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

    private void signup() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        // Validation
        if (username.isEmpty()) {
            messageLabel.setText("Please enter username");
            return;
        }

        if (password.isEmpty()) {
            messageLabel.setText("Please enter password");
            return;
        }

        if (confirmPassword.isEmpty()) {
            messageLabel.setText("Please confirm password");
            return;
        }

        if (email.isEmpty()) {
            messageLabel.setText("Please enter email");
            return;
        }

        if (phone.isEmpty()) {
            messageLabel.setText("Please enter phone number");
            return;
        }

        if (!password.equals(confirmPassword)) {
            messageLabel.setText("Passwords do not match");
            return;
        }

        if (!isValidEmail(email)) {
            messageLabel.setText("Please enter a valid email address");
            return;
        }

        if (!isValidPhone(phone)) {
            messageLabel.setText("Please enter a valid phone number");
            return;
        }

        try (Connection conn = DBConnect.getConnection()) {
            // Check if username already exists
            try (PreparedStatement checkPs = conn.prepareStatement(
                    "SELECT user_id FROM shop_owners WHERE username = ?")) {
                checkPs.setString(1, username);
                ResultSet rs = checkPs.executeQuery();
                if (rs.next()) {
                    messageLabel.setText("Username already exists");
                    return;
                }
            }

            // Insert new shop owner
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO shop_owners (username, password, email, phone) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, email);
                ps.setString(4, phone);
                ps.executeUpdate();

                messageLabel.setForeground(Color.GREEN);
                messageLabel.setText("Registration successful! Please login.");
                
                // Close signup window after 2 seconds
                new Thread(() -> {
                    try {
                        Thread.sleep(2000);
                        dispose();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
            }
        } catch (SQLException e) {
            messageLabel.setText("Error: " + e.getMessage());
        }
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    private boolean isValidPhone(String phone) {
        return phone.matches("\\d{10}");
    }
}