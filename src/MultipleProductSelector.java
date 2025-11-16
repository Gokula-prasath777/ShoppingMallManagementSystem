import java.awt.*;
import java.awt.event.*;
import java.awt.List;
import java.util.Vector;
import java.sql.*;

public class MultipleProductSelector extends Dialog {
    private List productList;
    private Vector<ProductEntry> selectedProducts;
    private Button addButton, removeButton, doneButton;
    private TextField nameField, priceField, quantityField;
    private Label messageLabel;
    private static final Color THEME_BACKGROUND = new Color(235, 242, 250);
    private static final Color THEME_DARK = new Color(25, 118, 210);
    private boolean confirmed = false;

    public class ProductEntry {
        String name;
        double price;
        int quantity;

        public ProductEntry(String name, double price, int quantity) {
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }

        @Override
        public String toString() {
            return String.format("%s - $%.2f (Qty: %d)", name, price, quantity);
        }
    }

    public MultipleProductSelector(Frame parent) {
        super(parent, "Add Products", true);
        setSize(500, 400);
        setLayout(new BorderLayout(10, 10));
        setBackground(THEME_BACKGROUND);

        // Product entry panel
        Panel entryPanel = new Panel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Product name
        gbc.gridx = 0; gbc.gridy = 0;
        entryPanel.add(new Label("Product Name:"), gbc);
        gbc.gridx = 1;
        nameField = new TextField(20);
        entryPanel.add(nameField, gbc);

        // Price
        gbc.gridx = 0; gbc.gridy = 1;
        entryPanel.add(new Label("Price:"), gbc);
        gbc.gridx = 1;
        priceField = new TextField(10);
        entryPanel.add(priceField, gbc);

        // Quantity
        gbc.gridx = 0; gbc.gridy = 2;
        entryPanel.add(new Label("Quantity:"), gbc);
        gbc.gridx = 1;
        quantityField = new TextField(10);
        entryPanel.add(quantityField, gbc);

        // Add button
        gbc.gridx = 1; gbc.gridy = 3;
        addButton = new Button("Add Product");
        addButton.addActionListener(e -> addProduct());
        entryPanel.add(addButton, gbc);

        add(entryPanel, BorderLayout.NORTH);

        // List of added products
        Panel centerPanel = new Panel(new BorderLayout(5, 5));
        centerPanel.add(new Label("Added Products:"), BorderLayout.NORTH);
        productList = new List(10);
        centerPanel.add(productList, BorderLayout.CENTER);

        // Remove button
        removeButton = new Button("Remove Selected");
        removeButton.addActionListener(e -> removeProduct());
        centerPanel.add(removeButton, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Message label
        messageLabel = new Label("", Label.CENTER);
        messageLabel.setForeground(Color.RED);
        add(messageLabel, BorderLayout.EAST);

        // Bottom panel with Done button
        Panel bottomPanel = new Panel(new FlowLayout());
        doneButton = new Button("Done");
        doneButton.addActionListener(e -> {
            if (productList.getItemCount() > 0) {
                confirmed = true;
                dispose();
            } else {
                messageLabel.setText("Add at least one product");
            }
        });
        bottomPanel.add(doneButton);
        add(bottomPanel, BorderLayout.SOUTH);

        selectedProducts = new Vector<>();

        // Window closing handler
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                confirmed = false;
                dispose();
            }
        });

        setLocationRelativeTo(parent);
    }

    private void addProduct() {
        String name = nameField.getText().trim();
        String priceStr = priceField.getText().trim();
        String qtyStr = quantityField.getText().trim();

        if (name.isEmpty() || priceStr.isEmpty() || qtyStr.isEmpty()) {
            messageLabel.setText("Fill all fields");
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            int quantity = Integer.parseInt(qtyStr);

            if (price <= 0 || quantity <= 0) {
                messageLabel.setText("Price and quantity must be positive");
                return;
            }

            // Check for duplicate product name
            for (ProductEntry entry : selectedProducts) {
                if (entry.name.equalsIgnoreCase(name)) {
                    messageLabel.setText("Product already added");
                    return;
                }
            }

            ProductEntry entry = new ProductEntry(name, price, quantity);
            selectedProducts.add(entry);
            productList.add(entry.toString());

            // Clear fields
            nameField.setText("");
            priceField.setText("");
            quantityField.setText("");
            messageLabel.setText("");

        } catch (NumberFormatException e) {
            messageLabel.setText("Invalid price or quantity format");
        }
    }

    private void removeProduct() {
        int index = productList.getSelectedIndex();
        if (index != -1) {
            productList.remove(index);
            selectedProducts.remove(index);
        }
    }

    public Vector<ProductEntry> getSelectedProducts() {
        return selectedProducts;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}