import java.awt.*;

public class UIConstants {
    // Main theme colors
    public static final Color PRIMARY_DARK = new Color(25, 118, 210);    // Dark blue
    public static final Color PRIMARY_MEDIUM = new Color(64, 169, 255);  // Medium blue
    public static final Color PRIMARY_LIGHT = new Color(232, 240, 254);  // Light blue background
    public static final Color ACCENT = new Color(0, 176, 255);          // Accent blue
    public static final Color SECONDARY = new Color(103, 58, 183);      // Purple
    public static final Color SHADOW = new Color(0, 0, 0, 30);         // Transparent black for shadows
    public static final Color BACKGROUND_LIGHT = new Color(245, 245, 245); // Light gray background
    
    // Gradients
    public static final Color GRADIENT_START = new Color(25, 118, 210);
    public static final Color GRADIENT_END = new Color(64, 169, 255);
    
    // Status colors
    public static final Color SUCCESS = new Color(76, 175, 80);         // Green
    public static final Color ERROR = new Color(211, 47, 47);          // Red
    public static final Color WARNING = new Color(255, 152, 0);        // Orange
    
    // Text colors
    public static final Color TEXT_DARK = new Color(33, 33, 33);       // Nearly black
    public static final Color TEXT_MEDIUM = new Color(97, 97, 97);     // Dark gray
    public static final Color TEXT_LIGHT = new Color(255, 255, 255);   // White
    
    // Font styles
    public static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    public static final Font HEADING_FONT = new Font("Arial", Font.BOLD, 18);
    public static final Font NORMAL_FONT = new Font("Arial", Font.PLAIN, 14);
    public static final Font SMALL_FONT = new Font("Arial", Font.PLAIN, 12);
    
    // Common dimensions
    public static final int PADDING = 15;
    public static final int BUTTON_HEIGHT = 35;
    public static final int FIELD_HEIGHT = 30;
    public static final Dimension BUTTON_SIZE = new Dimension(120, BUTTON_HEIGHT);
    public static final Dimension FIELD_SIZE = new Dimension(200, FIELD_HEIGHT);
    
    // Utility method to style a button
    public static void styleButton(Button btn) {
        btn.setBackground(PRIMARY_DARK);
        btn.setForeground(TEXT_LIGHT);
        btn.setFont(NORMAL_FONT);
        btn.setPreferredSize(BUTTON_SIZE);
    }
    
    // Utility method to style a text field
    public static void styleTextField(TextField field) {
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_DARK);
        field.setFont(NORMAL_FONT);
        field.setPreferredSize(FIELD_SIZE);
    }
    
    // Utility method to style a heading label
    public static void styleHeading(Label label) {
        label.setFont(HEADING_FONT);
        label.setForeground(PRIMARY_DARK);
    }
    
    // Utility method to style a panel with padding
    public static Panel createStyledPanel(LayoutManager layout) {
        Panel panel = new Panel(layout) {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(
                    0, 0, GRADIENT_START,
                    0, getHeight(), GRADIENT_END);
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
                super.paint(g);
            }
        };
        panel.setBackground(PRIMARY_LIGHT);
        return panel;
    }

    public static Panel createCard(LayoutManager layout) {
        Panel card = new Panel(layout) {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(5, 5, getWidth()-10, getHeight()-10, 10, 10);
                g2.setColor(SHADOW);
                g2.fillRoundRect(5, 5, getWidth()-10, getHeight()-10, 10, 10);
                super.paint(g);
            }
        };
        card.setBackground(Color.WHITE);
        return card;
    }

    public static Button createStyledButton(String text) {
        Button btn = new Button(text) {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isEnabled()) {
                    GradientPaint gradient = new GradientPaint(
                        0, 0, GRADIENT_START,
                        0, getHeight(), GRADIENT_END);
                    g2.setPaint(gradient);
                } else {
                    g2.setColor(TEXT_MEDIUM);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(TEXT_LIGHT);
                g2.setFont(HEADING_FONT);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getLabel())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getLabel(), x, y);
            }
        };
        btn.setPreferredSize(BUTTON_SIZE);
        return btn;
    }

    public static TextField createStyledField(int columns) {
        TextField field = new TextField(columns) {
            @Override
            public void paint(Graphics g) {
                super.paint(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PRIMARY_MEDIUM);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
            }
        };
        field.setFont(NORMAL_FONT);
        field.setPreferredSize(FIELD_SIZE);
        return field;
    }
}