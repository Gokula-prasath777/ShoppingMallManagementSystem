import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AdminDashboard extends Frame {
    private Label welcomeLabel;
    private Panel menuPanel;

    public AdminDashboard() {
        setTitle("Admin Dashboard - Shopping Mall Management System");
        setSize(800, 600);
        setLayout(new BorderLayout(10, 10));

        // Welcome Panel at the top
        Panel topPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        welcomeLabel = new Label("Welcome to Shopping Mall Management System", Label.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(welcomeLabel);
        add(topPanel, BorderLayout.NORTH);

        // Menu Panel in the center
        menuPanel = new Panel(new GridLayout(2, 2, 20, 20));
        menuPanel.setBackground(new Color(240, 240, 240));

        // Menu buttons with icons (represented by symbols)
        addMenuButton("�店 Manage Shops", e -> openShopsManagement());
        addMenuButton("📦 Manage Products", e -> openProductsManagement());
        addMenuButton("💰 Billing", e -> openBilling());
        addMenuButton("📊 Reports", e -> openReports());

        // Add padding around the menu panel
        Panel paddedMenuPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 50, 50));
        paddedMenuPanel.add(menuPanel);
        add(paddedMenuPanel, BorderLayout.CENTER);

        // Logout button at the bottom
        Panel bottomPanel = new Panel(new FlowLayout(FlowLayout.RIGHT));
        Button logoutBtn = new Button("Logout");
        logoutBtn.setPreferredSize(new Dimension(100, 30));
        logoutBtn.addActionListener(e -> logout());
        bottomPanel.add(logoutBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // Window listener
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
                System.exit(0);
            }
        });

        // Center the window on screen
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void addMenuButton(String label, ActionListener listener) {
        Button btn = new Button(label);
        btn.setFont(new Font("Arial", Font.PLAIN, 16));
        btn.setPreferredSize(new Dimension(200, 100));
        btn.addActionListener(listener);
        menuPanel.add(btn);
    }

    private void openShopsManagement() {
        // Open shops management window
        new ShopsManagement();
    }

    private void openProductsManagement() {
        // Open products management window
        new ProductsManagement();
    }

    private void openBilling() {
        // Open billing window
        new Billing();
    }

    private void openReports() {
        // Open reports window
        new Reports();
    }

    private void logout() {
        new LoginPage(true);
        dispose();
    }
}
