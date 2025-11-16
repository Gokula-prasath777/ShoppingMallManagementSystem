import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ShopOwnerSignupFixed extends Frame {
    private TextField usernameField, passwordField, confirmPasswordField, emailField, phoneField;
    private Button signupBtn, backBtn;
    private Label messageLabel;
    private Frame parent;

    public ShopOwnerSignupFixed(Frame parent) {
        this.parent = parent;
        setTitle("Shop Owner Registration");
        setSize(900, 600);
        setLayout(new BorderLayout(0, 0));
        setBackground(UIConstants.BACKGROUND_LIGHT);

        Panel topPanel = UIConstants.createStyledPanel(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(900, 80));
        Label heading = new Label("Shopping Mall Management System", Label.CENTER);
        heading.setFont(UIConstants.TITLE_FONT);
        heading.setForeground(UIConstants.PRIMARY_DARK);
        topPanel.add(heading, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        Panel mainContent = new Panel(new GridLayout(1, 2, 0, 0));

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
            }
        };
        leftImagePanel.setBackground(UIConstants.PRIMARY_DARK);
        mainContent.add(leftImagePanel);

        Panel rightPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 0, 50));
        rightPanel.setBackground(UIConstants.BACKGROUND_LIGHT);

        Panel signupCard = UIConstants.createCard(null);
        signupCard.setLayout(null);
        signupCard.setBackground(Color.WHITE);
        signupCard.setPreferredSize(new Dimension(400, 500));

        Label titleLabel = new Label("Shop Owner Registration", Label.CENTER);
        titleLabel.setFont(UIConstants.HEADING_FONT);
        titleLabel.setForeground(UIConstants.PRIMARY_DARK);
        titleLabel.setBounds(0, 90, 400, 30);
        signupCard.add(titleLabel);

        Panel usernamePanel = new Panel(null);
        usernamePanel.setBounds(50, 140, 300, 60);
        Label lblUsername = new Label("Username");
        lblUsername.setBounds(0,0,300,25);
        usernamePanel.add(lblUsername);
        usernameField = new TextField();
        usernameField.setBounds(0,25,300,25);
        usernamePanel.add(usernameField);
        signupCard.add(usernamePanel);

        Panel phonePanel = new Panel(null);
        phonePanel.setBounds(50, 420, 300, 60);
        Label lblPhone = new Label("Phone");
        lblPhone.setBounds(0,0,300,25);
        phonePanel.add(lblPhone);
        phoneField = new TextField();
        phoneField.setBounds(0,25,300,25);
        phonePanel.add(phoneField);
        signupCard.add(phonePanel);

        messageLabel = new Label("", Label.CENTER);
        messageLabel.setForeground(UIConstants.ERROR);
        messageLabel.setFont(UIConstants.SMALL_FONT);
        messageLabel.setBounds(50, 490, 300, 20);
        signupCard.add(messageLabel);

        rightPanel.add(signupCard);

        Panel actionButtonPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        actionButtonPanel.setPreferredSize(new Dimension(400, 60));

        signupBtn = new Button("Sign Up");
        signupBtn.setPreferredSize(new Dimension(150, 40));
        signupBtn.addActionListener(e -> signup());
        actionButtonPanel.add(signupBtn);

        backBtn = new Button("Back to Login");
        backBtn.setPreferredSize(new Dimension(150, 40));
        backBtn.addActionListener(e -> {
            dispose();
            new ShopOwnerLogin(parent);
        });
        actionButtonPanel.add(backBtn);

        rightPanel.add(actionButtonPanel);
        mainContent.add(rightPanel);
        add(mainContent, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        setLocationRelativeTo(parent);
        setVisible(true);
    }

    private void signup() {
        // minimal placeholder - mirror the real behaviour in original file
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            messageLabel.setText("Please enter username");
            return;
        }
        messageLabel.setForeground(Color.GREEN);
        messageLabel.setText("(Demo) Registration successful. Please login.");
        new Thread(() -> {
            try { Thread.sleep(1500); dispose(); new ShopOwnerLogin(parent); } catch (InterruptedException ignored) {}
        }).start();
    }
}
