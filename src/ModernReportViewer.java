import java.awt.*;
import java.awt.event.*;

public class ModernReportViewer extends Frame {
    private TextArea reportArea;
    private Label titleLabel;
    private Label summaryLabel;
    private Panel chartsPanel;
    private static final int WINDOW_WIDTH = 1000;
    private static final int WINDOW_HEIGHT = 700;

    public ModernReportViewer(String title, String reportText) {
        setTitle(title);
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setLayout(new BorderLayout(15, 15));
        setBackground(UIConstants.PRIMARY_LIGHT);

        // Header Panel with gradient
        Panel headerPanel = UIConstants.createStyledPanel(new BorderLayout());
        headerPanel.setPreferredSize(new Dimension(WINDOW_WIDTH, 80));
        
        titleLabel = new Label(title, Label.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBackground(new Color(0, 0, 0, 0));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);

        // Main content panel
        Panel contentPanel = new Panel(new BorderLayout(15, 15));
        contentPanel.setBackground(UIConstants.PRIMARY_LIGHT);

        // Left panel - Report text with card style
        Panel reportCard = UIConstants.createCard(new BorderLayout(10, 10));
        reportCard.setPreferredSize(new Dimension(600, 0));
        
        // Report area with custom styling
        reportArea = new TextArea() {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                                  RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                super.paint(g);
            }
        };
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        reportArea.setBackground(Color.WHITE);
        reportArea.setText(reportText);
        reportArea.setEditable(false);
        reportCard.add(reportArea, BorderLayout.CENTER);
        
        contentPanel.add(reportCard, BorderLayout.CENTER);

        // Right panel - Summary and charts
        Panel rightPanel = new Panel(new BorderLayout(10, 10));
        rightPanel.setPreferredSize(new Dimension(300, 0));
        
        // Summary card
        Panel summaryCard = UIConstants.createCard(new BorderLayout(10, 10));
        summaryLabel = new Label("Summary", Label.CENTER);
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 16));
        summaryLabel.setForeground(UIConstants.PRIMARY_DARK);
        summaryCard.add(summaryLabel, BorderLayout.NORTH);
        rightPanel.add(summaryCard, BorderLayout.NORTH);
        
        // Charts panel card
        chartsPanel = UIConstants.createCard(new BorderLayout());
        chartsPanel.setPreferredSize(new Dimension(300, 400));
        rightPanel.add(chartsPanel, BorderLayout.CENTER);
        
        contentPanel.add(rightPanel, BorderLayout.EAST);
        
        add(contentPanel, BorderLayout.CENTER);

        // Close button
        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(UIConstants.PRIMARY_LIGHT);
        Button closeBtn = UIConstants.createStyledButton("Close");
        closeBtn.addActionListener(e -> dispose());
        buttonPanel.add(closeBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // Window listener
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        // Position window
        setLocationRelativeTo(null);
    }

    public void setSummary(String text) {
        summaryLabel.setText(text);
    }

    public void addChart(Component chart) {
        chartsPanel.add(chart);
        chartsPanel.revalidate();
    }

    public static void showReport(String title, String reportText) {
        ModernReportViewer viewer = new ModernReportViewer(title, reportText);
        viewer.setVisible(true);
    }
}