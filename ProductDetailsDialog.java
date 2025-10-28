import java.awt.*;
import javax.swing.*;

public class ProductDetailsDialog extends JDialog {

    public ProductDetailsDialog(JFrame parent, String productName, double price, int stock, String seller, String location, String specs, Image image) {
        super(parent, "Product Details: " + productName, true);
        setSize(600, 450);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(Color.WHITE);

        // --- Image Panel (Left) ---
        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setOpaque(false);
        imagePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        ImageIcon productIcon = new ImageIcon(image.getScaledInstance(200, 200, Image.SCALE_SMOOTH));
        JLabel imageLabel = new JLabel(productIcon);
        imagePanel.add(imageLabel, BorderLayout.CENTER);

        // --- Details Panel (Right) ---
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setOpaque(false);
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 20));

        // Product Name
        JLabel nameLabel = new JLabel(productName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Price
        JLabel priceLabel = new JLabel(String.format("₱ %,.2f", price));
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        priceLabel.setForeground(new Color(230, 81, 0));
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Seller and Location
        JLabel sellerLabel = new JLabel("Sold by: " + seller);
        sellerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sellerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel locationLabel = new JLabel("Ships from: " + location);
        locationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        locationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Stock
        JLabel stockLabel = new JLabel("Stock: " + stock);
        stockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        stockLabel.setForeground(stock > 0 ? new Color(76, 175, 80) : Color.RED);
        stockLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Specifications
        JLabel specsTitleLabel = new JLabel("Specifications:");
        specsTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        specsTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea specsArea = new JTextArea(specs);
        specsArea.setEditable(false);
        specsArea.setLineWrap(true);
        specsArea.setWrapStyleWord(true);
        specsArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        specsArea.setOpaque(false);
        specsArea.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        JScrollPane specsScrollPane = new JScrollPane(specsArea);
        specsScrollPane.setOpaque(false);
        specsScrollPane.getViewport().setOpaque(false);
        specsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        specsScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Add components to details panel
        detailsPanel.add(nameLabel);
        detailsPanel.add(Box.createVerticalStrut(10));
        detailsPanel.add(priceLabel);
        detailsPanel.add(Box.createVerticalStrut(15));
        detailsPanel.add(sellerLabel);
        detailsPanel.add(locationLabel);
        detailsPanel.add(stockLabel);
        detailsPanel.add(Box.createVerticalStrut(20));
        detailsPanel.add(specsTitleLabel);
        detailsPanel.add(specsScrollPane);

        add(imagePanel, BorderLayout.WEST);
        add(detailsPanel, BorderLayout.CENTER);
    }
}
