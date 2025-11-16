import java.awt.*;
import java.awt.event.*;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class LoginUI {
    // Common dimensions
    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 600;
    private static final int FORM_WIDTH = 400;
    
    public static void styleLoginFrame(Frame frame, String title, String subtitle) {
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setLayout(new BorderLayout());
        frame.setBackground(UIConstants.PRIMARY_DARK);
        
        // Main gradient panel
        Panel mainPanel = UIConstants.createStyledPanel(new BorderLayout(0, 30));
        
        // Header
        Panel headerPanel = new Panel(new GridLayout(2, 1, 0, 10));
        headerPanel.setBackground(new Color(0, 0, 0, 0));
        
        Label titleLabel = new Label(title, Label.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        
        Label subtitleLabel = new Label(subtitle, Label.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));
        
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        frame.add(mainPanel);
        frame.setLocationRelativeTo(null);
    }
    
    public static Panel createLoginForm() {
        Panel formCard = new Panel(new GridBagLayout()) {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(5, 5, getWidth()-10, getHeight()-10, 10, 10);
                g2.setColor(UIConstants.SHADOW);
                g2.fillRoundRect(5, 5, getWidth()-10, getHeight()-10, 10, 10);
                super.paint(g);
            }
        };
        formCard.setBackground(Color.WHITE);
        formCard.setPreferredSize(new Dimension(FORM_WIDTH, -1));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 30, 10, 30);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;
        
        return formCard;
    }
    
    public static TextField createStyledTextField(String placeholder) {
        TextField field = new TextField(20) {
            private boolean showingPlaceholder = true;
            {
                setText(placeholder);
                setForeground(Color.GRAY);
                
                addFocusListener(new FocusAdapter() {
                    public void focusGained(FocusEvent e) {
                        if (showingPlaceholder) {
                            setText("");
                            setForeground(UIConstants.TEXT_DARK);
                            showingPlaceholder = false;
                        }
                    }
                    public void focusLost(FocusEvent e) {
                        if (getText().isEmpty()) {
                            setText(placeholder);
                            setForeground(Color.GRAY);
                            showingPlaceholder = true;
                        }
                    }
                });
            }
        };
        field.setPreferredSize(new Dimension(300, 35));
        field.setFont(UIConstants.NORMAL_FONT);
        return field;
    }
    
    public static Button createLoginButton(String text) {
        Button btn = new Button(text) {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isEnabled()) {
                    GradientPaint gradient = new GradientPaint(
                        0, 0, UIConstants.GRADIENT_START,
                        0, getHeight(), UIConstants.GRADIENT_END);
                    g2.setPaint(gradient);
                } else {
                    g2.setColor(UIConstants.TEXT_MEDIUM);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(UIConstants.TEXT_LIGHT);
                g2.setFont(new Font("Arial", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getLabel())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getLabel(), x, y);
            }
        };
        btn.setPreferredSize(new Dimension(300, 40));
        return btn;
    }
    
    public static void addBackButton(Panel panel, Frame frame) {
        Button backBtn = createLoginButton("← Back");
        backBtn.setPreferredSize(new Dimension(100, 35));
        backBtn.addActionListener(e -> {
            frame.dispose();
            new UserTypeSelection().setVisible(true);
        });
        panel.add(backBtn);
    }
}