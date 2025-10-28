import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.geom.Rectangle2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.*;

public class EcommerceSystem extends JFrame {
    private ProfileScreen profileScreen;
    // private JTable cartTable; // No longer needed here
    private DefaultTableModel tableModel;
    // private JLabel totalLabel; // Moved to CartDialog
    private int orderCounter = 1000;
    private java.util.List<String> orderHistory = new java.util.ArrayList<>();
    private String customerName;
    private Map<String, Double> productPrices = new HashMap<>();
    private Map<String, Integer> productStocks = new HashMap<>();
    private Map<String, List<Review>> productReviews = new HashMap<>();
    private Map<String, String> productLocations = new HashMap<>();
    private Map<String, String> productSpecifications = new HashMap<>();
    private Map<String, String> brandSellers = new HashMap<>();

    // Dark mode and design variables
    private boolean darkMode = false;
    private JToggleButton darkModeToggle;
    private JPanel floatingNavBar;
    private GradientPanel gradientBackground;

    // Scroll panes for quick action buttons
    private JScrollPane productScrollPane;

    private JTextField searchField;
    private ModernButton searchButton;
    private GradientCartButton viewCartBtn; // Make this a field to access it later
    private Map<String, JPanel> productCards = new HashMap<>();
    private List<JMenuItem> suggestionItems = new ArrayList<>();
    private JPopupMenu suggestionPopup;
    // private JScrollPane tableScrollPane; // No longer needed here

    public EcommerceSystem(String name) {
        this.customerName = name;
        
        // Load order history from file
        loadOrderHistory();

        // Load product reviews from file
        loadReviews();

        // Load product specifications
        initializeSpecifications();
        
        // Check if user has at least one saved address
        boolean hasAddress = !UserDataManager.getSavedAddresses().isEmpty();
        
        setTitle("🛒 E-Commerce Order System");
        setSize(1200, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Add a window listener to save the cart on closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                saveCart();
                saveReviews();
                super.windowClosing(e);
            }
        });

        // Create harmonious background panel with complementary colors
        gradientBackground = new GradientPanel();
        gradientBackground.setLayout(new BorderLayout());
        gradientBackground.setColors(new Color(255, 248, 225), new Color(255, 241, 199));
        setContentPane(gradientBackground);

        // Initialize products with prices and stocks
        // Keyboards (Wired / General)
        productPrices.put("Logitech G Pro Keyboard", 6500.00);
        productPrices.put("Razer Huntsman Keyboard Mini", 7000.00);
        productPrices.put("Corsair K70 Keyboard", 8500.00);
        productPrices.put("SteelSeries Apex Pro Keyboard", 9500.00);
        productPrices.put("HyperX Alloy Origins Keyboard", 5500.00);
      
        // Wireless Keyboards
        productPrices.put("Logitech MX Keys", 5499.00);
        productPrices.put("Microsoft Surface Keyboard", 4999.00);
        productPrices.put("Apple Magic Keyboard", 5999.00);
        productPrices.put("Keychron K2 Wireless Keyboard", 4599.00);
        productPrices.put("Razer Pro Type Ultra Keyboard", 8999.00);
       
        // Wireless Mouse
        productPrices.put("Logitech MX Master 3S Mouse", 5499.00);
        productPrices.put("Razer Viper Ultimate Mouse", 6499.00);
        productPrices.put("Corsair Dark Core RGB Pro Mouse", 4800.00);
        productPrices.put("ASUS ROG Keris Wireless Mouse", 4500.00);
        productPrices.put("HyperX Pulsefire Dart Mouse", 5499.00);
     
        // Laptop Stands
        productPrices.put("Rain Design mStand (Laptop Stand)", 2500.00);
        productPrices.put("Twelve South Curve Stand (Laptop Stand)", 2800.00);
        productPrices.put("MOFT Z Stand (Laptop Stand)", 1800.00);
        productPrices.put("Roost Laptop Stand", 3500.00);
        productPrices.put("Nulaxy C3 Laptop Stand", 1500.00);
       
        // Monitors
        productPrices.put("Dell Ultrasharp U2721DE Monitor", 25000.00);
        productPrices.put("ASUS ProArt PA278QV Monitor", 22000.00);
        productPrices.put("LG UltraGear 27GN950 Monitor", 45000.00);
        productPrices.put("Samsung Odyssey G7 Monitor", 35000.00);
        productPrices.put("Acer Predator XB273K Monitor", 48000.00);
       
        // Headphones
        productPrices.put("Sony WH-1000XM4 Headphones", 17999.00);
        productPrices.put("Bose QuietComfort 45 Headphones", 16500.00);
        productPrices.put("Sennheiser HD 660 S Headphones", 24000.00);
        productPrices.put("Audio-Technica ATH-M50x Headphones", 8500.00);
        productPrices.put("Beyerdynamic DT 990 Pro Headphones", 9500.00);
       
        // USB Flash Drives
       
        productPrices.put("Corsair 128GB Flash Voyager USB Drive", 1500.00);
        productPrices.put("Verbatim 128GB PinStripe USB Drive", 650.00);
        productPrices.put("Lexar 128GB JumpDrive M400 USB 3.2 Gen 1 Flash Drive", 850.00);
        productPrices.put("Patriot 128GB Supersonic Rage USB Drive", 1200.00);
        productPrices.put("HP 128GB x796w USB Drive", 950.00);

        // Initialize product stocks
        // Keyboards (Wired / General)
        productStocks.put("Logitech G Pro Keyboard", 25);
        productStocks.put("Razer Huntsman Keyboard Mini", 20);
        productStocks.put("Corsair K70 Keyboard", 18);
        productStocks.put("SteelSeries Apex Pro Keyboard", 15);
        productStocks.put("HyperX Alloy Origins Keyboard", 30);
       
        // Wireless Keyboards
        productStocks.put("Logitech MX Keys", 40);
        productStocks.put("Microsoft Surface Keyboard", 30);
        productStocks.put("Apple Magic Keyboard", 25);
        productStocks.put("Keychron K2 Wireless Keyboard", 30);
        productStocks.put("Razer Pro Type Ultra Keyboard", 15);
      
        // Wireless Mouse
        productStocks.put("Logitech MX Master 3S Mouse", 50);
        productStocks.put("Razer Viper Ultimate Mouse", 35);
        productStocks.put("Corsair Dark Core RGB Pro Mouse", 28);
        productStocks.put("ASUS ROG Keris Wireless Mouse", 25);
        productStocks.put("HyperX Pulsefire Dart Mouse", 30);
       
        // Laptop Stands
        productStocks.put("Rain Design mStand (Laptop Stand)" , 30);
        productStocks.put("Twelve South Curve Stand (Laptop Stand)", 25);
        productStocks.put("MOFT Z Stand (Laptop Stand)", 40);
        productStocks.put("Roost Laptop Stand", 20);
        productStocks.put("Nulaxy C3 Laptop Stand", 50);
       
        // Monitors
        productStocks.put("Dell Ultrasharp U2721DE Monitor", 15);
        productStocks.put("ASUS ProArt PA278QV Monitor", 12);
        productStocks.put("LG UltraGear 27GN950 Monitor", 10);
        productStocks.put("Samsung Odyssey G7 Monitor", 14);
        productStocks.put("Acer Predator XB273K Monitor", 8);
       
        // Headphones
        productStocks.put("Sony WH-1000XM4 Headphones", 20);
        productStocks.put("Bose QuietComfort 45 Headphones", 18);
        productStocks.put("Sennheiser HD 660 S Headphones", 12);
        productStocks.put("Audio-Technica ATH-M50x Headphones", 40);
        productStocks.put("Beyerdynamic DT 990 Pro Headphones", 30);
       
        // USB Flash Drives
      
        productStocks.put("Corsair 128GB Flash Voyager USB Drive", 80);
        productStocks.put("Verbatim 128GB PinStripe USB Drive", 300);
        productStocks.put("Lexar 128GB JumpDrive M400 USB 3.2 Gen 1 Flash Drive", 160);
        productStocks.put("Patriot 128GB Supersonic Rage USB Drive", 100);
        productStocks.put("HP 128GB x796w USB Drive", 140);

        // Initialize brand sellers
        brandSellers.put("Logitech", "Logitech Official Store");
        brandSellers.put("Razer", "Razer Flagship Store");
        brandSellers.put("Corsair", "Corsair Philippines");
        brandSellers.put("SteelSeries", "SteelSeries LazMall");
        brandSellers.put("HyperX", "HyperX Official Store");
        brandSellers.put("Microsoft", "Microsoft Authorized Store");
        brandSellers.put("Apple", "Apple Flagship Store");
        brandSellers.put("Keychron", "Keychron Philippines");
        brandSellers.put("ASUS", "ASUS Official Store");
        brandSellers.put("Rain Design", "Rain Design PH");
        brandSellers.put("Twelve South", "Twelve South PH");
        brandSellers.put("MOFT", "MOFT Official Store");
        brandSellers.put("Roost", "Roost Stand PH");
        brandSellers.put("Nulaxy", "Nulaxy Philippines");
        brandSellers.put("Dell", "Dell Official Store");
        brandSellers.put("LG", "LG Flagship Store");
        brandSellers.put("Samsung", "Samsung Official Store");
        brandSellers.put("Acer", "Acer Philippines");
        brandSellers.put("Sony", "Sony Centre");
        brandSellers.put("Bose", "Bose Official Store");
        brandSellers.put("Sennheiser", "Sennheiser Official Store");
        brandSellers.put("Audio-Technica", "Audio-Technica PH");
        brandSellers.put("Beyerdynamic", "Beyerdynamic Philippines");
        brandSellers.put("Verbatim", "Verbatim Official Store");
        brandSellers.put("Lexar", "Lexar Flagship Store");
        brandSellers.put("Patriot", "Patriot Memory PH");
        brandSellers.put("HP", "HP Official Store");

        // Initialize product locations
        List<String> addresses = Arrays.asList(
            "Brgy. Poblacion, Makati City",
            "Brgy. Sta. Cruz, Manila City",
            "Brgy. Lahug, Cebu City",
            "Brgy. San Roque, Quezon City",
            "Brgy. Pampang, Angeles City",
            "Brgy. Bajada, Davao City",
            "Brgy. Baclaran, Parañaque City",
            "Brgy. Zone II, Legazpi City",
            "Brgy. 3, Batangas City",
            "Brgy. San Agustin, Dasmariñas",
            "Brgy. Tinago, Dumaguete City",
            "Brgy. Tagapo, Santa Rosa City",
            "Brgy. San Isidro, Taytay, Rizal",
            "Brgy. Singcang, Bacolod City",
            "Brgy. Capitol Site, Baguio City"
        );
        Random rand = new Random();
        productPrices.keySet().forEach(productName -> productLocations.put(productName, addresses.get(rand.nextInt(addresses.size()))));

        // Top panel with welcome banner and quick actions
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        // Welcome banner
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setOpaque(false);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        JLabel welcomeLabel = new JLabel("Welcome back, " + customerName + "!", JLabel.RIGHT);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(25, 118, 210));

        //JLabel titleLabel = new JLabel("E-Commerce Store", JLabel.LEFT);
        //titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        //titleLabel.setForeground(new Color(25, 118, 210));

        // Wrap titleLabel in a centering panel
        //JPanel centerTitlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        //centerTitlePanel.setOpaque(false); // Keep background transparent
        //centerTitlePanel.add(titleLabel);

        welcomePanel.add(welcomeLabel, BorderLayout.EAST);
        //welcomePanel.add(centerTitlePanel, BorderLayout.CENTER);

        // --- Search Bar Panel ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        searchPanel.setOpaque(false);
        searchField = new JTextField(30);
        searchButton = new ModernButton("Search", new Color(25, 118, 210));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setText("Search for products...");
        searchField.setForeground(Color.GRAY);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        suggestionPopup = new JPopupMenu();

        // Add Action Listeners for Search Bar
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Search for products...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search for products...");
                    searchField.setForeground(Color.GRAY);
                }
            }
        });

        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    searchButton.doClick();
                }
            }
        });

        searchField.addKeyListener(new KeyAdapter() {
            private int selectedIndex = -1;

            @Override
            public void keyPressed(KeyEvent e) {
                if (!suggestionPopup.isVisible() || suggestionItems.isEmpty()) {
                    selectedIndex = -1; // Reset if popup is not visible
                    return;
                }

                int keyCode = e.getKeyCode();
                if (keyCode == KeyEvent.VK_DOWN) {
                    selectedIndex = (selectedIndex + 1) % suggestionItems.size();
                    highlightSuggestion(selectedIndex);
                    e.consume();
                } else if (keyCode == KeyEvent.VK_UP) {
                    selectedIndex = (selectedIndex - 1 + suggestionItems.size()) % suggestionItems.size();
                    highlightSuggestion(selectedIndex);
                    e.consume();
                } else if (keyCode == KeyEvent.VK_ENTER && selectedIndex >= 0 && selectedIndex < suggestionItems.size()) {
                    suggestionItems.get(selectedIndex).doClick();
                    selectedIndex = -1; // Reset after selection
                    e.consume();
                } else if (keyCode == KeyEvent.VK_ESCAPE) {
                    suggestionPopup.setVisible(false);
                    selectedIndex = -1; // Reset
                }
            }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateSuggestions();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateSuggestions();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // Plain text components do not fire this
            }
        });

        topPanel.add(welcomePanel, BorderLayout.NORTH);
        gradientBackground.add(topPanel, BorderLayout.NORTH);

        // Product Grid Panel with improved card design
        JPanel productGridPanel = new JPanel(new GridLayout(0, 5, 12, 15));
        productGridPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 30));
        productGridPanel.setOpaque(false);

        for (Map.Entry<String, Double> entry : productPrices.entrySet()) {
            String productName = entry.getKey();
            double price = entry.getValue();
            int stock = productStocks.get(productName);

            RoundedPanel card = new RoundedPanel(20); // Use the new RoundedPanel with a 20px radius
            card.setPreferredSize(new Dimension(180, 380)); // Pinalaki ang taas ng card
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            
            card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15)); // Binawasan ang padding
            productCards.put(productName.toLowerCase(), card);

            card.setBackground(Color.WHITE); // The RoundedPanel will use this color

            // Product image placeholder
            ImageIcon originalIcon = new ImageIcon(createProductImage(productName));
            Image scaledImage = originalIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
            imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            JLabel title = new JLabel(productName);
            // Make product name and image clickable
            imageLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            title.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));


            title.setFont(new Font("Segoe UI", Font.BOLD, 14));
            title.setForeground(Color.BLACK);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            Dimension titleSize = new Dimension(140, 40);
            title.setPreferredSize(titleSize);

            JLabel priceLabel = new JLabel("₱ " + formatCurrency(price));
            priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            priceLabel.setForeground(new Color(230, 81, 0)); // Softer orange
            priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            // --- Reviews and Stars ---
            JPanel reviewPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 0));
            reviewPanel.setName("reviewPanel"); // Name the panel for easy lookup
            reviewPanel.setOpaque(false);
            List<Review> reviews = productReviews.getOrDefault(productName, new ArrayList<>());
            double averageRating = reviews.stream().mapToInt(Review::getStars).average().orElse(0.0);

            JLabel starLabel = new JLabel();
            starLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 16));
            starLabel.setForeground(new Color(255, 193, 7)); // Gold color
            starLabel.setText(getStarString(averageRating));

            JLabel reviewCountLabel = new JLabel(String.format("(%d)", reviews.size()));
            reviewCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            reviewCountLabel.setForeground(Color.GRAY);
            reviewCountLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            reviewCountLabel.setBorder(BorderFactory.createEmptyBorder(0, 3, 0, 0));

            // --- Open Reviews Dialog on click ---
            reviewCountLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    // Pass the labels that need updating to the listener
                    ReviewsDialog reviewDialog = new ReviewsDialog(EcommerceSystem.this, productName, productReviews);
                    reviewDialog.setRatingUpdateListener((name, avg, updatedReviews) -> {
                        int reviewCount = updatedReviews.getOrDefault(name, Collections.emptyList()).size();
                        refreshProductRating(name, avg, reviewCount, starLabel, reviewCountLabel);
                        saveReviews(); // Persist the new review
                    });
                    reviewDialog.setVisible(true);
                }
            });

            // Add listener to open details dialog
            MouseAdapter detailsListener = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    showProductDetailsDialog(productName);
                }
            };
            imageLabel.addMouseListener(detailsListener);
            title.addMouseListener(detailsListener);


            reviewPanel.add(starLabel);
            reviewPanel.add(reviewCountLabel);

            // Add stock label
            JLabel stockLabel = new JLabel("Stock: " + stock);
            stockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            stockLabel.setForeground(stock > 0 ? new Color(76, 175, 80) : new Color(244, 67, 54)); // Forest green and coral red
            stockLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            // --- Add Location ---
            String location = productLocations.get(productName);
            JLabel locationLabel = new JLabel("📍 " + location);
            locationLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 10));
            locationLabel.setForeground(Color.GRAY);
            locationLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            // Tooltip to show full address on hover
            locationLabel.setToolTipText(location);

            JPanel qtyPanel = new JPanel();
            qtyPanel.setOpaque(false);
            
            JButton minusBtn = new ModernButton("➖", new Color(255, 102, 102));
            minusBtn.setPreferredSize(new Dimension(30, 30));
            minusBtn.setForeground(Color.BLACK); // Black symbol
            minusBtn.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 16));

            JLabel qtyLbl = new JLabel("1");
            qtyLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));

            JButton plusBtn = new ModernButton("➕", new Color(102, 255, 102));
            plusBtn.setPreferredSize(new Dimension(30, 30));
            plusBtn.setForeground(Color.BLACK);
            plusBtn.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 16));
            
            qtyPanel.add(minusBtn);
            qtyPanel.add(qtyLbl);
            qtyPanel.add(plusBtn);

            JButton addCartBtn = new ModernButton("🛒 Add to Cart", new Color(76, 175, 80));
            Dimension buttonSize = new Dimension(120, 30);
            addCartBtn.setPreferredSize(buttonSize);
            addCartBtn.setMaximumSize(buttonSize);
            addCartBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            addCartBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));

            JButton buyNowBtn = new ModernButton("⚡ Buy Now", new Color(255, 152, 0)); // Orange color
            buyNowBtn.setPreferredSize(new Dimension(110, 30));
            buyNowBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            buyNowBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

            final int[] qty = {1};
            buyNowBtn.addActionListener(e -> {
                int quantityToBuy = qty[0];
                if (quantityToBuy > stock) {
                    JOptionPane.showMessageDialog(this,
                        "Cannot buy more than available stock!",
                        "Stock Limit", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Create a list containing only the current item for checkout
                List<Object[]> itemsToCheckout = new ArrayList<>();
                itemsToCheckout.add(new Object[]{
                    true, // isSelected
                    productName,
                    quantityToBuy,
                    "₱ " + formatCurrency(price * quantityToBuy)
                });
                performCheckout(itemsToCheckout);
            });
            
            if (!hasAddress) {
                addCartBtn.setEnabled(false);
                addCartBtn.setBackground(Color.GRAY);
                addCartBtn.setToolTipText("Please add a delivery address in your profile.");
            }
            addCartBtn.addMouseListener(new java.awt.event.MouseAdapter() {
                });
            buyNowBtn.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    if (!hasAddress) {
                        JOptionPane.showMessageDialog(null,
                            "Please add a delivery address in your profile.",
                            "Missing Address",
                            JOptionPane.WARNING_MESSAGE);
                    }
                }
            });
            
            
            // Disable buttons if no stock
            if (stock <= 0) {
                addCartBtn.setEnabled(false);
                addCartBtn.setBackground(Color.GRAY);
                minusBtn.setEnabled(false);
                plusBtn.setEnabled(false);
                 buyNowBtn.setEnabled(false);
                buyNowBtn.setBackground(Color.GRAY);
            }

           
            plusBtn.addActionListener(e -> {
                if (qty[0] < stock) {
                    qty[0]++;
                    qtyLbl.setText(String.valueOf(qty[0]));
                }
            });
            
            minusBtn.addActionListener(e -> {
                if (qty[0] > 1) {
                    qty[0]--;
                    qtyLbl.setText(String.valueOf(qty[0]));
                }
            });

            addCartBtn.addActionListener(e -> {
                int quantityToAdd = qty[0];
                
                // Check if product already exists in cart
                boolean productExists = false;
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    String cartProduct = (String) tableModel.getValueAt(i, 2); // Product name is at column 2
                    if (cartProduct.equals(productName)) {
                        int currentQty = (int) tableModel.getValueAt(i, 3); // Quantity is at column 3
                        int newQty = currentQty + quantityToAdd;
                        
                        if (newQty <= stock) {
                            tableModel.setValueAt(newQty, i, 3); // Update quantity
                            tableModel.setValueAt("₱ " + formatCurrency(newQty * productPrices.get(productName)), i, 4); // Update price
                             productExists = true;
                        } else {
                            JOptionPane.showMessageDialog(this, 
                                "Cannot add more than available stock!\nAvailable: " + stock + 
                                "\nAlready in cart: " + currentQty, 
                                "Stock Limit", JOptionPane.WARNING_MESSAGE);
                            return;
                        } 
                        break;
                    }
                }
                
                if (!productExists) {
                    if (quantityToAdd <= stock) {
                        // Add item to cart, unselected by default
                        Image originalImage = createProductImage(productName);
                        ImageIcon cartIcon = new ImageIcon(originalImage.getScaledInstance(40, 40, Image.SCALE_SMOOTH));
                        tableModel.addRow(new Object[]{false, cartIcon, productName, quantityToAdd, "₱ " + formatCurrency(price * quantityToAdd)});

                    } else {
                        JOptionPane.showMessageDialog(this, 
                            "Cannot add more than available stock!", 
                            "Stock Limit", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
                
                // Update stock
                productStocks.put(productName, productStocks.get(productName) - quantityToAdd);
                stockLabel.setText("Stock: " + (stock - quantityToAdd));
                stockLabel.setForeground((stock - quantityToAdd) > 0 ? new Color(0, 100, 0) : Color.RED);
                
                // Disable buttons if no stock left
                if (stock - quantityToAdd <= 0) {
                    addCartBtn.setEnabled(false);
                    addCartBtn.setBackground(Color.GRAY);
                    minusBtn.setEnabled(false);
                    plusBtn.setEnabled(false);
                    buyNowBtn.setEnabled(false);
                    buyNowBtn.setBackground(Color.GRAY);
                }
                
                refreshUI();

                // Update the cart icon badge
                updateCartBadge();
            });

            card.add(imageLabel);
            card.add(Box.createVerticalStrut(10));
            card.add(title);
            card.add(Box.createVerticalStrut(5));
            card.add(priceLabel);
            card.add(Box.createVerticalStrut(2));
            card.add(reviewPanel);
            card.add(Box.createVerticalStrut(5));
            card.add(stockLabel);
            card.add(Box.createVerticalStrut(5));
            card.add(locationLabel);

            
            JPanel buttonContainer = new JPanel();
            buttonContainer.setLayout(new BoxLayout(buttonContainer, BoxLayout.Y_AXIS));
            buttonContainer.setOpaque(false);
            buttonContainer.add(qtyPanel);
            buttonContainer.add(addCartBtn);


            JPanel actionButtonsPanel = new JPanel();
            actionButtonsPanel.setOpaque(false);
            actionButtonsPanel.add(addCartBtn);
            actionButtonsPanel.add(buyNowBtn);
            
            actionButtonsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
            buttonContainer.add(actionButtonsPanel);
            card.add(buttonContainer);

            productGridPanel.add(card);
        }
        
        // Floating NavBar with modern design
        floatingNavBar = new JPanel();
        floatingNavBar.setLayout(new BorderLayout(10, 0));
        floatingNavBar.setOpaque(false);
        floatingNavBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200, 100)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Helper method to create vertical icon-text buttons
        // The old helper method is no longer needed.

        // Create all navigation buttons using the new RoundedIconButton class
        JButton historyBtn = new RoundedIconButton("📜", "History");
        JButton trackBtn = new RoundedIconButton("🚚", "Track");
        viewCartBtn = new GradientCartButton("🛒", "", this); // Use the new gradient button
        JButton orderInfoBtn = new RoundedIconButton("📦", "Order Info");
        JButton profileBtn = new RoundedIconButton("👤", "Profile"); // Profile button
        
        JPanel leftNavPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftNavPanel.setOpaque(false);
        leftNavPanel.add(historyBtn);
        leftNavPanel.add(trackBtn);
        leftNavPanel.add(orderInfoBtn);

        JPanel rightNavPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightNavPanel.setOpaque(false);
        rightNavPanel.add(profileBtn);
        rightNavPanel.add(viewCartBtn);

        floatingNavBar.add(leftNavPanel, BorderLayout.CENTER);
        floatingNavBar.add(rightNavPanel, BorderLayout.EAST);

        // Add action listeners for new buttons
        searchButton.addActionListener(e -> {
            String searchText = searchField.getText().trim().toLowerCase();
            // Don't filter if the text is the placeholder
            if (searchText.equals("search for products...")) {
                searchText = "";
            }
            final String keyword = searchText;

            productGridPanel.removeAll();

            // Sort product names to ensure consistent order
            List<String> sortedProductNames = new ArrayList<>(productCards.keySet());
            Collections.sort(sortedProductNames);
            for (String productName : sortedProductNames) {
                JPanel card = productCards.get(productName);
                if (productName.contains(keyword)) {
                    productGridPanel.add(card);
                }
            }

            productGridPanel.revalidate();
            productGridPanel.repaint();
        });

        historyBtn.addActionListener(eh -> {
            if (orderHistory.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No orders placed yet.");
                return;
            }

            JDialog dialog = new JDialog(this, "📜 Order History", true);
            dialog.setSize(650, 500);
            dialog.setSize(1000, 700);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout());

            JPanel gridPanel = new JPanel(new GridLayout(0, 1, 10, 10));
            gridPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            gridPanel.setOpaque(false);

            for (String entry : orderHistory) {
                JPanel card = new JPanel(); // Use BoxLayout to stack components vertically
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
                card.setBackground(new Color(255, 255, 255, 150));
                card.setOpaque(true);

                // Process each line of the order entry
                String[] lines = entry.split("\n");
                for (String line : lines) {
                    JPanel linePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
                    linePanel.setOpaque(false);

                    if (line.contains(" x") && line.contains(" = ₱ ")) {
                        String productName = line.substring(0, line.indexOf(" x")).trim();
                        Image img = createProductImage(productName);
                        if (img != null) {
                            linePanel.add(new JLabel(new ImageIcon(img.getScaledInstance(30, 30, Image.SCALE_SMOOTH))));
                        }
                    } else {
                        // Add a spacer to align non-product lines with product lines that have images
                        linePanel.add(Box.createHorizontalStrut(35));
                    }
                    linePanel.add(new JLabel(line));
                    card.add(linePanel);
                }
                gridPanel.add(card);
            }

            JScrollPane scrollPane = new JScrollPane(gridPanel);
            scrollPane.setOpaque(false);
            scrollPane.getViewport().setOpaque(false);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            dialog.add(scrollPane, BorderLayout.CENTER);
            dialog.setVisible(true);
        });

        trackBtn.addActionListener(eh -> {
            if (orderHistory.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No orders to track.");
                return;
            }
            JDialog dialog = new JDialog(this, "🚚 Tracking Info", true);
            dialog.setSize(650, 500);
            dialog.setSize(1000, 700);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout());

            JPanel gridPanel = new JPanel(new GridLayout(0, 1, 10, 10));
            gridPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            gridPanel.setOpaque(false);

            for (String entry : orderHistory) {
                String arrivalTime = extractField(entry, "ARRIVAL:");
                String receiptData = entry.contains("Receipt") ? entry.substring(entry.indexOf("Receipt")) : "";
                String status = extractField(entry, "STATUS:");

                JPanel card = new JPanel();
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
                card.setBackground(new Color(255, 255, 255, 150));
                card.setOpaque(true);

                // --- Add Order ID ---
                String orderId = extractField(entry, "Order ID: #");
                if (!orderId.isEmpty()) {
                    JLabel orderIdLabel = new JLabel("Order ID: #" + orderId);
                    orderIdLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    card.add(orderIdLabel);
                }

                // Add status and arrival time first
                // --- Determine and display status based on arrival time ---
                String currentStatus = "🚚 In Transit";
                Color statusColor = new Color(25, 118, 210); // Blue for in transit
                try {
                    java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                    LocalDateTime arrivalDateTime = LocalDateTime.parse(arrivalTime.trim(), formatter);
                    if (LocalDateTime.now(ZoneId.of("Asia/Manila")).isAfter(arrivalDateTime)) {
                        currentStatus = "✅ Delivered";
                        statusColor = new Color(76, 175, 80); // Green for delivered
                    }
                } catch (Exception e) {
                    // If parsing fails, just keep the default status
                }
                JLabel statusLabel = new JLabel("Status: " + currentStatus);
                statusLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));
                statusLabel.setForeground(statusColor);
                card.add(statusLabel);

                JLabel arrivalLabel = new JLabel("🚚 Arrival Time: " + arrivalTime);
                arrivalLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));
                card.add(arrivalLabel);
                card.add(Box.createVerticalStrut(5));

                // --- Add Seller Name ---
                // Find the first product to determine the seller. This is a simplification.
                String firstProductName = "";
                for (String line : receiptData.split("\n")) {
                    if (line.contains(" x") && line.contains(" = ₱ ")) {
                        firstProductName = line.substring(0, line.indexOf(" x")).trim();
                        break;
                    }
                }
                if (!firstProductName.isEmpty()) {
                    JLabel sellerLabel = new JLabel("Sold by: " + getSellerForProduct(firstProductName));
                    sellerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    card.add(sellerLabel);
                }

                // --- Add View on Map Button ---
                String productLocation = productLocations.get(firstProductName);

                if (productLocation != null && !productLocation.isEmpty()) {
                    card.add(Box.createVerticalStrut(5));
                    card.add(MapLoader.createMapPanel(productLocation));
                }

                JLabel productsOrderedLabel = new JLabel("🛒 Products Ordered:");
                productsOrderedLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 14));
                card.add(productsOrderedLabel);
                card.add(Box.createVerticalStrut(5));

                // Process each product line
                for (String line : receiptData.split("\n")) {
                    if (line.contains(" x") && line.contains(" = ₱ ")) {
                        JPanel linePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
                        linePanel.setOpaque(false);

                        String productName = line.substring(0, line.indexOf(" x")).trim();

                        // --- Product Image Preview ---
                        Image img = createProductImage(productName);
                        if (img != null) {
                            linePanel.add(new JLabel(new ImageIcon(img.getScaledInstance(40, 40, Image.SCALE_SMOOTH))));
                        }

                        JLabel productLineLabel = new JLabel("• " + line.trim());
                        productLineLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                        linePanel.add(productLineLabel);

                        // --- Return Item Button (only if delivered) ---
                        if (currentStatus.equals("✅ Delivered")) {
                            JButton returnBtn = new JButton("↩️ Return Item");
                            returnBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
                            returnBtn.addActionListener(e -> {
                                int confirm = JOptionPane.showConfirmDialog(
                                        dialog,
                                        "Are you sure you want to return \"" + productName + "\"?",
                                        "Confirm Return",
                                        JOptionPane.YES_NO_OPTION
                                );
                                if (confirm == JOptionPane.YES_OPTION) {
                                    JOptionPane.showMessageDialog(dialog,
                                            "Return request for \"" + productName + "\" has been processed.",
                                            "Return Successful",
                                            JOptionPane.INFORMATION_MESSAGE);

                                    int newStock = productStocks.getOrDefault(productName, 0) + 1;
                                    productStocks.put(productName, newStock);
                                    updateProductStocks();
                                }
                            });
                            linePanel.add(returnBtn);
                        }

                        // --- Rate Item Button (with upload + video + photo) ---
                        boolean canReview = canReviewProduct(productName);
                        JButton rateBtn = new JButton("⭐ Rate Item");
                        rateBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
                        rateBtn.setEnabled(canReview);
                        if (!canReview) {
                            rateBtn.setToolTipText("You can rate this item after it arrives.");
                        }

                        rateBtn.addActionListener(rateEvent -> {
                            JDialog reviewDialog = new JDialog(EcommerceSystem.this, "Reviews for " + productName, true);
                            reviewDialog.setSize(500, 600);
                            reviewDialog.setLocationRelativeTo(dialog);
                            reviewDialog.setLayout(new BorderLayout());

                            JPanel contentPanel = new JPanel();
                            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
                            contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
                            contentPanel.setBackground(Color.WHITE);

                            // ================= Existing Reviews Section =================
                            JLabel allReviewsLabel = new JLabel("Customer Reviews:");
                            allReviewsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                            contentPanel.add(allReviewsLabel);
                            contentPanel.add(Box.createVerticalStrut(10));

                            List<Review> reviews = productReviews.getOrDefault(productName, new ArrayList<>());

                            if (reviews.isEmpty()) {
                                JLabel noReviewsLabel = new JLabel("No reviews yet for this product.");
                                noReviewsLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                                contentPanel.add(noReviewsLabel);
                            } else {
                                for (Review r : reviews) {
                                    JPanel reviewPanel = new JPanel(new BorderLayout());
                                    reviewPanel.setBackground(new Color(250, 250, 250));
                                    reviewPanel.setBorder(BorderFactory.createCompoundBorder(
                                            BorderFactory.createLineBorder(new Color(230, 230, 230)),
                                            BorderFactory.createEmptyBorder(10, 10, 10, 10)
                                    ));

                                    // Reviewer name
                                    JLabel nameLabel = new JLabel(r.getReviewerName());
                                    nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
                                    reviewPanel.add(nameLabel, BorderLayout.NORTH);

                                    // Star rating
                                    JPanel starPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
                                    starPanel.setOpaque(false);
                                    for (int i = 0; i < 5; i++) { // Use getStars()
                                        JLabel star = new JLabel(i < r.getStars() ? "★" : "☆");
                                        star.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 16));
                                        star.setForeground(i < r.getStars() ? new Color(255, 193, 7) : Color.LIGHT_GRAY);
                                        starPanel.add(star);
                                    }

                                    // Review text (Use getComment())
                                    JTextArea textArea = new JTextArea(r.getComment());
                                    textArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                                    textArea.setEditable(false);
                                    textArea.setLineWrap(true);
                                    textArea.setWrapStyleWord(true);
                                    textArea.setOpaque(false);

                                    JPanel textPanel = new JPanel(new BorderLayout());
                                    textPanel.setOpaque(false);
                                    textPanel.add(starPanel, BorderLayout.NORTH);
                                    textPanel.add(textArea, BorderLayout.CENTER);

                                    reviewPanel.add(textPanel, BorderLayout.CENTER);

                                    // Optional: show photo
                                    if (r.getPhotoData() != null) {
                                        try {
                                            ImageIcon imgIcon = new ImageIcon(r.getPhotoData());
                                            Image scaled = imgIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                                            JLabel photoLabel = new JLabel(new ImageIcon(scaled));
                                            photoLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
                                            reviewPanel.add(photoLabel, BorderLayout.EAST);
                                        } catch (Exception ignored) {}
                                    }

                                    // Optional: show video play button
                                    if (r.getVideoData() != null) {
                                        JButton playVideoBtn = new JButton("▶️ Play Video");
                                        playVideoBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
                                        playVideoBtn.addActionListener(e -> {
                                            try {
                                                File tempFile = File.createTempFile("review-video-", "." +
                                                        r.getVideoFileName().substring(r.getVideoFileName().lastIndexOf('.') + 1));
                                                tempFile.deleteOnExit();
                                                try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                                                    fos.write(r.getVideoData());
                                                }
                                                Desktop.getDesktop().open(tempFile);
                                            } catch (IOException ex) {
                                                JOptionPane.showMessageDialog(reviewDialog, "Could not play video.",
                                                        "Playback Error", JOptionPane.ERROR_MESSAGE);
                                            }
                                        });
                                        reviewPanel.add(playVideoBtn, BorderLayout.SOUTH);
                                    }

                                    contentPanel.add(reviewPanel);
                                    contentPanel.add(Box.createVerticalStrut(10));
                                }
                            }

                            contentPanel.add(Box.createVerticalStrut(15));
                            JSeparator separator = new JSeparator();
                            contentPanel.add(separator);
                            contentPanel.add(Box.createVerticalStrut(15));

                            // ================= Add New Review Section =================
                            JLabel yourReviewLabel = new JLabel("Add Your Review:");
                            yourReviewLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                            contentPanel.add(yourReviewLabel);
                            contentPanel.add(Box.createVerticalStrut(5));

                            // Clickable star rating
                            JPanel starPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                            starPanel.setOpaque(false);
                            contentPanel.add(starPanel);

                            final JLabel[] starLabels = new JLabel[5];
                            final int[] currentRating = {0};

                            for (int i = 0; i < 5; i++) {
                                JLabel star = new JLabel("☆");
                                star.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 30));
                                star.setForeground(Color.GRAY);
                                int starIndex = i;

                                star.addMouseListener(new java.awt.event.MouseAdapter() {
                                    @Override
                                    public void mouseClicked(java.awt.event.MouseEvent e) {
                                        currentRating[0] = starIndex + 1;
                                        updateStars();
                                    }

                                    @Override
                                    public void mouseEntered(java.awt.event.MouseEvent e) {
                                        highlightStars(starIndex + 1);
                                    }

                                    @Override
                                    public void mouseExited(java.awt.event.MouseEvent e) {
                                        updateStars();
                                    }

                                    private void highlightStars(int count) {
                                        for (int j = 0; j < 5; j++) {
                                            starLabels[j].setText(j < count ? "★" : "☆");
                                            starLabels[j].setForeground(j < count ? Color.ORANGE : Color.GRAY);
                                        }
                                    }

                                    private void updateStars() {
                                        for (int j = 0; j < 5; j++) {
                                            starLabels[j].setText(j < currentRating[0] ? "★" : "☆");
                                            starLabels[j].setForeground(j < currentRating[0] ? Color.ORANGE : Color.GRAY);
                                        }
                                    }
                                });

                                starLabels[i] = star;
                                starPanel.add(star);
                            }

                            // --- Review text area ---
                            JTextArea reviewText = new JTextArea(5, 30);
                            reviewText.setLineWrap(true);
                            reviewText.setWrapStyleWord(true);
                            reviewText.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                            contentPanel.add(new JScrollPane(reviewText));

                            // Upload buttons
                            JPanel uploadPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                            JButton uploadPhotoBtn = new JButton("📷 Upload Photo");
                            JButton uploadVideoBtn = new JButton("📹 Upload Video");
                            uploadPanel.add(uploadPhotoBtn);
                            uploadPanel.add(uploadVideoBtn);
                            contentPanel.add(uploadPanel);

                            final byte[][] photoData = new byte[1][];
                            final String[] photoFileName = new String[1];
                            final byte[][] videoData = new byte[1][];
                            final String[] videoFileName = new String[1];

                            uploadPhotoBtn.addActionListener(e -> {
                                JFileChooser chooser = new JFileChooser();
                                chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Images", "jpg", "jpeg", "png"));
                                if (chooser.showOpenDialog(reviewDialog) == JFileChooser.APPROVE_OPTION) {
                                    File file = chooser.getSelectedFile();
                                    try {
                                        photoData[0] = java.nio.file.Files.readAllBytes(file.toPath());
                                        photoFileName[0] = file.getName();
                                        JOptionPane.showMessageDialog(reviewDialog, "Photo uploaded successfully!");
                                    } catch (IOException ex) {
                                        JOptionPane.showMessageDialog(reviewDialog, "Failed to upload photo.");
                                    }
                                }
                            });

                            uploadVideoBtn.addActionListener(e -> {
                                JFileChooser chooser = new JFileChooser();
                                chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Videos", "mp4", "mov", "avi"));
                                if (chooser.showOpenDialog(reviewDialog) == JFileChooser.APPROVE_OPTION) {
                                    File file = chooser.getSelectedFile();
                                    try {
                                        videoData[0] = java.nio.file.Files.readAllBytes(file.toPath());
                                        videoFileName[0] = file.getName();
                                        JOptionPane.showMessageDialog(reviewDialog, "Video uploaded successfully!");
                                    } catch (IOException ex) {
                                        JOptionPane.showMessageDialog(reviewDialog, "Failed to upload video.");
                                    }
                                }
                            });

                            // --- Submit Button ---
                            JButton submitBtn = new JButton("💾 Submit Review");
                            submitBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
                            submitBtn.addActionListener(e -> {
                                int rating = currentRating[0];
                                String text = reviewText.getText().trim();

                                if (rating == 0 || text.isEmpty()) {
                                    JOptionPane.showMessageDialog(reviewDialog,
                                            "Please select a rating and enter your review.",
                                            "Incomplete Review", JOptionPane.WARNING_MESSAGE);
                                    return;
                                }

                                // Corrected constructor arguments
                                Review newReview = new Review(customerName, rating, text);
                                if (photoData[0] != null) {
                                    newReview.setPhotoData(photoData[0]);
                                    newReview.setPhotoFileName(photoFileName[0]);
                                }
                                if (videoData[0] != null) {
                                    newReview.setVideoData(videoData[0]);
                                    newReview.setVideoFileName(videoFileName[0]);
                                }

                                reviews.add(newReview);
                                productReviews.put(productName, reviews);
                                saveReviews();

                                JOptionPane.showMessageDialog(reviewDialog, "Thank you for your review!",
                                        "Review Saved", JOptionPane.INFORMATION_MESSAGE);

                                saveReviews(); // Persist the new review
                                reviewDialog.dispose();

                                // --- Refresh the product card on the main screen ---
                                double newAverage = reviews.stream().mapToInt(Review::getStars).average().orElse(0.0);
                                int newReviewCount = reviews.size();

                                JPanel cardToUpdate = productCards.get(productName.toLowerCase());
                                if (cardToUpdate != null) {
                                    for (Component comp : cardToUpdate.getComponents()) {
                                        if (comp instanceof JPanel && "reviewPanel".equals(comp.getName())) {
                                            refreshProductRating(productName, newAverage, newReviewCount, (JLabel)((JPanel)comp).getComponent(0), (JLabel)((JPanel)comp).getComponent(1));
                                        }
                                    }
                                }
                            });

                            contentPanel.add(Box.createVerticalStrut(10));
                            contentPanel.add(submitBtn);

                            reviewDialog.add(new JScrollPane(contentPanel), BorderLayout.CENTER);
                            JScrollPane scrollPane = new JScrollPane(contentPanel);
                            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
                            reviewDialog.add(scrollPane, BorderLayout.CENTER);
                            reviewDialog.setVisible(true);
                        });

                        linePanel.add(rateBtn);
                        card.add(linePanel);
                    }
                }
                gridPanel.add(card);
            }

            JScrollPane scrollPane = new JScrollPane(gridPanel);
            scrollPane.setOpaque(false);
            scrollPane.getViewport().setOpaque(false);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            dialog.add(scrollPane, BorderLayout.CENTER);
            dialog.setVisible(true);
        });

        viewCartBtn.addActionListener(e -> {
            new CartDialog(this, tableModel, productPrices, productStocks, this::updateProductStocks, this::updateCartBadge);
        });

        orderInfoBtn.addActionListener(e -> showOrderInfoDialog());

        profileBtn.addActionListener(e -> {
            saveCart();
            this.setVisible(false); // Hide the main window instead of closing it
            new ProfileScreen(customerName); // Open the profile screen, passing a reference to this frame
        });
            
            // Main content panel with scroll
            this.productScrollPane = new JScrollPane(productGridPanel);
        this.productScrollPane.setOpaque(false);
        this.productScrollPane.getViewport().setOpaque(false);
        this.productScrollPane.setBorder(BorderFactory.createEmptyBorder());
        this.productScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        this.productScrollPane.getVerticalScrollBar().setUnitIncrement(16); // Increase scroll speed

        // Combine the floatingNavBar + productScrollPane
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setOpaque(false);
        topContainer.add(floatingNavBar, BorderLayout.NORTH); // Nav buttons at the top
        topContainer.add(searchPanel, BorderLayout.CENTER); // Search bar below nav
        topContainer.add(this.productScrollPane, BorderLayout.CENTER);
        gradientBackground.add(topContainer, BorderLayout.CENTER);

        // Table: Cart Display with modern styling
        tableModel = new DefaultTableModel(new Object[]{"Select", "Image", "Product", "Qty", "Price"}, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0: return Boolean.class; // Checkbox
                    case 1: return ImageIcon.class; // Image
                    case 2: return Integer.class; // Qty
                    default: return String.class;
                }
            }
            @Override
            public boolean isCellEditable(int row, int column) { 
                return column == 0 || column == 3; // Checkbox and Qty are editable
            }
        };

        // Load the user's cart from file
        loadCart();

        // Apply initial theme
        applyTheme();
        setVisible(true);

        // Re-arrange components in topContainer
        JPanel centerContent = new JPanel(new BorderLayout());
        centerContent.setOpaque(false);
        centerContent.add(searchPanel, BorderLayout.NORTH);
        centerContent.add(this.productScrollPane, BorderLayout.CENTER);

        // Use a JLayeredPane to ensure the suggestion popup appears on top
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setLayout(new BorderLayout());
        layeredPane.add(centerContent, BorderLayout.CENTER, JLayeredPane.DEFAULT_LAYER);
        topContainer.add(layeredPane, BorderLayout.CENTER);
        }

    private int countUserReviews(String productName, String reviewerName) {
        List<Review> reviews = productReviews.get(productName);
        if (reviews == null) {
            return 0;
        }
        int count = 0;
        for (Review review : reviews) {
            if (review.getReviewerName().equals(reviewerName)) {
                count++;
            }
        }
        return count;
    }

    private int countDeliveredOrdersForProduct(String productName) {
        int count = 0;
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Manila"));

        for (String order : orderHistory) {
            if (order.contains(productName + " x")) {
                String arrivalTimeString = extractField(order, "ARRIVAL:");
                if (!arrivalTimeString.isEmpty()) {
                    try {
                        LocalDateTime arrivalTime = LocalDateTime.parse(arrivalTimeString.trim(), formatter);
                        if (now.isAfter(arrivalTime)) {
                            count++;
                        }
                    } catch (java.time.format.DateTimeParseException e) { /* ignore */ }
                }
            }
        }
        return count;
    }

    private void highlightSuggestion(int index) {
        for (int i = 0; i < suggestionItems.size(); i++) {
            suggestionItems.get(i).setBackground(i == index ? new Color(220, 235, 255) : UIManager.getColor("MenuItem.background"));
        }
    }

    private void updateSuggestions() {
        if (searchField == null || suggestionPopup == null || productPrices == null) return;

        String query = searchField.getText();
        if (query == null || query.equals("Search for products...") || query.trim().isEmpty()) {
            suggestionPopup.setVisible(false);
            suggestionPopup.removeAll();
            return;
        }

        query = query.trim().toLowerCase();

        final String finalQuery = query;
        SwingUtilities.invokeLater(() -> {
            suggestionPopup.removeAll();
            suggestionItems.clear();

            productPrices.keySet().stream()
                .filter(Objects::nonNull)
                .filter(p -> p.toLowerCase().contains(finalQuery))
                .limit(10)
                .forEachOrdered(productName -> {
                    JMenuItem item = new JMenuItem(productName);
                    item.setFocusable(false); // allows typing to continue
                    item.addActionListener(e -> {
                        searchField.setText(productName);
                        suggestionPopup.setVisible(false);
                        searchButton.doClick();
                    });
                    suggestionPopup.add(item);
                    suggestionItems.add(item);
                });

            if (suggestionPopup.getComponentCount() > 0) {
                suggestionPopup.show(searchField, 0, searchField.getHeight());
                searchField.requestFocusInWindow(); // keep focus in the text field
            } else {
                suggestionPopup.setVisible(false);
            }
        });
    }

    public void refreshProductRating(String productName, double avgRating, int reviewCount, JLabel starLabel, JLabel reviewCountLabel) {
        // This method now directly updates the specific labels on the product card.
        System.out.println("Updated " + productName + " rating: " + avgRating + " with " + reviewCount + " reviews.");
        starLabel.setText(getStarString(avgRating));
        reviewCountLabel.setText(String.format("(%d)", reviewCount));
        // No need to call refreshUI() anymore, which is more efficient.
    }

    void saveCart() {
        if (tableModel == null || customerName == null) return;

        // We need to create a serializable version of the cart data,
        // excluding the non-serializable ImageIcon.
        Vector<Vector> data = tableModel.getDataVector();
        Vector<Vector<Object>> serializableData = new Vector<>();
        for (Vector row : data) {
            Vector<Object> serializableRow = new Vector<>();
            serializableRow.add(row.get(0)); // Select (Boolean)
            // Skip the image at index 1
            serializableRow.add(row.get(2)); // Product (String) - Correct
            serializableRow.add(row.get(3)); // Qty (Integer) - Correct
            serializableRow.add(row.get(4)); // Price (String)
            serializableData.add(serializableRow);
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(customerName + "_cart.dat"))) {
            oos.writeObject(serializableData);
        } catch (IOException e) {
            System.err.println("Error saving cart for " + customerName);
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void loadCart() {
        if (tableModel == null || customerName == null) return;

        File cartFile = new File(customerName + "_cart.dat");
        if (cartFile.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(cartFile))) {
                Vector<Vector<Object>> data = (Vector<Vector<Object>>) ois.readObject();
                // Clear existing rows and add loaded ones
                tableModel.setRowCount(0);
                for (Vector<Object> row : data) {
                    String productName = (String) row.get(1);
                    Image originalImage = createProductImage(productName);
                    ImageIcon cartIcon = new ImageIcon(originalImage.getScaledInstance(40, 40, Image.SCALE_SMOOTH));

                    Vector<Object> newRow = new Vector<>(row);
                    newRow.add(1, cartIcon); // Insert the recreated ImageIcon
                    tableModel.addRow(newRow);
                }
                updateCartBadge(); // Update badge after loading
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error loading cart for " + customerName);
                e.printStackTrace();
            }
        }
    }
    private void updateCartBadge() {
        if (viewCartBtn != null && tableModel != null) {
            int totalItems = 0;
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                // Sum up the quantity from the 'Qty' column (index 2)
                totalItems += (int) tableModel.getValueAt(i, 3);
            }
            viewCartBtn.setItemCount(totalItems);
        }
    }


    private void saveOrderHistory() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(customerName + "_orders.dat"))) {
            oos.writeObject(orderHistory);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void loadOrderHistory() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(customerName + "_orders.dat"))) {
            orderHistory = (List<String>) ois.readObject();
            // Find the highest order number
            for (String order : orderHistory) {
                if (order.contains("Order ID: #")) {
                    int start = order.indexOf("Order ID: #") + 11;
                    int end = order.indexOf("\n", start);
                    String orderNumStr = order.substring(start, end).trim();
                    try {
                        int orderNum = Integer.parseInt(orderNumStr);
                        if (orderNum >= orderCounter) {
                            orderCounter = orderNum + 1;
                        }
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (FileNotFoundException e) {
            // No previous orders, start fresh
            orderHistory = new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private String getStarString(double averageRating) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            if (i <= averageRating) {
                sb.append("★"); // Full star
            } else {
                sb.append("☆"); // Empty star
            }
        }
        return sb.toString();
    }

    private void saveReviews() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("product_reviews.dat"))) {
            oos.writeObject(productReviews);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void loadReviews() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("product_reviews.dat"))) {
            productReviews = (Map<String, List<Review>>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            // File might not exist on first run, or is corrupted. Start fresh.
            productReviews = new HashMap<>();
        }
    }

    private boolean canReviewProduct(String productName) {
        int deliveredCount = countDeliveredOrdersForProduct(productName);
        int reviewCount = countUserReviews(productName, this.customerName);
        return deliveredCount > reviewCount;
    }

    private void updateProductStocks() {
        // Update all product cards with current stock levels
        Component[] components = gradientBackground.getComponents();
        for (Component comp : components) {
            if (comp instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) comp;
                Component view = scrollPane.getViewport().getView();
                if (view instanceof JPanel) {
                    JPanel productGrid = (JPanel) view;
                    for (Component card : productGrid.getComponents()) {
                        if (card instanceof JPanel) {
                            JPanel productCard = (JPanel) card;
                            for (Component inner : productCard.getComponents()) {
                                if (inner instanceof JLabel) {
                                    JLabel label = (JLabel) inner;
                                    if (label.getText().startsWith("Stock:")) {
                                        // Find which product this card represents
                                        String productName = "";
                                        for (Component c : productCard.getComponents()) {
                                            if (c instanceof JLabel) {
                                                JLabel titleLabel = (JLabel) c;
                                                if (productPrices.containsKey(titleLabel.getText())) {
                                                    productName = titleLabel.getText();
                                                    break;
                                                }
                                            }
                                        }
                                        
                                        if (!productName.isEmpty()) {
                                            int stock = productStocks.get(productName);
                                            label.setText("Stock: " + stock);
                                            label.setForeground(stock > 0 ? new Color(0, 100, 0) : Color.RED);
                                            
                                            // Find and update the add to cart button state
                                            for (Component btnComp : productCard.getComponents()) {
                                                if (btnComp instanceof JButton) {
                                                    JButton addBtn = (JButton) btnComp;
                                                    if (addBtn.getText().equals("Add to Cart")) {
                                                        addBtn.setEnabled(stock > 0);
                                                        addBtn.setBackground(stock > 0 ? new Color(76, 175, 80) : Color.GRAY);
                                                        
                                                        // Find quantity controls
                                                        for (Component qtyComp : productCard.getComponents()) {
                                                            if (qtyComp instanceof JPanel) {
                                                                JPanel qtyPanel = (JPanel) qtyComp;
                                                                for (Component qtyBtn : qtyPanel.getComponents()) {
                                                                    if (qtyBtn instanceof JButton) {
                                                                        qtyBtn.setEnabled(stock > 0);
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

   /**
 * @param productName
 * @return
 */
 private Image createProductImage(String productName) {
        // Handle the specific headphone icon from Base64

//---------------------------------------------Keyboard---------------------------------------------------------

        if ("Logitech MX Keys".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
                // Fall through to default image generation on error
            }
        }

        if ("Logitech G Pro Keyboard".equalsIgnoreCase(productName)) {
            try {
                String base64Image ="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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Razer Huntsman Keyboard Mini".equalsIgnoreCase(productName)) {
            try {
                String base64Image ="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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Corsair K70 Keyboard".equalsIgnoreCase(productName)) {
            try {
                String base64Image ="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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("SteelSeries Apex Pro Keyboard".equalsIgnoreCase(productName)) {
            try {
                String base64Image ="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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("HyperX Alloy Origins Keyboard".equalsIgnoreCase(productName)) {
            try {
                String base64Image ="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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();

            }
        }

        if ("Microsoft Surface Keyboard".equalsIgnoreCase(productName)) {
            try {
                String base64Image ="iVBORw0KGgoAAAANSUhEUgAAAIUAAABrCAYAAABZlEHOAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAAJcEhZcwAADsMAAA7DAcdvqGQAABIpSURBVHhe7dvnj5ZFFwZw/jU/qB+MHbFXRLFhb9iwAAr2hoJdsWDHDnYhscUWazTGGBITjUajmFjH/M7L2TzvzsMi7CILnJNM7jb3zNxzXec6Z+bZndLKykZZkaKssyJFWWdFirLOihRlnRUpyjorUpR1VqQo66xIUdZZkaKssyJFWWdFirLOihRlnRUpyjorUpR1VqQo66xIUdZZkaKssyJFWWdFirLOihRlnRUpyjorUpR1VqQo66xIUdZZkaKssyJFWWdFirLOihRlnRUpyjorUpR1VqQo62yzkuLvv/+OUrZ12WYhRZJh1apV7auvvhq5zlI2uW3CSfHHH3+0119/vZ1++unt5ptvbkuWLGmLFi1qixcvbjfccEMQ5c8//wxy/PXXXyPnZZPHJoQUqQDXXHNNgH/jjTcGAe6888520UUXtV133bWdcMIJI8+XLl0ax+uuu6698sor7ddff13XUtlksHGTAhnef//9dtxxxwURbrnllgD7pptuCuCR4eqrrw7VQJJDDz207b///u38889vV111VajIHXfcEXU9/+GHH9pvv/3WqQdVKftv7F+TItUgwSH7Tz/9dLv77rsDUCqAEJdddlnbY4892mmnndYWLlzYbr311qiDKAhw8cUXt/POO69df/317f77728zZ85sU6dObfPmzWunnnpqu/3229uDDz4YdZW33nor+hptOZ6yibd/TYpBYFasWNF22GGHdsYZZ4yECgDKH1wjwn777RcAU4PddtutHXPMMRFKPEcGpKAmSHL88cfHu/fdd1+bO3dukOrCCy9s06ZNi3vItmzZsiDfs88+u24U/1MPOYxjKcnE2QZJMeiRvB3gPPm2224LYAF18sknt5122ikU4JBDDgnQ1X3xxRcDePVOPPHE9sQTTwRRhJAjjzwy3pVfCC0PPfRQ1HV+8MEHR8jx/NFHH23Tp09vBx54YLxHnfT9zDPPjKjQt99+W8SYQBtKiiRBeuGCBQvajjvuGJ7rnOdeeeWVoRAJOk+XG1CGs88+u+28885BhMMPPzy8HUkcgUhVEAh5XJ9zzjlBqhkzZgRJtPPcc89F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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Apple Magic Keyboard".equalsIgnoreCase(productName)) {
            try {
                String base64Image ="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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Keychron K2 Wireless Keyboard".equalsIgnoreCase(productName)) {
            try {
                String base64Image ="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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Razer Pro Type Ultra Keyboard".equalsIgnoreCase(productName)) {
            try {
                String base64Image ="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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


//---------------------------------------------Mouse---------------------------------------------------------


         if ("Logitech MX Master 3S Mouse".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

         if ("HyperX Pulsefire Dart Mouse".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Razer Viper Ultimate Mouse".equalsIgnoreCase(productName)) {
            try {
                String base64Image ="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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Corsair Dark Core RGB Pro Mouse".equalsIgnoreCase(productName)) {
            try {
                String base64Image ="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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("ASUS ROG Keris Wireless Mouse".equalsIgnoreCase(productName)) {
            try {
                String base64Image ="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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

//---------------------------------------------USB Flashrive---------------------------------------------------------

         if ("Patriot 128GB Supersonic Rage USB Drive".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Verbatim 128GB PinStripe USB Drive".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("HP 128GB x796w USB Drive".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Lexar 128GB JumpDrive M400 USB 3.2 Gen 1 Flash Drive".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Corsair 128GB Flash Voyager USB Drive".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

//---------------------------------------------Monitor---------------------------------------------------------


        if ("Dell Ultrasharp U2721DE Monitor".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        if ("ASUS ProArt PA278QV Monitor".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("LG UltraGear 27GN950 Monitor".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "iVBORw0KGgoAAAANSUhEUgAAAH8AAAB8CAYAAABAKW+9AAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAAJcEhZcwAADsMAAA7DAcdvqGQAADkaSURBVHhe7X13nF3VdfV67b7e3/Q+Go1mRm3QIIQkhITovbniXnCJ7RTbwSZf7LjEsRNjx4lN3GLA2BhCjMGmmS6BQAIkAeoalem9vd7Lt/Z5eobkl9/3xyeNI+vNhqvX773nrL3XXvucc+/oCjQsWFma/sTjgpWhLYBfxrYAfhnbAvhlbAvgl7EtgF/GtgB+GdsC+GVsC+CXsS2AX8a2AH4Z2wL4ZWwL4JexLYBfxrYAfhnbAvhlbAvgl7EtgF/GtgB+GdsC+GVsC+CXsS2AX8Y2L0u3l3Uthc/nQy5XgE6nQyaTQSwWQTqd5Zbm8xgcDofacrkMxicnEPD5EQyGMTs7C73RAIPBoPaVzabVo/hpNps98Zwnrv7No8D35Rh6urEcD7o8G8UH7kNX0Bffo1kMWRhMBmQKGt/LIV/I8jd67kEPA7+Sk31zP2J6XQ6qV3RG9R31vZyOx0qr37ptLj7LA4Vc8XOejXRjMplWj3I+Yrk8P+ejZrX+l/YYjUZwd6o9BoMJJpOJp11AlidukN0iB4PehBx/XEjzFY9ptdjVPgq5OKZnJtS5nazNC/gGzY5AQzv00hJ5zYZIQ02aQT3qCYocNi3vseEuuxFf+to/IR6ewx133IEvfOXvceCNnbj9e7chkdVzX63s/Ayuv+xCXP6u9+DZX9+PjEmPng2b8Juf34nnn38eiUQKNS1L0VjvQceixZiZmMTw8DB83kp+loDRrCE2OYelVZrq/Gw2D6fHjUWtS5CKxbFqxXL84p671PndcNU1eOOVFzGXTuKb3/8+/uGzX8DoyJQC/w/dZdIhZ7QVAUyllYPHExG+5nP6azQaRd5kZtv1bLemfpLOJGHKZ2DM5GFzOtRvN5+7GtdecjkaqmqQ0HSwtTRhz49/il8//RDCsSj0Zu6DoOcLKXqCHmmLH9974kkYlFudnM0L+HqrF766Zu49rzpFx45WXstDySanrddMKOiK0aAvZFRHWCwW1NXVYfHixdixYwemp6dRVd+CZMGEpc0VuIbAHz14GPlkEFd96KO474e34+FHH2UjbHDWV2HD2Wvwib/4Mxw7cBi7X9uFz3z8ZuzYth0/+/e7kEnq0dHoRqU+iZfu/SXc7fVYff6VsNos2LjuIqxYuRS38rfhZJzOoeGD178Dj2x9El+6/Xb88K9uwSdv+xa2/uiX+N1zT5BwGOWFOAGwIk0nsERj6Gypx9DYOI4ODiKaJdsx6vN6nXLudCoFU4HvseF2swVrVp+Dt193LVrqG6FPxFSfvPLidux55nE60IzqqwwDJ5Rm/+WLAWTUS99lYKhsxFfv/S077TQFX6e5EGhqU/SV58kLAQi4cihFf/IeI5FhUXyPtCnUVsidcBa+L51mYOSYHR5kUgluUTpLHiajWaUUm82G/r5jQpBoXLyc3wUu27Ae/poavPHqLnz0Yx/CPT+/F0foCDqdCYwfVFujOPz7R+HQjHBU2nHeFe+G22HHOWs34Wv/9FUs8foQzubgpFMure1Af6gf73r/B9B8wQY2igeIpXDLh26Cg+DP8FwcqTBWVdcjp9nw2O7Xkc4zMrMJ5BjZbC3bplPtT6UyOHvdubhg/Qas6zkLdlJ2JpXEq7t24rEnH0ZwagSuTA7VZECrMQ+NzidONR1P0c8KiqmMZE8TmcFa04xP/PR+ns+Jzj4JmxfwjXY/nJV1pH1g+ugeOAI1BNHHBmdJBjGEJobV917dsw+XXn4dHYKdQdCDY8fgrmpGgZ05PXSAOqASc7OTuOCiq8RfMDU1hcmZaVRW1yGayhEPC+xer8qxiVAINnbSDVdtxte/9Hl2PnDldR+EPq9DdUUFrutuxTe+/Q3YYgnYyDCLVvdgcUsbAgEPrlp9Abznr8FV562Bz2jC2suuxQfOvgIzc/vQsHIJko8+D0utF8PJGA499Rg2EPA3eF6HJqewy+JAiglctEyGfJ8nO2cyKeXswniFrNB1Cpd/4NO48YKN+P0jv8XzW7dAl4jClM0we+RhNuigmfXw89FizEFjlMcZ2DqTESaDlQ6hKb1ipdM4WxtxwT/8TAXOydrJ7+F/MI1gyo71eXYAXSsluYs0aDHkFPBHj/az06txzoplyLITcuw4IwFknCAamWFfxSByptLt4GMeHXUVePGZRzAzfASLaxZDzwicOd6LJp8DR7Y8gakDr0HPfRza8RimmCpWrr8Ol139HqQTSXi9dngtcWw7dhh1Fh+GIjFUdS6FJmIzw3w9G8NP7vkZ5hKTuP0H/wKX041P/s3fYDg7iNTxQ2wMxVkNI92VRv35PWg+azO+1TeKexMmHHRWoEZzwElBp5GGrTxbcyENG89dNjvP3UHx6OPz3Xf8AH/7gXfi1V//B7yzE/BlIwiYs6hwmOCz6lGtmSkkNZ6rFT6LDYvtLvRobqwl8OvJgJcw9V1o0LDMUUXgucNTYPMCvo6eq89T9ZDGyXzkfEYpwTUyUgXg8zZtRIGeqzPqkYiEmb7yjGx+n4JGUsRlG9ep9k3N0DF4iltfelnR3M7dryEYGsChwy/jlR3b8MW//AyeePwxzI4dxdz0kDr2q3sPYbzvAPbs2q5o8r6f/wCHjxzBt79zG/J2O27/j1/hpps/jtvuvhsGRuhNzOVf+PTN+PKqTWhiqvrBPQ8CB/Yh/NpeNNitQH0d7CYv9vzkXvzyy9/G4/t2Qm/3IGAsEDQN0UwIyUic7WW6QgoGvm/WCDobYisk4dJLGqEzGDJ0CLKOloHVaiHQDvgIdkDLod6uYZE1h6UMmm6rEavpAGs0C86i83dVVqGpohLeRQ2wN9VAX0fwTxFs80L7VlcAFqdHAS7RatScSrEXqNgn+/ehsqkLB3bugL/Cg57V6zAyHVQ5f3rwIKz0bL87QKV+kLlfQ5ZO0cLfDg4dRxUVsY5uMU722Hj+Ndiy9Xc8hhwxA83TiHRwBO1rNiEyNYGx4/txwWU34Lnf/04qQrBowCZqg229e/k6gzRFwg/eeROuuuwCtFLtG6++FIN3/ByNPeuQ4bELBGDstSOYqanDsb178PYbLsQzDz0Jcw4YJY1vvOZGVL39XcDcHD777hvp8HTgXAo6OryBJSCSGRTIeEbmfmJKdtAUvVvTCbhNGhw2KwIWI2oNbrjpKB6rix5CZ+P3VMkHVkisjjLcn+2r/wdgn+bgIuwsC1VSO/lSb14i/2Of+DT8lZXoOqtb0f7M1CjGj72B8eMH+Kke4/2HMBeaJWZJsoEBcdb92YKoWj0+efOHMDLah1g8wdfyHjA8Oc7mZjE5NY0Qy0GxmZe3qn13dnRj1Vnr8dH3v59Eo8fhl7cw8o+zy4HGCh8f87j0nHW46Oxz0dq9FFufeQG/vGkTpPjqDthRxTy6d+9+9N//JCZ1ZB/mXFNtC44eGWDU5rGK5eVmqw3x4UGc/81v4Lxf/ALvuO8+VL3nncCOZ7Hji3+BzgoHzFY7o9rEvKyD2cQyUsvC79Gh0mVFq9eCdqcPHSzvLqcWupqi9Mq6Bqytb0c9HdpTzVKW2gVOJ/L8js7LwFlRhdymJbD903eRcy3h2fqVQxR13skDLzYvkX/Ll/8Rjz31BNq7OtBWXw8d6VUGdCxOO1oWsaGJ4sCNgGWymJFmeZWkPviLD38K0XiQnwjojIrqBoqpDFxTA4hVV2BqfAbt7Utw/Phx2PwedLUswRtvvMG0UUBHVxei7HwZoDmwfQccLi9uvukmjBztw8QRKv4KP3rOWoXqfBizvVN424Ye7Dx6DAFvNW5YuxbH+wbQesUVeOOhx5CjV2lMQcuWVAMru5AcH4NlWTvA8zn4iY9AizCi+Z1pCti9jM5wWkSdDNSwpMtlYSMDWLJxKvgonGYn6ow+VDmcDGpGrN2BtI7pzcRNsyJlZwns0WCsdkNf5UHOUwPT8o3IkxH0BQdZQHqiGBin2uYF/Mq6JtKskRRY9FMxOUyayldKOI/Hp8q12tpK5j+rcgyfy42f/egOuFwuMkGiOAomI1usw5N0DlbJah+S/GVUzUAlvOqsc9VoYUNDA+VCgfv14PGXX0CeJdL65cuVcJroH0IsTKfp7kEqNIclDX5cSEpuXNmAyJJ2VBnJPP3j0MIx6GaDGBgZxQxLy0Aqj72TE9hYU4EoS7sp0vVMyoAkK74MU1GK1G4ijUtqM5OapalOsr2kJa8uyjIwglYb83PAhxwjWspZ5dR+gu+2IO+zwFTnhaHeCeYBwGwkzdcQ6FX8Hun/j2DzAn51XTMirG1leFU6pyA5UExfHAY1Ub2KyWhYafjUSGVYkJEv1u9S9kl9LL+Vz6TTctmkem0kWJrGnOlgZOjMCFQGVJm1dOkSNZK3ZdersJM6l3atwJWbzseOJ55mqQSsWrwE1994Bbb/6ldoiobhcuhx8BjLyJ98E+k7fwOtKsBcP6BKL4QjzLEWhHMGGC88F9pPH8CO0ATPL0MhJ4pcHJvnVCrp6HhSl1jJZJ6An5RGZiPdRyj2DIsXwXbhpUADS1iWkTKcnJGuIIVrKvnQCpS39A01VF307z+KzQv4tQQ/ms6xocVd61nvlkxAzVPlSyOVODIwJgiqRLmFQkhMABcHEJZQ3cTHBMWTWGf7SvUbq9kEs9nMfkvj1i/diqd+/ywqqTO+9PdfQsBfC7emx9UbNuLg3tfRsaoHupm9cFatwFUuD8wEpY459mU6yppNFwNtLcixJDRQVQ88fj9ccdbgZjLSueci/vSLMO95FXE6RJLHl3N28bSybIfNU0nZEkfB54IpOAXdv92NnIw2EVgZ8c/T+envMtBZBFS2QoyPMrhFzaOTCqGCb9I7CwwIBXqpr0o0X5rPkNenlvrnBfx6lkxhUq/sWkCVkk9MJlMEaC1vQJalj3SOvFafsTOdFpnoIdUzFchvxQlksiQSicDO8ujss89GKl5Qw8A6Auh2uxEPxTDcfwCrN21WTvK7x38Lt6sC1199LbY/+jD3QYWdHMNF176Dz2241OVE201r8ZMPfx5dy5ZiibcBrtY6HD6wH+01dkTiPK/eI3CTqicksjs6UbdrP5knBDupWYZ2wVxdEIHqsqvzTToJisMH7a//kWCzTfzPwLKO+YcVzgB9wYJsOgiTkdU/WSLNFGIw0vH1DhTyPrZFaJ5q/62W57GkbyRKqCeKjnFqbV7Ab2pejPHZkBrYEZND6NgIVfPTrAQkU2C5lSnSuvizdKKN4kgoXU96zPG/RCoOh515MUmyNBeHgjes34BILItcIYLeA0fQsbgDB44cwHXXXYNUOgaj2UWRZcHc+HGEKOiaKaK0ilpYmQqcvkqsKoyiraEGO184hDqPC0svvgDBcBjOzmXIPXg/tAvPwtj215AdG0PDqhXACm53/QbjkWl427zQNTVBq62hsKEWYYlmkRoykkZ0ZByOrsUElxE8OoF0/1FQ89HvMzwulTwdP61Pw3T9RdClKCRtdrZauEQiW1iSzpIzQm9gn+WloyRFUuoVrOyPABmHrKg3IUnnsvD7wi4na/MCfvOiDkwK+OK03L2M8Qu4eeZCeS0zUsWczhPgP6VTsJrtSuhF56bR3XWWet+aSeP47BQyBot6naETXXXNtVi+ZBGeZj43shN27dmFd7zjHYhEZ3HXz+/C12/9Cu77wbfRtqgT/voWZK0JfLCxC3Z7AavfuwThHdRYlV4cfm4LbFU+BDqXw3rZRcDQEey760FoNRRk0TRq1q2D+4UtVHg8vy4CXt2GQw8/gsYe5nGyWd7MlqT5GfVNjp5tmIqoqeFshAwXm6EgpMPye3oyRIGpjgIBM6YcAs2NyEanqfAdIkYUM6b6h5GMpGBIs6BL62EWp8pkEZuaRTwYgjOVYpWUQqytE4G//MYpIYJ5A38uQoVOpxZBVAJfxzKMkFMDSNUuo4DFuW/RBvJoZs4Xp/D5K+Dz1lEAkw4pzHxkh72HDyvHkCHt8y84H5MTY6TSApIsG9s7F9Gx2IeMrkDdYiSC4xjfuxtROoMM8W5mnW+1z+Lz37wUv/ruQ8jN5HDeogvQ0tmJxPg40qzL3atW81iMRlYDSFCSRULAsSHAy3PoP1IEKBhFnGWcI52EKc4Dsr7PD86S6tmFSb6OsiLJJBilxC00CpOVEc/ST43ysAwlxyPHcwqzmkgF5+DVbKpfsvxNLp+k5mElQCcXDZBkKsgaskgZmSaYYWwGO7JGHVLVzej89neIHPd5kjYv4LcuXoZZlk4CvIApCzbkUZR0tyWNzSvNGNifwgPJCuQrmqAf3qM6QZPal2LO6aQoM7ngcvrxBkHsEjqli4gIPNS7C057Ha6++irqgSR1wCrs3r2bvzVRvR9EM1W1z+PE4L7XMNnbh7qmdlxyQwp/+XfnEpE1+MAFN+OnN/0tHtq9Ddfc+CFkp0IwzzFK33Yt6XqKdf1SghhH6JFHsffIIZx3658DTz8F9PUhP0PRyc/C1CAmvQHRmWk46KBS8gWZx0P0wKL6NyJhSKDC6sYUy8uYzg079cnx4UEKxCCp3aJYUUytEeCjTpeG0eKGUWPaYEWj12nQsSrSc1+SGmX2O8oUYqhpxDXf/RF/Icny5GxewG/v7Fa0b2JDBMw0hZOAL6kqn83AzHydyTHKSA156QW+LyanUsiT6qi2W5o64BU1Tbe32nVqhY+UcmvXrGe7qQsYFYsWLWLUJNW8//TEETz6xDacd/56NNXXY25yGhMH98Ff2Yhli5+H3/I3+OJti/Hgd3Jo8w1iaaCWdMwam517fM/rFJXM+zY9WpevwvZnn0F9dRW8rCaCA8dh4jFG+HmSziuC0GNzIchzNLJEs1G7NBCoRDqDtmWdmB6awHOhMPaO9zIhGdkespWnmWxAp2AQFIIDCmCZAJISUdY0CALsCdjcVP5G5nZqHr1JVvvw96YsfYGOQGaUlT2W6iZ85F8IPnP/ydq8gN/SthTBSFIBL6AL+ELZJjZMAVw6pDiEsoKKGJkK1QwFxKNRVFRUs9GkPtJhZ0sHZqMRpJIRTASDuHTDJkxMh3D99dfjF7/4KY7tfx3N7U04eGQYdXW1ajFI38GDcNkccHmq0Bh4HD/93r34+neeRJ2Tn1tNaHXbEXA5WG3lsPd4L/KxJCLZFGazRgIcJPOnGaWMcLKNgJ7iaxOBMrLTK81u+msWLkZoUz6F5TXV/DxLJvIgvbkDd/7dbZixsL10XINUBbUdSM7OsTQ1oRAZocMZqHsId4HpQ+M5cL8Gpiy4qf4p6nTUPgX2nd5CRyDoEv2S73I8tub24ZY77uH7J7ruJOzk3ed/MFHsAnzpPynBhLpkcUPxkMVNDQJxU1OrbJj8RkwiYnJynKkgDX9tPZ5+5t9wyVI7FXUvzqWA27VnJybGjuH40T24YPNFsPrqWH3VqLRhtdpw6NBhVNXVY3ouqNYAmKs+jS/cfgSaoxoaxVk+kcNUJIcHntyGYCyH/kgCs/E0VX8IA7E4Jii2pllezbIknUznMEPxF6OIS1L4ES70EtTxnI7O7MBANIl9I5M4NjiM53pfxK5Ht2KGaaDA/caTCWqfMKbHR+jYOYQTWTKEDnFWBzEySIrCLhrNUqjGWMEkEOUWobALxWJq5DJIhwnOTiAaGUYoOIJwOIhQMqb66FTYvER+25JuRY/EW+Xp0iHkUeUvEXmM+jcZoMj7BXECOkAyQdVM4IUN7HaX0gNWlm95UmwqHkNlqoCuizfDzrQQYk6trq5WnTU2PohtL25Da0ur0gDFkb+laGlpUfv3mjV4GUGfXrceu4f78dSeQ8imSN+k1RSj3h6fY3lJjaJJTk4qqs5wH5KW0hSwBnFiUryen6fjMkpoRmhqnErersbp85MTiOUZ3WxWLjaptE6SjuKsWaJW+BhYihYoFnVshwhBaatOLSSlDBZh6PAhz2OIyUIYmfbOki31Zh1zPplEPrM68L3Hnj19I1/AlSFcoStZnSq0JpuiLx5SGKC4xImv+J6RW0d7BwL+KpXjNZONnxUrgObmZu6LJElBRTkPk9uLRE0d6T+C1tZaNRwcj8dVxxw6xNqdTDEwMMhqYAqVFczbPj+yVOqxYFiNxx8+dgy3/sfdrAhiaHc41O9lBVCAx0zYvMjZLCwrdWQvM3XHYuQMZkY8z5nqO0EHizCfTw+PIj43h+O9RxCZM2CWJVp4ip8RqLzNzXpe5vnJEmSOKGk8znbEsxSsWR0SdOgIAyLFfoiSDaJkojSfZxx+xDUnsvxt3mhBVqtQGzQvX3voSCakUlT7MjRwimxewCdqkKXIAnyR6t80iXxJCxpd285IXNRch8a6ACZHJjA9NYoEhVRTY62qj61mK9ra2nD+hs1oautAKkcBxJIqSQEWJ1Vu3bpdCUGJcJvNSSdIIZklSzhdcFDMyXItYY8UqdQTCGBoiPnWZsXqphaESMX2XAiVmRgCqThi2SjsLNm8Vhdq3E7UeH0EO8xUy5pbIzjJEGJ0TJIO2SHJ53xiciMjYy95DWkyVXB6CuG5EczNDSDOj+fyMo6vw8TIEURJ2zOxKaUfGPsIZ+gMRip7by3ithrEWcrJWEGWlUCe6SQjgo/MkCMjyfmnyD6ykDVLZ1U19Cmw+VH7XT3MUcyOFrPq/D+svaeSFwrPkeKsrOmjzLFmi4FlHWvbvFUt0AyFpwl0o1L2KVJkeCYIi8UGu8OFVWethp7Ca8tL21TEymyeRH1TUxP8/kq8+NIWrDp7BQ4fPgy300uBpofb70M91f/w4BDFWh4BMoeZsWZNRnFddQ1SU5NY3Nio1sfFEnEq9XHMMBfnyEYRds3k2LRySKOJdXaaaYB6QepyMdEzYuKoedbuOb6f5haOTPNNIxmAbc0yCFjPix6RNChsJ1WQy+lTgVDgcWVEU0xey5fkMZtLKOaTdFAg85kYKEr9W0z45bNPyLfVb07G5gX8jqWrKLakFDIVczuTpjwWG59XDrHhkqux67mnoUtHGQFWdm5B5W+xptZF6ntp0mM2G8fU2CicLlIyT9VGEERIyQh6VVUVncChJnQmGXWZLMUQGSfAKJdxFykBZU3B8PF+NS8gjjcxMACb2QCLkQKTEV9pNrICcKGSgFxZVwXjJ9+H2z7zRZZvJjLFDEadfp6fLDhJI0dHkyg08bcyxiBSxcDaW4ahCzwnmb0MRqnqHTaCTu3A9pr0MmijVyO2JjKRxehi/qbb8AQL1DEadyIQyJKzcDgMqyZpUgeDlHw0GbjKMw3BxP6j3jCxzLzn2ceInPr4pOzk3ee/mTRETl4ALj23kUotZgfp3oKurmU4f+OFOLZvJ87ftBoWv5PRz0iTZa80AWhsbEzN2MnGsCGopO50GJWspfXcn5nULTlexKR8RxylZ/U5jCB+l+/J671796qJn1Gq8GQ8gR0vbcfo8Ag0i5UdJ4UWG09GMWUMmBudwtjwGPr2vIogy7T3mW1Yz0hr8NuoR2KM7wI0Ai7OKxdoJAh8lucpo5VxnlOa5xbn6wg1iTXQCLNblnMzf5PK0wbqF7MLBjsj3e5VS7N0ejqMBAQ1QJSRnSXFx3N0SNb5en5PaD9nsSPFtJBnn+WZ/mThiwyMS/tOlZ1y8AVsuSzLwlrYQOBMatGmKFUDXKRc8eiJ0QF4XC4VmS1NzaREnQJInNlE8ZVjJBnZ2aINnCzdRPxFQizBqIpDkVmkonE4nMWIkquCpCy85+d3wkx1fIyCTn5XILxHjx1Wq2scDjs6OuUqnjHm3inMkepzcpUNI3eEiKabm5Co8GN8cTceS5jwRNaEO0MRDFG8yQxkh9uGghYmY2jwMZUtrfeimbqkojaAMCNdFibFmNI8LC9zrgAiiSShpZMGKmEJ+KD5qmD118BIFoFcdmW1U8ETUHE+MppoiQQdR0RhjKVlnKkhwTanuI8knSKa4PtJHexMIzJZRmlwSmxeaH/p8nWYDaXVSlwpZyRK44kQGpvqlTgrUBwJfeaYvyW3y1SvmLBF6f1lK7vBdElPT+GNPbvVGvh8gSLQKpdAaYx4DTOzQYqxE5eCkZqtFhesdg01NTUYGx1SU8N1VZWkZz0cXicaa+uwe9sL6rzaFjXD6vLBxhLtX27/Pn5z1x3Yu38PRmdZjsWkTGWk8fd5A/O75iAte1iuhRAPpigE+R5TwMTYEGmdAjSbgd1VpSg6Fptj5DJnU+3Xt3fSCSnPs1YVsTIkLH2RZnrQCO4cHTlQWYdsUlb9GlXgFPTFmc4ZlpDyXRuDRK4lJKeSFlk9WYz49SN3EbmTj9tTHvliUr6ZNTssDicMzGvSWLOd6puAJVMRpCmsdHRfmSzzkh41RoGRpaHMd8sVOTmCbGSek7mA4Ow06/8cmcAEt4sAJGKs/Z1Yfc56HsNLNqkg2C2kcycjMIXRsXFqhxSMPO709CTzfyWmpqZVKtm+fTuBSCPLjh8fnmEdbSSFZ/Dpmz+FXz/wEKaDIdjIGJZaH/yLnTC6dfBVUtRZed6FBHO/BQUbhRfPz9W5CI7mFmSdDuhZIjpqa5B2aLDXVENzO+ChiAxUmtVUstGpwVrth95JvWJkozUjklYDvDWViOliMHpcZAGKOTKWlH2QCzjoqCmqernaZ5ZOMstzS+UpgMNBRv6pgW1ewBcAJb+bCarU+2arBxWeAHa+8AxiRw+gf+Qw+gf3INZ/ALaR43A6i/P44umSw7O5FCqrvAhUuNHaVEfyK84KCktcfOXbMD0zhrnZMKORYpJRLB2Uo7pOsgxsZ7TJAhDNEIDd5mNKGMU556yG1+tVvzfzceO6CzCbiOKV57ex4ohgZmYGelYfcdJvJJGBVkgjyv1avRUERJS35GkT9PEYq5hpRBnds6xU9CwJ7XYHrHyMU/g1L++Go64ZRpcfja2VcHtTaFnkYC5nELhYsVT44KqtRtfac3geHixZbMSKLqZCF4Wg14WOFRbUNLJNdIiMWQdPLauY9jZULFmCivZWOlAFPA3VSsyeCpsX8LPsCKudqlYcgGLPI8AGj6HHSdVMMXNRew9qDRWwNizHbMtSBOcipDyWfBR+cpHkJz/5cfh8dBjm4We3PCdCglHvhMXkxME9B5QjmMx5OouBgM6RaqcozEi9dpZnpGSdLgWLNc0KYAKpWAQvvPKqugDUbrdjWftKHHzyZ+gbGobX58PQYB9myRAytJqMZdXI5NjQLB3BpK60jYUsSDJVPffwg+h95RUyL9MPU0hsbgapiVFkWO97u9v5uxijM6hSkOZwo6pSyjcjxqb4YJJLrqgbSPsWVhWD/X3wWApMTaM4enyQwpG1iz7LknIWixrcrJTC6lI0We1cXOfIlEBRqJOla3a5FujU2LyAX2BSjWCOtJWkkJnAkb1PIjc8gGB9E3rWbcS2yUlQLfGbeoyPj2Bw+Cg+9om/Zs52kgVkQYcejzzyiKrjnQ4vqwajovb2JV2Ymh5Rx9j2wgsKnARTSJY5N03V7HQH6ChGTEyNYN/+N7B27Voc6B/E0MBxzM3NqcmlBx6+HzP1K+DmcSQdJVkZhKneQ2SF6eAs8WIJyPQUHZuBg6o/xmpg4LXdcPO9uWgQ/b29MDltmJtgaRlO43DvHowd64e3uY6vY8UlZ4x87oSKP8DUxnQngUDgbWQJkVg55v+ulV6sOm8trJ5OOChqK6sNdMhpHDw+jQDbKo4qjlR6dDhcFL7FaupU2bwIvs5Va1nCGJFhTj1nbggOqt9tzHM2NmRmKqFm2kTUyGXa565ezs6qIEUHSK9AlYe1fUGoNYunntzCMo/RHGZdz9Q7MdkPp81JhxlG2+JzSPcEbW6CkRNHJllAZV2LmkJNpeMIzhxVTpRiKpCpXzOZZWDwmFL5Gik+TYeprW+Gy8BqhMyiSlLW4X6/n7RLpc708/SWR1DXuAImAwVriBohG2N+dyAcM6IxUIFYYlaBUXDo4W1bgmOHDmHNxg0I9k9hZnqY6cOEGCuUkkmbZXCqktSv4z7l2rysjuVcJov6pqwSqK/vmoSdKVLGDHyeOgRDZDU6rYjZUGQcVgron//ou0TuxE5PwuYF/J7zLobdX0+qdmD7b36MIGtdt8EFh0einWmBCl4aaiCN9R7YiT/71K1qxMtmM+Dff/JDOF2a0AfpPEHAB6lzZQkYdRABEW0wMzOBmrp2XHnl5XjggQdUXS+lXVtTG0LRJFas7MSLW58n7Q/gvTd9BK8IXSdl4mcYqWwSNrncupBB06IOKnBGKNMIextW0quMDWTZs8IqalWO5kN4bhS5dAKtjhyqhIr5+zlWBKMsuWWwR6MjFKwW9Fx9FctHVi7cdNQJBp6/3HBBSlPRM9LmyPQU/DIMXVmtrt8Xj9+9cxcsOo2/pY5hamMHKcpXvyHNy6O0O5vOqFR457/ddvqCv/bCq6h4K5Bkyfb6s0+pS62p3RldxaFL9rQqAeVq3jCVrNPjJLXl1dJti0VjnhwmTYfgcVMgOWzo7T0IF+thAdnAKiAUCjKnm1HJ1JHNmfhecSSxo6uBtfy4Gt4V7bCEQsnrdfO3TvQf6WdpOInJiRFFo1ZWEv7aVtRShEUITkVFBQJ+L7Zs2YJNmzfitd37ofGYEZZzMk7R2N6NyaEB1FOEBjLDcJpkabkRU9E0ZuPCYhZ4l62m2LMjE/DDVVGFbIz52sIqpqoWeTpPeorpjkCKs+kbW2CkuDz4xINIBSPobG3BqoKG43S9YRjgpDNJWTw9PkbROqkWwYi6NbGdr73+0qnAfn7AX7FmEyhxCS4weegoRZIReok2ylQB/Z//+du45ZZb6OEyxVsc7g2FZ5FOxVReC1Q2w+0h/RZ0GB7oRVNzPal+VI3jyzSpXNUzyTp4+bKz1DhAf3+/YonF7S1q5k2uBurrG1TR293djfXrz8WPf/hjCtEU/vP+B/C5z32Oou64umiisqEOPawGZLj16L69amh48o3DlPp5ZPxtajg2EZmDZrMzaqfRsKgTAyP9WNTchCMHdzN62a5cnGKOVQ1LQRNBM5LaDWy8zedmtNvhqqqBiU4hgBmqAjC5XSxN3ewOPQWxBcG+Y+yfFFMXhWxO7vtTQGxmVo0NSDqS9iajMTXl/fyD92GCqe60BX/JWevZmTYExwdgIJUaTA6CylItPsnanKWRndRKwJ12K4ZHBtR8dVVFM6lVRBEhoRaYnBpC37EDzHXFNfyyyXr9ovhxqPl7cSQ9oz6dYmKIj4PVPRUxKws6UIadKJdvCS0vX9atmOXA/kN8DKvS7X03fRjVNX48eeddjGYfjsan1GSTlWKrd+8eVMfDBJyCraUbGum5wHRRus7ARgpWw9DDx9Q5uCvq1aMwmdCzfCbnm46keUYJLDKPMZbn1G8p6pFLMAjsQJ6sYJSZQbKBhxVQsLoNKZ6/CMDZsVE4mhbD7LCgEA4jMtqHF++6m3qhBTt3v3Cip0/O5gX85T0XYHpiEpl4FpddvhkPPvRr5nErab1CzeJJfhYQJZI7OzsxOEjqZ60rCryqOoDjfYewj1HI7gF1j8r1AqJ0nnSyCKCSQ9hZVtlsMgqmQ3B2UC11qq2vw1e+8hW8973vpbhj9UBRV1vToEb+hoeP45vf+gpufNvb0b2iB3UVLThw7Ljap5eiNJacxjirj7WM5F25BAx0Pn/zRmoOmbgpHl+Go1U+djgVNcuIpAi5ICsKeS1OJ5aLhSkQnZiaGMYkdcrG8y/B4KGDSITHKeps8JvSCGgZCscoq5U8RiJMiaT2AoMly6i3dixD29lr1I2q9jzyGDWUF1Zqkpd2PKP2f7I2L+Cf1bMRQyzt5JJlSfHJlFyFQ6FEARVkOSVX0aTTLLPSMVL1Kvi9BI+d2t93hLl+RuXvErgikkLhEDucEc5ONsrkSCyOL3/5S/ja1/6GusCvwPVRdIWDc7AUkrjpA+/Br/7zIZZdUZXn167bAIdUCWOk7YZGNTh09qrVePrpp5nvU5ialDX2rKsZcV6Pm0BHEJqZRJYg+awEokruLWBVKakoDuVSrCwsNrMCPZ1MqRk5KVOFndIUcVJpRMIpNSFl0kfY0w6+Z0MiGcYMBeSKpatUtTI8OqImtfTM6XL/Anobz0XW7mVh5PHMLh/L22GK2DUMAgvL2Alsf/npEz19cjYv4F999dvVcOrrr+1UESW5S5V23CTiZd5e6H/F8h643E68+so21amSGsTklCTSJbpKeU8ueBOnkJkvXSqFlkoX7NW12LdnP/dZgMPpVjWxlEi5RArToWkyTEbtV5xjxQrW9hSQqWQGb+zZheuuuR4P/fYBrFq1jikkztKMAtNTvNFTKDiJrq4uPPXQfdjg0DBe3wnN3khgijOGMrAjbJRD8RZscq8hOTabqiwWjVDtp+Gt9isHyGdk7ICOo5N1/SkCOAl/oEG1MR6ZIPgsbzNJ1Fa30vlnkcoEYcizr+hUNjqjy+lBfWMrjh49Cp2RIvGQsOLJ27yAv2xpNwYGhmFh5E/PsTa1OEXfU313wuX1UNwYqa4r8ev7f8mILl6KLUCXnEM5yInTUlTP5xmLDg6DFUe727BsKIIKowFh6oK8DH6QjmVRRE2gFgePHGMqcKhFELm8TBjFWaMz8mQ9HN9z2Ci0JG+zXp+eHcLVl9+Ax3//HGqYS81U7HIeMgwsIqugp+Poclh17jnYunU3fHaPonXJRcJUOVYe8lombMQZpHIppiXqFqNJASrHklnKQIUXUTrZOJ3MxRI4mYgplhCmk6pBBqek3TKeIf2QzhSXjOXpYg0NTQjNhZVzxfg7uTPJqbB5Af/snnPZCRqaWlfi4Qd+jEuuuJ60GFfK3EnwHcyjku+jkRBeeuklAl28GaOcinSmdNh/AZ+d47X5sCQ4jFfNbnJhDjYD62GTFQGWccNHD0gMopM5XCaURkZGmDqLHUgvUMutc4zYmdkZVDI9SPTGKegMeguq/VUsEZfj5Z171fi/RKPclElAFBDsjPw1a7ux/ZWDBKK4wAIs2xRTpYuVCuVd8X1SdYmx5HNJb9IOubVaQRiD3zWzRJW5jGAwqM5DbrEijzIHIs6gdsM2y3syw1nqD7kUTaav5V4FE5OnMfjd3atgpwjrGxpltFHtNrVTBctEj0Et7fK7Pbj//vtVA4uHZycyKmWhBk9J7UNMpnA9/K5MZFRn0xjPGOFsAIb6o7BTC+QokizUALLCR8uRQlkuGuxO9PT0qDtfTM8w8jQdDr7+Oi688EJVEi5Z3IqHH36Q4q9BXRWksTTIZA1oaFykOn///v2wmGWA5c07X3Z1NTIVO3HowKggA3WxBY+ZIV2Lg+RTpH7Sv6SMRDKmHE3SnYxFyPeysnCAJiCKkBOT70rFYjrBdnJ3TnEKHvBEqivCIvuX1+wc9pf0UR77D+5Un52szcvYvnTixOQoInNT6qYL42ODeO21F7DthS2IUvDdf/+9/JZEhjRO7lQiQ6xUN2qTMknm7nNobWkhAHoUIhFka6oQzicxPpTEpRdfwiiQQZAwlfMMYvw8zhrY6PSpDpa7dz77zAsYHR/F6ztfx2WXXgq5gLJjyRJ88s8+o6Z0ZTWOxW5QK3G6V61EkBphZmYKtbXV6hxkQqXY2Sa4JO/azRgcOoJgJIwQjydbCRiZIzBYNHIPI5ii0U6H1WtmJfwktmXlkVyBI6nHSOfPsH1J2T/bLm5hI+hub4CfC63LEnE6DisJ2WR9nyzbFgEpbZObUpwqmxfwsxlpsoFOYIXP51eXWddUN2Lz5gsRjcbYabKUWxojizXSao5aol+YQLEBX/l9AYSY88LBMNLs2KmZcQKRICgZPPPM04wci9ISeXWTw6QSTS63Q62tNzH/Ghn5IO177A688OLzpHRGuWbA5VdchIpAFSuIGRw6vB8TE6Nwe+SmxhJ0GeblELw+B2rriunhrRR84w1XqMEgtXqWW0LuQZBnS/VMWXyUxZrSdplSloEauYE0fV/NI8iWFUErqUDIjY5j1DQFsJSnWX5fFqlW1NQWh5fjCVZDFIjcr1xXoNGpbE7XH1LDqbB5of2upSvRvbIHw0MDaq5caE3yqcfrxMsvv6y8WJZcS6f+d5OpXSOl8eL2VvT2HlKdKPWtElrs8Awjw+n3otLFEs/ix1xwgqWQXN2TUwMssspHmiSVg9C2bEUmmuRnBnUOcuwSqD5G3CwVdmNdB9pXLsMVmy7EPffdiXNWr8PBg4cwOxOG1abH8hWd6vxeermX2qwo9ETYiXaRQaeSYJVj68WTTpgwgzimfCbnIrN+Ur7K7+X4GtOD3PhZ0pS8LglOmwyP0mRwStY36LiPQt4AG4+1d/929dnJ2ryA39y2hJ23Fnt271SdIR0tjZJ76UlnqRzPRv13s1hdqKpo5HeCzNcydSt1vk3pBWGSRDKCdV1rULF7K3KLm5CkoNy59zDUzbCyEdXRctWrHEPYpQSG6AkdHafY1CJ9Sk5uYvn0+b++Fbd84bNobF4Gq8+JBpcdVruFjssqhXV8LqtjidWL9eet4W8MeGVXHym8SJgyX1EafJL9CTsIsCqyaSXnVjemIMGLg2ZSRQHH/5UDZFkS0m3+4Kjye+XErOmlz2SmU5aDy7A28qyM4rPYd2CH2u/J2jyVenJjBXoxvVcaJGPs0vDBwX4FgERz8bDFzpHr8msJpMVWvI+uADTatwse0mCIFYFMs87OTVOkVcC5/yAWmwMYuPw8zIxOQx9KYWZqGja3H1HdDCwFo1LSMvAijFPfUKtu3VYSUAWWZ2Z9cU2djC7KacgaPznmR27+IL7/r/+KlSvOUuchYOpJ6YlEVEW3XG9HhYjeg31qX5K7VTsYmWIFuX2KPJLaxSzM9fI7s0Wuw6cTMs/nuImJsyi2UBe2yBwHixd6jdzHX/pK9iCOJSWkbMIGcs4W/m7ny4+pfZysFV34FFu+IBcZFOt3GVLt7e3F0BBrckaCNFSiWGp9HSkasGLZ2mvgq2qieiZdM/9ZWCks7V6LcDykRummp2cQ8FfiCGv4KQo9WLz425Qdx17ZgcbaKmz9848iPXkYPpMTo6NjjKgMUuwoyf8C/FttKSM5Z8woXSAXdB450otlyzsUSPfecx+6Opdh6/PPqKgUurZYiwwiziBi0GJm7qUA1Bx2eDz+4lZZz1RUg5qGRtQ2Nqm63C0Xh/AY0geHmT6CLDONZCMr2+ZweqlJTizHJuDxeFItRlGrgZiSigxGcBg4wVAISTphhAEk1zGc9jl/5YpzFP1KB8ruJfrlsQR+aTPJTQgzLG2yMo9NCk0wAng2BXY6dMWcaDLaFXMIFYql6BypZBAWaq4CKdomy6N4HFn9apAhY1YMAlYpf5aol66GOKPOxpcyx27IMbLpJEWmYfASJDlPeW23F8sw6ehS9KnzPbE/fpUm+y0xWPF38p5cjSRRLfuTxyx5u+g84kSSAmQrMo2idZ6TfK+4n6KVzklMnstnpX3Kuezb/9qJT0/O5gX8qopadeWsnsKolHflxEv0L3SqhBDVsTQuQ8Uu70vHyvfZVeo70pmllaol8IW+NaOV9MfTljLMaYfGUkkGcqyMRsq4Ex0lVKr/A3DSySaWTK+++pqiUPkrH2ImGYnjc9m/9Lmc1z988+9x8cUX87cmtbhD9iNAyYSN7FuF5XxZCff/1zHe9I2TsnkB/3S29vZ2lmPs2xOtFjA3b96sxs2lDBNn/MiHPoR33/T24hfOYJuXnH86m0R4kYaLQEtEC70L5Zfe7+srCroz3coOfAG3ZCXSk9RQAl6cYHBwUL1/plvZgS/5vQSyPL71uTiAOIT8Va5ysLIDX5os06bqmYBNIpCxdPmjTiUHmJiYKH7hDLeyA1+iXKwU9Uq90+SxBL5cPVwOVnbgswxnpVSMdFH3AnaJ9kuOIamhHKzswBewSybPSwxQei1baWDoTLeyBL8Ettj/BHRpQOlMt7ID/60myl4cQUb13uoQp3L8/HS2sgNfloqIwi+ZRL6M34uJM8gmK3HLwcoK/KKQk4EdiXhR/KL+JccXbw8n09Cy6HKB9s9AK5Z1EvbFrbiUrLiVlpbJoN9C5J+hVrwwpBj9skm0l6K+mPaLs4HlYGUHvtwISk3FM/IlymW+XW71Vlz2JXX+mwM/Z7qVHfhvjfjSYzIpa+SK0S/vlQZ7znQrQ/DfzPmyyd/ul4s/5LmwQPH98rCyA78U3TrhfJZ5ogFkVa6o/FLOf2vNfyZb2Ue+bLLgsxT9si3Q/hlrbyp92YQJJN8XI57QcyuuHzzzrQxpX/59M+ol4kvvieqXbYH2z1CT3F6KehXpRL6Qy53oiBIjlIeVfc5PpeT6AAG8+FqeL+T8M9RKkzdC7fIoM3oyqCPP9QRfrqpZoP0z1ATk0kyePMpFGdu2bcOePXvUDRhLK3nLwcrioo3Kymr1R5jk5sslSmdBR9dnbZ8DwvJn25jrTdzkc1nLX3IAuWxrYODMXMd/xoEfjcbR0dGButqGPyzTlsfSJdKlTWOEawUdbv3c5/D1r38Vs9kUNKNZfb946RZTgPozMcXbxgojSHqQK3sO9x6Aw3Hqbn3+v2V/0uDLVbuXX365+itbQuHSFLk9kpmg6tOMbLMRoXQePoeGP//Cp9D/6LNoGBlH7VwKlokwjgwM4ZV8VN1No0VvQ5XXDrPbi7lFNXj46B5M2OyImzQ6gQ32LPdpLA4AJUxA1pCBrSC3SzEiHo/htttuU9fwyzn8qWiGPynw6+sbIX9jRy77Ll5vV7x6Va4Gltujyf3533X19ZjbtRMVI2OwTs+iit+byubx+8mj+M5LzwB1DWy13AVUryb3DDKcLwxPvOSpQb3LH8Wz+NiKHrTOZdDk9qk/g5JpqsHWwT4MGvldnxs69adTKSD5WwFcBKOwhrw3Pj6Ou3/xM3XvX3HM01FHnF7gF3ufwGTx0Y9+ENt3voS3v+963P+re/DBa/8K77z+enzuq5/FVP8E1qw/H7YKJzy9A2gOpWEe7YOZUbkzHMKHv/41VFx5KSNf/oxacdcnY9JBog2gi2L6pdfxxetuRLPDjwajA1plFXbnI3hqdhiu+ibkyDRGzQZn3gAhH42OEsukUNAMOHb8MIZ6j6l9ng522oAvf+36/e/+IKLJFH54998hlc3B4w3gfe/+ONavXIvaeBS5g0fRGkujEItiIODGZ596gL1rRVpnplhjY9R1/UVBJ0amBon5xKv/fyt1kNzcI8d9yhH+QBilD5NZPP6tr+Hh7/0E3c4axH02jNS4sevwQRhbmxHKZLGiuwc//dfvoa2tQ+mSRx55CLkT9w7637DTAvx152/EZevWoW+qD67pNPxHB9FAJS5/TrXlvW/Dpbd8XoVQnCD/KcksuRGbgeKSdSWu8jZgUU0tzGkdalcsx/29u2Cpr2AqW4S7f/ULInHiR39EOy3Al7vUaPIXNQtm+QMb7AdZY1vMkXJrPukYyavyPbN690/DUmyHJkpA5o3YLsVEbE/hRPpXeFMPUBCo139s+5MSfAt2au30k6AL9kezBfDL2BbAL2NbAL+MbQH8MrYF8MvYFsAvY1sAv4xtAfwytgXwy9gWwC9jWwC/jG0B/DK2BfDL2BbAL1sD/i+jTgtrEet/+AAAAABJRU5ErkJggg==";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Samsung Odyssey G7 Monitor".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Acer Predator XB273K Monitor".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

//---------------------------------------------Headphones---------------------------------------------------------


        if ("Sony WH-1000XM4 Headphones".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        if ("Bose QuietComfort 45 Headphones".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Sennheiser HD 660 S Headphones".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Audio-Technica ATH-M50x Headphones".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Beyerdynamic DT 990 Pro Headphones".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


//---------------------------------------------Laptop Stand---------------------------------------------------------


        if ("Rain Design mStand (Laptop Stand)".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "iVBORw0KGgoAAAANSUhEUgAAAIQAAACACAYAAADK1cGxAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAAJcEhZcwAADsMAAA7DAcdvqGQAACW6SURBVHhe7Z15cGVHlaeP9q2kkqpUKqn2fbXL2A4M0SzdMB09DXiwGTdtetzDYI/bNN1M2ybomYFgGiamDY7+A4ggwgQMM42DCbqxabaaoBnAwQ7R2GXj8la7qrRUSSqVVKVdT8ub8+W751W+rPs2lVQLfr+I1L2ZeTJv5jknT57Mm++qLKmQEkqIUB5dSyjBoaQQJWSgpBAlZKCkECVkoKQQJWSgpBAlZKCkECVkoKQQJWSgpBAlZKCkECVkoKQQJWSgpBAlZKCkECVkoKQQJWSgpBAlZKCkECVkoKQQJWSgpBAlZKCkECVkoKQQJWSgpBAlZKCkEAtA+qA6lzBc5ygdw4/B7OysVFZWRjGR+fl5+cIXviA/+clP5OjRo1JVVSVzc3NSX1/v6Kqrq6Wrq8vlt7a2RqWuT7wqFCIUcIjjx4/LgQMH5Fe/+pUTKvTLly93loByZWVllwRQU1PjaMvLU4aW++9///vu/nrFq8pCMNI///nPy/79+2VgYEBmZmakrq7OBWDCrqiocMLlChC4KYHlg9N9Z9w9SoPVQEFGL4zIr3/9a5d/PeKaUwiaY8wvFpjtX/ziF/LTn/5UfvaznzkBIaza2tqI4lLh2vP8AGzUA0uzK2Wamprk8OHD7krc6kUxEomEszTXI65JhYChCDNEb2+vPPbYY860nzlzxs3hzN8IHYFMTU054TPyEQxpJiyDL/RsV+CXMVg+dWIZXnjhBVmzZo17JtYH2HNp03e/+12Xdj3hmlOIsbExZ85//OMfy5NPPunuJyYmpLGx0TGe5mLOuZoi4OCRZ/O5jVKERjzsIoK1YHG7Gq2f76fZ1Z5x4sQJ52+YFSKdgLJ+5StfcdfrCVdFIXDiHnnkEXn66afdqEZoK1eudAKkOYw2mE4cYZtwLBj8eJjuX31YGs/0UUiZMA9LhCWjrvHxcddeCyjr5OSkfPGLX5QNGzZEJa59LLpCnDx5Ul5++WX50Y9+JD/84Q+dgBE6I8VGD0ImHXPPPczjanmMdBw9GG5KAhCICYU0i9u9wb8PYXmmECFtXFlLC/PM+pDOlWDtJY2+0G8s3fWCBSsEDtXnPvc5J3zmc4TLyOaKYGEIDLPR7jPTH51+nk9jCNOKofVBngWL+4grm482VxnAPf0fHBx0fs/1gLwK8eCDD8pTTz3lOsc8iYlk5FpnSWOORxEYHYxuFIJqCQg/ZFzINGtCSBcHo4mjzVaedF8JQUibq75stPnK2D08YUp8/PHHXfxaxqWudAA8ewRsHj3Cw8QTLE4eDCeQBiNsHjWF8IMPUwbAvYUQuerIBuisXYawfLa4HwzZ0g0hrV3h38jIiLOoBgbTtYicCoEy4Ae8/vWvTwsaz3p4eNgFOjk6Opp2qMi38GqDKZ6FkA8oOZaWvRJbDV2LyNkqpgJM3YULF5xCAJaFVTW69q/W9XZlhdagzlNyXqanp2NHdiHwFSlfiEOY59OHwRDGQ0HG0eZKN2SLUzeD5kMf+tA1vWmVUyEwdXSCrViWUAideBwwgUtpBrNNJYXAyi60vMHqCIUO4tKy4TOf+Ux0d+0hp0Kw4cKSESXYtGmTsxYhY0378ReyKUsIY17IxHxp2dINFrfRHo54PxiMzuDThHkWt/77tIS4NAuU4woaGhrkne98p7u/1pBTIegEQqYjq1evdj5DW1ubmzb8fKaTQpWhWIQKmAvGfEMxZeNg5cN6Le4HQyHPZH+C1doDDzwQpVw7yKkQdBRB4wR973vfcwrAkhPlaGlpSSuEWQefMYuFkOG5ENIWUzYOVj6sJ0yPy8sF8lEaHPLPfvazUeq1gZwKgZBTO4nVbnVx880363251FSpgzmflGX1DVJXUyuV5SnrEDcyjEF+WAhy1RGX5iOuXL54HIwmHx3waePoSWNwsWH1m9/8Jkq9+sirEFgBVhsIu7Oz0/kUVwLZGFkICilLvwghrGxc+WxlQCHPDMFUi+P+6U9/Okq5+si5U4lV2L59u9TW1qtCpF4ytbau0E5c+mraUAxTQtpcZXPRIqS4srnSsl195KMtpoyPMI3VGdv/nOW42shpIWA0VsJAR1htvNpAv+MEu1hg+3/dunXyxje+MUq5esipEDiLGJB5DUklnZxKSHvH+qxaXyjTQtpcZbPRmmGzvByGzsHMfVhfCMs3Gp/Wz/PTQZiWLR4XZufV+laUy+qOdvnHJ752VQ9v5325tW3bNikrTx1QpfEcVFnWUOfufYTxXCimbC5a7sO4Dz/OUrm5ufmSzTOjCa+A+zDuX32EaaGvEVePAWUAbPxxapv9nkc/+SmXdqWR00IAX19YcfT398utt97qlqJ0zEI+xNHmKpuN1oLvN1iaweIWmPZwhs+ePevyTVhWxq6A/hKsLLB7Pw2E6QSzRIY4Gh8W58rUgeKeOnVKnn/+eZd+pZFXIWCmMYkphIMrHGvDO75cWL3FII4+Xz0oLy/ghoaGpKenxy33fIXyESc0w0Laa7Cyfvlcz/rIRz4S3cX3eamQd8rYtWuXzM5d7AjXxPSkbNmyJcPhzIdszPeRj4Z7i+ejBRbH/+FALEqAlWO3VcrmnSMHUJiqitS0GI5uQ9x9tnwQR+ODdHtWMiLxaeEz4R+++g8uHl/L4iOvhYjrENuua9eujWJXB8YwQjbQdmO8XWk7loLQ3d3tpsBiFLtYxLXR2pUL1t4/+Nd/EKVcGSxIIRhl69evj2JXB8bUXIwNabjaOU3uz58/7xw5zn0sFfznG+LS4oBC8Irgsc8/FqUsPQpSCDxzf0TC0G9/+9ux2h+iEIbko+FqozwOcbQEax/+DpaBfnAPDX0g4FsQOPeYq367+iEO2fKsTXH9iCtDnLbjs+FgsnF1JZBXIXxzagzGQnBo5kogZFYc8/KBrXf8hGXLlrntYgIKQsCzR0n6+vqc0+wj37N8IYewsvnq8BFHjxKzQvroRz/qfraw1MirENZZFMGAE1RTVyv7XnOTOy3FqakQYcfiOpuPJts9sLgfwtFn6Szzt2ze6Jzh+jpVhOpKDXVSW1Mv1VW17p4zCihNnJCtnjDYACGEebnKGbKlA0ujbpQCPv/tJx9Z8q8O5F1lsOcwfH4ko/NqIxzD+AEK1gJUV2YuQ+M6GCIXDfdh3EdcXjYaEy5tP3funLvn+B/51v3a6hpZsWKFU4oQYf3hc0AcjU+Xq0y2ARUCa4Yl2/+d/Uu26liwQnCFeW9729vcwdG5mRQjw47kZESEOBoTYi7afPfhFVi9idkZdwVMGRVlFy2CIVc9wLciPqDLVgZckhYpRBxt+AziTNff/KdvRCmLi/geefB9iBDkMR/HjaqFwBgZx5jFAhYNE8y5DkK1Th9lZUtphBcXnHbHF/ryl78cpSwu8iqEIcNCzKvAkuU6N1fJ9//fD1NxhS/IQgQb0lC3IcwL44wUS7N0P+4HHygxZSvKKl3QOxcMceXyxQFx6o1rF8iVFodsebyP4Rn8VJJ9lMVGXoXI1mBgqw1fkAZTnmJgTCAspLyhmLK5aK0t2WBlC33WYoLvUnzgAx+IYouHvArB0szgC4yApnIy+3Wve527Z/oIaQxhmp8H/Dzgx6nbR66ydk/wBUU8HL2FBkNcOler1+J2DyweF0yZ4vIsGMI4B555M3rvvfdGKYuDgnyIbCOAdKwEX2vhym83rJPFIOxsiGLrM1i9fjAspJ0GKxtXbzZYGf+ZhZaNg//sd7/73VHq5SOvQoSj0wdKQIPs52lYE2tksVhImXywOuPaFJdWKKxsMeXjyhRbhw+/PpajfIZhMZBXIeyIvX+1e5tOWLbt2bMn6xo+7LQft/xwxBF8Uwz8ND8Y7N5PD2lCWH4uumx5fnpIE8ZzgUWO9iojkOanXwJdqiY1eV6S7meVH//vn5CvfvWrUebCUZCFQPh+QAEIKIbdsz2MxSgGRTEtB12x9RRKG2Ihz4krE5d2OaAu5MLUzcu6y0Hejam3v/3t0t1z2j3USFnHh0jOz7o3oPbtCOB3OmQA8Tg6Q5hXDC3wp7q4aS+sJ66ObGlx6YYwL47GUEg9BqyBgby4MjPTCXdS/oknnohSikdeC8EeP99/IHBPYMljgVUGW778muuGG26ISuVGtg4tFsKp5rcJuXjHm1HkdPfdd0cpxSOvhXj/+98vx090pUcZjTGG+1emjWXL6qXz5HF3zy+7fPid4N6CjzAO7LkGo/Fpw3uLh2WBTwssHl4NxGERV6svpAFh+TgaQ0jjj34DeXF1WDqWgFfi8BpF4Gpvbmnvxo0b5eP/7W+iUoXjEo4hRgvTiVlpblnptkqxBKx77VQwAcvAAQ7yoDHGFetLLBayMfFysVT1FoJszyYNRcCPAzj0nOvgyrTNl/7ipvZ8uHQIRRgfn3T7/Lt375b29nZZtWpVWvgcxacxbERZg9BY9iE2b97sHBxD2KFsHQyRrVxc8PPDe2DxbGm5AjBL6KcBPy3MC1EIbS6aMP7cc885R95WegxGFAClAMggzkLmQ2wJ9CpZXuGuO/fsTZskhM+DET7eLL9eZuuao2gccSfgY5C/VOD5hEJQDK3Byiy03JUCP7EEWAP/uVhnc+wX8tPAcpsfEjNz7paXwp2dPdJYl/qE0Mq2DrdNytF7zh7yQqW3t1uvp6Sr66S7EvoHeuXsYL/7bACWBPgaDXwt9/MsPS4YwnRjQpgeF3zE5WcLRm8I9wZcHq+uveCXBRb3Az6DHyw9pM8G+o5DjzwYmMQZhGE5+x1KMYi8JDaXUhah/0yfmv11whbTkWMnZevGDnnppZfcbuTp06fdAQ1OKvMwTi7zOhYrgbUgYMb4/nOIQjqaC3TaHwk+wnpz0WZDXJlL6tVbP7ApFJYLyywVZtVX4GNwwL7yA7DkBMD0XSzKkvxwkw5qZHRiUhpq1DJo5WNq9Rv0tlIzduza7eYjAg1xR7rUNBkzXJDUOQM0lV1LfufgM8afh6Hz8+w+Ls0QNx9C4wdDWDYuL9vVh7XZBH4JLVYhgB20yVpGgTL58PPi6LMBJUAOtJNBik9n0ztp//tL/yuiLBxYPqcMzh+lg5Gmlc+ntqHnXFLqdDKjH8cRoTNPcbWA6eIKI5599tmMbWzrHHm+MnDN1/GQxuJ02AQW5hssL1cIYfUSAG0Oy5iwLc9o8bHs42zkEbcycciWl40+hK3m4ClOP2clcDJJR1bWzmLgeoIydHX3SIOuYxFjd2+/NEZHJF863CnvvON2qagsk9m5hMzNzzhhh4FGEWACmyP84suEH4bFwGLXVwiS+igC7w6YLlj3MzDM4UYQdqKbQQRfisFi9YktAH7xtZB6VCFm1diLbFi/TlJehEjTipXaunI3bezcuVn+9N/dI7OJGZmf1WlBieeTs26KIPCTODtjCcxisPKgQTaKfYSdtnghwegBz7RRGubbPQjzfVi6tR8BAwRqeSg2/UDA5tWTPz055aZG441zOJXOb1ccrF4fPp+sLbmQVFoLWlhmVBn5tBMm/1OPfBLDvyCoQpTLya5eZyp0PMuR453SVFfpHnJu8Jywy7DnxhvdKmTeDZE5NxIINBxm+R2gU3TuG9/4hlOMxUYcMxcDjHACczBCZ4qkjwie/jHqYTansxE+O7H0E8CDK40K5YGFpLaTlrz3ve+VL33pS27qWCjKZrW3jIlaVQeqndZIfYUuY9Sf4CEoRPfAefnju+6Urs4TOgpmZGZWlUBlEscIExbH8jmRzTI1FKDFw6sP0vx0i1tamOcjpImjtSvCtnsUACBosxDArihEBmKcSoOVMWTEg3LkhfQGeMyUZLw2C4UTycEYeLxubepHy9lbUzjKZrR2HlUdKQRjvVJTzozPStuyalHdkOfUj3jhuWfkg3/+gNRUlUllVY1TCBqWDRzLv+OOO9zP77MxJ7z6IM1Pt7ilhXk+Qpo4Wj+NfhCY/y3uw2iXSiFsuvCfa/QoJt+MYIlP+z784Q/Lm9/05kURfhzKTvQPJze1NbsNqf6zQ7J+1QrnWB585ZjcvHub8yrOXJiW5XMjcvtdd8mJY6c0RR1IpzoXmcn86QONxnTx2QA6bKMPWGdzMS2kMfOcrSwI8wqhCev1kasekC09DtAaPbyz58I7eIV/gvDZ6cVZPXr4kNz5R3fLHX/0Hlm1vN4NzFktjmzcP3OC34U/vmCUT01NRLfiNpYMNMzQ0lQjjU0t8prX3OI6YsE6GRfIZ/OKl2G+MiwWTBEJS43FeA48oQ7f9BNQBHiF/2KrE+i++8//LPf/x/ukRZXhSqKcN5YGayxgXWuoQBO1wbffcZc2PmXGQoUAPtPIZ+7jp3Nx1sGHPZfylLP522jjyli+H7KhGNo4hGXi6rA0+mL9sX4jaPtncvQRvhBYHtpbYvYueEUAv3itPXhu0JUN4YloSVDud4yGZwOiXrm6w/20zzpsTPCDwYT785//PO0IZQOjwxQB5KK9XFB3sfUXUsZo6IeBVRbvG44cOZL+3yLkc49PgGNoigLIYw+Hwdi6MvUvo335c8TEq35JoAoR7UxqQDAg2/ipqKl1++c+c7IpBKCDjABOU4V5PngfwshgqZdPeS4Xce3Mh0LKmEIwBVgf+BeOWAniAKfQdnr9ZS6+Fj+cxlqjPM8884x8Jvq6LZ+CdNDHT03NuFWfQ3FdKBjlSVUINXQuMjHJAc3UPVqMwWMLG0cGmlW6vPnT++6T1772tW5DBq/b3gAajDEELAmMRDGIGzCXMKe7t0dOdXfJzJw+QT3v6ZmEjE9OyOj4WDqNsiYQP8Qhjo7gw29HmJcNaTptj/tnMdpO2sdKi+vYxLgLwxfOy8muUy6cVZNPHveUaW1blf7HM1gAjhuiLCjAwYMH5Ze//GV6y5/nPfnkN3WAJKSnq8s5lLR68Pxo9KPDpZs3yv3NI/+eUQvKVCBD5/g4SLm06IyCFj/44MNp8x7ChGCBTvNennsDlgBTShrOKyPF6BGYP6quJhA4AQWYnJ5K8weFpv82xfIWGNOPE21+AxaPg0V855OPxnOl3y+++KILP/jBD9wbZIDSU854QGAwPfTQQ9LR0eFoUIFpHSw2eJcK5fa9BOA7mJyMMpwfGnbWgtcbZ4enZM/evakvuRUAGMfrceZGQGdhqH3Ch2DpPmBQOJp9GovHhRDZ8qnfLBACMGEySpnXJ6ZUCfSe7eF6nfpYDtIPzD7zPz+OQQmgN4EaqNeOA9j/I8dvoA6ey/PgQ3qa9soCaHjO8sbUam9Gm7Zl0zrNUIVILp0jkbHKaG9LHWwB7e0ppwasWdseLXvn5bSawuYVzfKOd7wjlZkHMAorAHPopDEfhhlICxmy1KAtJhhGLu9e+GAoQuN8QW19nTsqiELTds4oYtXYaGM6xTow96PsCNlgfbH+oCz0P0zPB8o9+uijUUyk81SP+xKOg3t/tDS4ZKfywvSMTg1VbqPq1NkB2b6yTaa1IacHR2Rza51Mq53o6RmQpoZKuetd7ESelpmEqi+NjJgMwiv7/7fffrtjKsykw9zbfgeMTyqvjGmMHk4FJedSJtIYGcdQX7lAuElWUZU6+mdtAeVKhOAx92BmPvX/wxkg6VfY86kfJdE2nlFVXeGcQAJH2DgdxtQGDYpVODJpK5IVMq9dmKN9yid8M44uPv7437t8BDQ1OyM16n+4iZpuFKZXRcNtoo6MTaZiimMnu11zecE7q+ZuVhvKhu74yLgqjJo4iCqqpaVlhbMoU+MjUlWbfblqgGFf//rX3WkqmGhCZ142YSFIDpjgsPKPWcKj/IUCxbLAd6TdzmClCledOr4cg/P3wosvS1d3r4xPTEGkQq9SJZ3X0T+myjCjyticniLwBXbu3Om+zckewYEDB+Q73/mOazMm3/e9CgMKfDHMaTcT02xQVaq/cavc8trb5L73/1la5iOz004ZoF5qlCWTc8lT/UOyYXWrsi2plqFMpnTCWl5FrFKO9A3LjvYWt9J4+WiP7Nu+Tq2EqGU4I4cP/loe/dTfSXdPnzsnYSPQBGz37qojnVHGaLOXXlgJmM48TDorDwJM5uojtBDUFT6DPO6tLEqIADH/WAN/k4z2OAuk9KRhRZgCaA9XfmZw4JnnnHONUlB3WXnqOcXA2mRtBPQPC0S9WJqGxuVy/tyQy3vf+94nb3rr7zkjwDDj2nluQLas4Ou7UCwtVCFmkroqltmENlC1UMeSdOs8ukZNZ6WaihFVSxpWo6oyoRYCkwW7mVJOnx2WRz7+N/J/v/l1N/qs4yEDAGaQNIRE4H9DGLNJh0luGQvjIyYCRjkgzb8ClIK4KQfzOYJnuYczh1/AsxrUF2AaQNgIn7RqtXIGFGDr1q3O68dZhA6gWE5ZVFndc3VaLBa0jTZRF4ePsZB89Y4XVqTfdttt8pY//EO5ec8eZwGmVFH71U9bu7rNme/e02dk7ZoOnVaiZ2sanNFep+KLDGchmLWeP/iS3LRvr3sMwk7oUxvggdqGZ491y83bNmpamTz/8hG5de9OV/jgoeMyPTUhv/+Wt0hrS6Mb8QDhwEAYb4L1BWlpLMdgDAKAYRVaPwwECMFNLVXRylvrMuED5nFGGX4IXjcKhT9gzDdarn4AXE3IfoDe6rc4V0NoIVh90OdqfTbfqeK+IqlrserU6alynYKa21pl947dMnlhVC2vKquW2axW4T9/8C+kqXm5MNmgmtgtAs7r1s2bpKpc+69x/LN6rVJbzJ8lh/spH91E/wYGz0tHa7NrWP/5C9KmDUYcxMemZqS+NjWPHTp8THbs3ObuO9Xn+E9/9Zdy6MUXHENgIDVaMPj3xmQYjqB5AcboGejrdzubzNn4FwTVEQfo8O6xAigKDGfpyjOrKi9+l8JXAv/eAuBaiEJYyAYUxD1D68Ia0fbNG7a6qYj2Tau/0qj3b33z78pbfvf3pKG5SfoHBqRD+8c/RQYDZ4ekbdUKN+pP6kpi68bU2QZ4nphJSl2VtsFJJ9WupUb6t5004NzwqLTpSEc9JlS7e8/0y/r1a93r1s7TQ7JSG85ZS2iPnuqW7RvXO6X9yH/9L+4/32N6Mc1UadbBGOorhIE0RjbCcW9a1YncsWOHW4UgfJaD9s9FGPWkMRVQBoZjWaiDj57Zs1AiwH2oEJZOSE8DUZrR+mUsz+DfA86Z0t+9N94ky9QPwDpNTE9JWWJWHvqrB2XXzfukr/e0bNu6yYl0bGpaGtQBxzGHh8ePdWneOlX6cjnd3yfrV7e7AcjptBePHpWb9uySCjdT6J9IUZcabspA+xAXz3756HHZs31r2jKc6D0jm9d2iCqrMkQdIk0D0B49clx27tiqlmVQ/vrhh9z2qykCgXsD8Xzwl4sIxglZFQJBoAAgTkDlZRd3Ov1gwgVhWngfFwzco0ATuiLhvQx+gNtbGRlyU97Ovfvk3gf+XOoalqnAq9I/cuo63S/r2lc7WR48dFhu2LXT8RUMDl5Qy5ja/OsdUJ9BpxZEDseOd6ml2HDxjKvbiLrYnCVFpBAMTpij2qn3B35zUH7nNftITmmyKsUWVQqLj49OyPJGdQbJUzO3Wc3cv3nH7fL0v/wq7bmbQpgixCmEz3QQxk0pqCeO1tLyKYQFRxulscvDWxw/P02jmslLvxmdjnB6b+RMqS4tJ6YTri38Izq2lRt19eK2ryvLpW9wVFa1NroB09U3IKvb25wzjgK8pFPsLp1iuR8aGpGGFU1SCzv0cYdU+DtV+MAG5E4dkNE6yf3FxzNFWmqkpwwDEYQ+oqOhpV4nC43Ma2um5ueco0NDcR0ZsNVRK090nVbvvE/+5xcfkx899RTapfVcFCZwJ7SLhAnI4OJOcVPpJsS0kL20fCHJh0vVQaEsvuKcSocPmSbUUd2+dYvza/h9K1MZ09C73vUuuem21zlLhZK0rlgu0zPzbndzx7bUL6ToaW9Xr2zckPpfIsPnR2V6fELa1652A7xv4JysblvphAvt8c4u2bJ5gypRalPwVO9Z2bh2lbMUmT2/crhEIZxGaGsQ34Cu21fpetwazPbpBrUG7Goi8K6BC9LRtty940Dz//Z/fFye+MevqfNZ6/YzfIXg6L4BgYDw0T5MyFbeBGkKERcA5UBcvh/Ky1LvHpJa/969e6VlRauMjU9KQpd9I6Njcs+//w/y1t//V26DjJ8vsqppa0udZlY9cP+h59abbnTxxGzSrQ52R442OHL0hOzYvsUJnrRTyrstkcPI6qG354xsWofVTfG2q/uMbFyvy0tHYaWuPC5VCA8oRa8yY616xTSPZjK/bVu3RuVS7vInJxLK1DlpXFYn3V2n5IN/8Zdy8kSnjKsDRdUW8MjtvhggNIMTprLMhGohnRfEcT5ZkTCicf5QFlYz7uyBXs8NDbm0jnVr5T1/co9s2bJVanQawEntG+hXP6FRVrakXsqpnyhnTve6V9cNkY9wdmDI1btp48X/LsRKYVMkeHAqshjWi66TPdK2pkNqzbwqzo9MSItOwU4FLnb3quAShTDDzjt4B23g84ePyr6d211byR8enZamhhqdQhxFSnFwoNaslvfc/cfy3IFn1SJkLj8vVyHSAo8Uwk/z78M4nj9vbt/whje4VYopRmtrm/y1ro46VDgzaiUSc2Vy7Mhh7cNaaV3JSiuF0bGEe6t54w07ohSdPhNz7t9e71WLYHjl0DH3ja1lyheQUDPCK/GNa9vdQKLXrxw6Krt3bU9PGQODqY25pnpdNrsUeJli6kV1ubLIaSEMCPzc0AVZqfMmMGN2VBm1JfpPv3jE02o6v/Xt/fJP3/qWPPcvqW8TpKcM0zRFtkeaMH34UwDA4XNXTU8rmHsXkQo4f+3ta9y7B7cXoD7BeV0J3HnXv3WnvbAQ7GXMV9RJq943NtdIndZHK3nS2aEJOXth2O0ZrNclOILhiYM6CIb6et0pcttDGB+fclvj2yMfAgyeG3J9bluVeltMWQZL26qVUluVWqPxrJ7ePl2tqOXVbl0t4cehYIUwYAI3RE6Tia+3u1fWrE+ZxcTMrNxzz5/IiwcPOoGkq2fpFCHbI32FCJUjjMN0AnXt3rXLCQoL4LaEZ+fkzjvvdL8LYdPHb79hSidyznn0DQ/I2paV0rq6NS0Y6Amdx0+qJWyQjvZVaYUBL7z4iuzZs5vFRRrHlBZHtHn5sihFncj+AWlsqJOGZSmLQ6+7uk/Lep1y3VvFCNedQoQEfeps8vKHjhhPTqjGr2xuluUNtXLg2afla1970r3dRJBsKrlX5EUAC8DotvcPjH7gdibV69+3b5/bC8BHmJ5OfV/pvvvuc9/drlYB8FzyCBfGzqc3wHi9TZ0N0fcwcHUZt9wPqRXs7emX1WvWSX1TveAqIDf62Nc/pCuGUdm6ZaPGUiDv9JkBt/Q06znnfuJXJoOD6pC3pngE/y6oNeHlGv5EqACZqn51UZBChKAADHzxpZfVQ9+T0aFzwyPuSzL/58t/78z3/v37nVDYK8iGcPQD0mwK4KAKZxBRhMmECjg6gfWxj31Mtm3fLgltTGNDdbodtM2HKS3tHhmdcEvJ0ZFxqdN6m3X0L1MJmeBQW85AHzp5Xu9T/kBlUtdM02Nyy7YOqaosc3Xgm6xW6+OjW1cO7e1tSpMpcnyFttbU4SPaci0pQIgFKQQwpQCdXSdl84ZNbD+oIFNpvd1d8vDDD7tfJCOAI0ePpzJiEKcQKAF+AKOP7WqmA84j3Hv/n7llIlaHKYMzn6NTk26qQOlIQ3GokyuB3e9G9lSixyAUBH9uLClHurp06bxG5mcnZWh4VKSqTuaqamRaieeTNe6AbO38pGxY1SSzZ0+6z/2hFMBa7aaB9WsuEfSprm5Zv2F9WiHdNclyN7QR1w4WrBCAojDeRtaJzi7ZunmDy6PLCIcDpZ/4xCeclbA5n9HFq++51Capmx7YEq5pSJ1bZIpACThgev/997sv0mAVEDqmn1WDf+az2pY7WTCjzi6rCwKeP5bnfEWzJKubJJFMndTSCcq1rZrRrR4wv6hmlkOhbtrUICw+fRt39Fin+i2bLx5rizCmUwN9W+/2GK4t/6AQXJZCAISHQE0xsBrjKvDRCyPSvvriQdyR8yPuVTUbOvwfSgL+AIDpCP133vRmueWWW9x0gALwsqylpSlj5BXniWSC9lldr5xNyIBOb5VVqoBl5dJen5QVTQ2yXA0JQoTu7OS8Wp1yadO0swPDqlgJWatLa4PpwszMnFPWlpaLSmoIrca1jstWiDQibptSgEl15Tmj4DtigKkFJo6MpP6zLoJf1pDaAAobA0OhHx1N/TP3GV1BMI1gIdx0oKO9Si2E3wvuVUedJ8+RzOHhC+7jHgkVKErY2IDv0CpYftp6+OSAVJfPy9YNqQ04N6qTs3K8u1/KK6pk69q2S/wS0NPV497dNOsSNRtetQpBJa7zUW2YYR+YX8w1K4PlOhLjwG6gbR4hdPeB1JpMo5t7cohHnFCwNNTMJnzfuTFJTI07y7Q8skg8x8qxHkloyqx2guN+rLDqaqMDrxGYDm3P5HrG4lmIPIh7CK+H8QlgMFN3puhTo9efIqbVqiRn51OrBA00nTPj/HNWm7YA6QjIpiQ+0YxFQRnZYgdxSuIDq8QhXOpdp/4A9NnXSb89uGIKEQdf2OMTqS/jMgUgBFvXh43jM4kZiSopvpSXC+lteA9+GaaV0dEx5/jyfHfUPjod5iOfEv024KoqRNyD4+Zq6EZGRp33nqxIjVP7Wi5w39ZU4OACsxTsYdC9wQvDzlpgNZiGmI7ami51AEP4B3YcXgUacQUVIk7U+efcQhoXV7OPuKe8Gkb7QnBVLcRiwTpgQvY7VBJ8cfitUIgSFg/X/zqphEVFSSFKyEBJIUrIQEkhSshASSFKyEBJIUrIQEkhSshASSFKyEBJIUrIQEkhSshASSFKyEBJIUrwIPL/AbW2UNLzDgqTAAAAAElFTkSuQmCC";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        if ("Twelve South Curve Stand (Laptop Stand)".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("MOFT Z Stand (Laptop Stand)".equalsIgnoreCase(productName)) {
            try {String base64Image = "iVBORw0KGgoAAAANSUhEUgAAAIcAAACPCAYAAADQtMhnAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAAJcEhZcwAADsMAAA7DAcdvqGQAACMXSURBVHhe7V0HnBTl+X52tpfrcAUQpYMoRSwIAQMqthA1YAIEUFFRESUWJCYRGxIVTGwQ0agkii2AYsWQvwGMsSBRQIqCdLjjyt7d9t3Znf2/7zc7d3sHKyJXdmGe+303M9/Mzs7O+3xv+aohToAOHYeAlNjq0HEQdHLoSAmdHDpSQieHjpTQyaEjJXRy6EiJZifHmk8/Q5e2RbSnqBk6MgbNTo4zBp6JYReOQM/u3REM+nWKZBCavRKMb++SJLTr3gVKJIqCvBx8/MUamCVL4god6Ypm1xwGgwGeeAwDeveBw2KFLxDCabRfdaCMzup6JJ3RMtXn9A1tHU7kn9gOkkGCRJpEoryOxe3wxor3YJGs9CSJa3WkDVqsbSUYCWL0yEuxfecO0iaS0CgSJ6MES0zBJ19vhon1GD+NTpS0QIuRQ1EUtDHb0KFXV0SjMZHHBGEwSWBQsGHjN2RoImTrdH8kHdBi9RxsSvYEPOSQ5iJOREhGjIijKAb07X0yrrpyEsLBALGpRTir43vQ4k32uZIZRd1PEj4Hm5d4woQY6NhIBGIQT3DVxPGYPuMuOmox/upohBZ986wvahQZUqyej0wKTgzWIJzi5IMsXPgi/nD7dCjRiAiHdbQ8WlxzxMjjdJnM6Nq9myDC90FzWnuc3AuLX30dMJkSZ3S0BFpcZxspFKny+3Ba//6kEUhLJKXGYN4ygb7ZtBl9+/ZBTA5Trl430lJocc0hQN9YZLUjv1OHRIYK9kEYjYkiSUahQeKSAW0L2mDFyg9hMuhapLnROt4eOZxbvW6hGZI1QT0peJucr2oQ9kUqKyrQ79R+iEZCic/raC60WiiQbbGjdlcpDE5rIieBBmFuQ5IwFCKEIS5j0KBBRA61vkRH86DVyMHa4ztPFTq17SBCVw2a8iBdoe4kgTUFJ64T8fsDGDdmDOWyv6JrkOZA65GD4DBb0b1LV9gcNnFcL2R6rHj9oykU/nKKx6OUVDJw2rRpE8KNNIuOpkOrkoO8TPx5/nx069IpkVFPEIPBSPvkhIpaMn5MKbHP16iEiCtx3HbjVLGvo+nRuuRIwFteDav5yKMP9j9Wf/xRXRuNjqZFWpBj+cqVKDylM+2pDqhmNlSoeRq0fM28KHIMQwafTTm6eWlqpAU52ITYK0OIRKOJnGSo5kSNTA4mABMkHA4j6PcncnQ0FdKCHIw3V/wLoy+/lPZSPdLBJNF8D45cptxwo647mhhpQw72G6K+MCyW+r4cDc2LBn7kgx/7q/XrEY/GDnG9jh+LtCEH408LnsElP78kcZQaisIhrapBNN+DTctpp/QQeTqaBmlFDoY1QoJW5MRRKqiPrWkWlSAKZBgR1WtNmwxpR46Zc+fid9O5k8/3o74OpCGuHjue/rP20DXI0SLtyMEPtORvixpUqR8J1m3YQNpDJ0ZTIO3IwVj+39X4xWWX/uCyr5kXBleMXX7BxaJTkY6jQ1qSg+W8Y/PmusY3riavR0OToZGCoTmn2/fs1snRBEhLcnBY+9qy9zDi/ItFBx8DpXqC8COnfmyt7mPUJSMbEEfHkSMtycGI0p8xHEGUO/kkiNFwe7D24K2Wtm/fQVs9cjkapC05uBvgk889g2snTazTHhoMPK6hDqk9k58MPKuOODqOHGlLDhUSgtU+GJNaXVWtIdGW85K1B9eOJnyUhO/h9QUocjlcnYmOVEhzcgD3PjIHU66ZlDhqCCaImsiUaPt1pkURkcsE7i2WMEc6jgxpTw4yKDj/wgsQNiZpCRJ2splpjGRTsmHDJtIvalW7jiND2pODH7BX3/544PbfqhkJaM5pXYfkpI7JQpMQQRRFNTM9Tu2th7Y/AmlPDhUSBvTrD6PJmDhOoNGAbA0i9E2YFyaIhcyNMaqT40iRIeQAeg44HU888mcRudSBOyFTYt+Ce6Tztk6jEDSCcOrWi1tsdRwJMoYcPAD/hI7tSdAqOZgIh0K9f6FqFZUcCqySiaKXapGn44chY8jBj9qzf388NfeRxHEKkCaJET+YFBp4P0ZkObVX3wb5Or4fGUQO1gUKOnXuCpjowQ2qGUmpQepCXNWsMOwOK6qrKsS+jsMjo8gh0V+PPn3w0Mx7EjlJYOe0kYOqkSeZIAMGDCDiHNqR1dEQGUUODTUVHpjM5sRRAgnnNBU0cthsNjEFleaT6EiN1pmC4WhB4en/rViBG6dMSWlWNIjJ6Agc3orJYCQjQjEZW7duhZH+dKRGRmoOkIDD5XsQjanjXJjfyRxP3tfIo5kWjlwsBglRX0Dk60iNzCQH4eIJ1+Hu302v0wwH4RA+iEYQ1iB9+vdJ5OpIhYwlB8OkUNhKziULm1OyBhGttgkfJNn0aOctZhvkcFCYKB2HRmb6HAnEyawsX7YMN99xh3p8iJ+ikYa1CE9lyUMvGeyUejwe7CktpRKS0WWk2ZDRb8VgNJHf4adfUW9auAI1ecRCHWG4mj2p7oPD2aysLOzfveeQpNKR4eRgXHz5rzFy+LDEEatCNR0KTAI2QyLF1A5BF1x0IeQoz1KoozEy2qxo2Fu6C0PP+glpEtVkaKaEt9wqy/scwvIxm5eA3w9nVg569uyOEzp0QL/+/XDddVPU80eJWDR2cOtxXZ3K4ctiY3FEozz0Mw6zOfH8dfege5IG5MituXBMkINf1Krly/GfdWuFyeC+G2odBjmrSSYnLzcbbnct7UkwGmKQQzKi9K6L2hRg8uQp5JMYEJFDqKwqx5Ytm9CmTSH5qwr27d+Hju06om37YlhI8H6/B0YyaQaYEQgEYCI7tnPPbljtNtjtTjjtVhQVFRMJg6itdqN0z16U7t+P0rIy7Nq+g/YPwOvzwlNTC6PZhBg9g9lkFitIcIdqA23Joaqb7puh8ExHfE74TSrxWXSF7drh7nvuQ35OPtoVlzQJwTUcI+SgdwkZT/z5Mbz46ssYPHgoPv3oP6isrCIeUCRDpTkky3C57CRUCwnEQr5KCIqsoLa2FsX0Ulmj8KzbYj0YEjpPpmtgrSNmTVYgE5m4XzN3GSDvRZznfeHj8CskUrJgWHvxOQ2i8o14qtCFIuym69gZ5lF5Btrna+UYfQ9dF+QFAQgmq0WQhX2i3Nxc5OTnwkKf4WOL2SpmImByWujZbPRblICMKdN+A7PDppPjkCBBvv/+O/jlmPEYN340/rvqcyJABCYiA7fSEkNgJIE4rDY65sozhUp5NkKhIJEijigL32SBTCTy+mpFKFxV44ZZInLI9FkL6Qm6V54rGy5nFgx2E33eDisJRyLBmpwOmG1W5OfnoaSwBCXt24u5zpxOFwlSwoHyctRW1eDb774ls2Oi40p4/D74PDUIeH30rDGUFLdDfps2aHdCBxSTliopaCsm5S1pW0jE8eHvC1/A9i0bUVDUHk8+/ZwgmiAnsa9exzQdjh1yEPinGKDNDmRGOBpB9YFSrP/kI/h8fvxjyesYPGwYPBHK99QSPbh5P4oDZRWoLK9AxB9GRVUldu3eQaSJkFo3QiGtY7HZQQWZSESln3cIXI1iTnQ9lCNU2qlkM4EsFjMsRqt4FjZvtQESvBxGJEhOL11jNZqF+o8SmS1EKNYzZrE4URw1NTX0fVGEAn4RTfG0EjIRc8iQQfjn6pVEbqaASgOhIfjrm05RHIRjihypwEMWsrOzIZNw2hUXi/oNXhCIzUw1+SAmtvsxGYFwCNNumIyHHn2URGaCiafbptIpQmXaKkQWSUiEE880VP/qWFjcpUDUmWjZLDhtn68luyQIXKf6VUFrebyN8zbxIYk03bbt6/HIzPvx7KIllMOfUz/7w13cH4/mvHfagF/8wNws8vH4pStEFBdyc3IosojDQaW3pKQIl1x0gTAfTJBli5eKEi1ej4gG1K36slg4iT26r5YYdZVp9TKs32eC0Xm1Eo6vS1xL0D7PW85lP4TTp5+twPAzhmPBS68I2tXftPEdmgfNff+0wYq3X4YhFlAFwA4hmRN2FrOIHO2KC+ELuTF23C/x/HMvYfv2beK61h5OWVhYiPXbNhElrKqgNC3UQjhOyEE/s99w9LU4sGPnTmHP2eNnkuQW5KBt27bCicwl7VJCRHnv7eX4059nJz7bsPGupfDFF/9C/15nkdNbQEeJZ6hXHC2C40ZzsD3/bOVbsBicosMPawWz2QAHhX8UFaKGQloD2fiLLhqOT79cC68/ID7TOq8ogoKCAtSEvLBRVKSZnZbGcUMO8YL7D8czl5+JfftKhdbIz81F965dSBC5KC4qgtVqh7yvCgP69sG9Mx/EI3NnJQjSstiw6VNM+vVN5KbwzIqtJ6LjhhwaJrywBMFAmEJPI/kbLlGJ1Ca/AF06dUZxYT6ef+sd3Dl6NMwmI7zeWlG/0LKIYvHrS/DhR6spFNY0RuuI6bgjR8yahci8W7Ft5x6udoCXwlquEo9RlHLukBFCU4y87Q6xnsucufPw9IJ5wgS1DBRs/O5/WP3Ox6TpKDpqeaXVAMcdOSiYBK6chRxLEB99/BkMRkX4IGaTHacNHExCiYFbTRb/baG43mK34dm/PiX2mxsezwGce9b5+PCzT9F47d3WwHFIDtIe9M/9yAyYhdo2YevW73DztN8kOaAS2pzYGX26dcc9M++D38fzqje3sKLw1FTglltvI8KyE2psNUdUw3FHDsbaF2ZhltuC7o44XntlGWIGCfP+wtpBJYaGNeu/Rm7bfHJM51G6P5HbPDhQ+R16dO+H3/3+EGNyWgnHHTkicgD3vvY22jos+ODBqYhb43A5c/DVV+sopFEb5DRwuVXcNaQ5qhGMxsDTajebBombsH7zhlaJjlLhuCPHqodm4LwRFyNCKvvVSD6uaGfD0/MXwGS14ZprJ9AVDV/JttIDGHr2ENx71yzc++DvErlNi127PkfvHv3R5aTeCVOSHgQ5rsjBJf/ZzbspfDWL1s5a0gqLPliNiD+Gqqpq0fGmcZdBboAb0r8HjBYjjJKJ9IbW6tsU4HtxV4I8VLo9iRpQ1kw6OVoc08/pjzP6nir6TpiNRrQpKka04ymQ51+Ptz54n8hhx29uuYmubGg67pj9BIadNxTznnwBc+c+0oShbQRlpZsx9abJ4p7pZFIYxw05YrEQjGcOFV3vOEVJ/lOm3Caa5aM3PokTbflY/NobUIwsoIZCMlKJXvzUXynUdMNitmDzlg2Ue/S+x44d32BAn7Ox9N1/J0UnLJL0EMtxQ46hHQrQtdtJohcWaw6eRiqe6DxjpFL73o0/QyQWhNXqxOQbrqT8hsK3dToJJ3fujMeeeApvvf0m5RwlOYh/gaAf//fPjyBxn5E0xHFBDjkaxC+mTRM9q7inRDgkY8hPL6yrR+BSe+LMBTgvPweLFr4mKsV8fvIBksCN5qvWfkF7EjZ+/Q1m3nM0zqmCyppt+OnAi9GjL5FUdTbSDscBOaI459STRQ0o9wALhgMYf/U1dcTQYCZ7//Krf0eNL4ycvLaYOfMPlNtQO2RZ6R479uD991bAlZUtTNWPgwR3VS0OuCuJmeS/cEpDHPvkKK/EhBuvhz/ghcvlEj2/2hV3JLXe8KczWWynnYe7BxXjxZdeFVHL5i0bGzmfEg6EQzih64lY9tY7eOjhBxP5R4bSqo24+opxgMkitBandMQxTQ6eB+zisRPh83kgWVWH74br7lRPHkKTs574w4tvwOOuEgKb/5fHaNvQH+DBRXvXbsC6deuRw10PcWTTZ8eifnzw5mqs+t/GtH/5xzQ5Nr78OIZfcBZspC1sFrswLSYr/+RD/2zOVdr3xMZrh2HFv1YhTpHMjN9PV0/WQcI+2YNefU/GzLtn4f4HZibyfwgU1Lh3Y+mSheT5pKe2SMYxS46wEsPMJW+LuoOoLIthBTdOveWwKpxbbUtmvYIKdzm2f7cbIfJR1MqqeljiNow+YzA8tQFIkgnvvv9G4sz3Qw67MXTIxVj63meJnPTGMUuOhRMvweDTBpFzmSuOa2u4ZfXw6+XzC4mThvn6qv7Y9N0OeL1eTL/jZspNck7JJN0553GcNugMLHz+JWzY8CUUJZI4mRr+kAd/+tNjdCt1TpF0x7FJjlAY3xUUwWwzI+gPUAgr4957ZtGJH/ZzWXBtZn+AgvIqrF2zESE5irDsTZxVwf7s8ucXoayiHB9/sgaz53x/qy2Tp+tJp2LERZeKAVBHWUvSIjgmyTG+uw0FJR0Q4aFoBF7OXB038sNhIp9gwYyxqCjdA7PFgjvubOh78IvL73oSOpWchBUffAiFCJS6Wj1GYXQZKt1e8DgpRia8+GOOHHEqoT0mTIYcicDpcMDj9eP+2XMO62scCqdMfwqjXQa8t2K1qEB78qm5jdo/JHxN4W7fAb3x6KPz8ceH7kvkN8T+0o04/4LBaVvZlQrHFjlIbpfkW2GwZyEnJ0dUkw8dNpxE8uMiAxulGfOehHdfLaKhOL5at4ZyGhkEA0Ug3+6H16MOI2gIXhAogP+s2ozPPtmREX5GMo4tchjiGDxjOiIhGaFQCBaLCUMGn0snfvzPLDpvDD4c2w+bt22HxezAxKvGHKQ9Nh8ow9k/HYKHH34KDzz4+0SnIIIiYfvm9Vj86t8zjhiMY4YcbO8HFdoQ9nPjmVVMgnL11dPE+JSjATuPHZ9Yiuqyrfhy/UYxkj5+0LpxCqaOugLlZRVwObOxd99Okbtuw78xgELeV95490eZtdbGMUOO2IGtuPz228UcG1yynU6HmGmnKWCn17RsyAnkVtogB2OYetP1lFtvXngA9dgpUzF4YD88s+B5vP76K4jFIvjyf1+gsrKWzqZn28nhkPnkEBo+iIsu/YXoqcW9vLhV9ZapdzVhaZXQdcEaeDatgdvtQ42f60waw4DVH32BnXt2wecLYuKVv8bs2Y/DbHdlpNZgZDw5eC6L2Oa1+PmvxsDhtAuT4nI1jcZIhsFkwKfzH8R/P1+LgDeA4eefS75FQ+dUomuKrU488MAfSXNlYcvmbYkzmYmMJ0eUHL2BV0ygUDOIoN8Lk9WEyZN/S79MK61N8xP5LlljpuGmEhsi0RjcNR6sXLlSPVkHCTuqqvDsc49ix45v8dCc2cIXylRkPDkuLXJi7MRx4FWqeZolVunSQVM9Ng1McSNmf7kF//3Px6gqr8A1N0xCLMJtv8kaJIYnn1iAQYPPFs9kSIORaz8WmUsO8jUCchBnXnODmObaYjKLSGHG9HsTFzQDKBpVTC6svfIsdDvlZHI6JfQ5rTtF0PVh6r6ybRShnE7REs8aaMK999+VOJN5yFhy8FSNozq1gdEmi25/ZpMJkUiUSurhG9eOBvzC2s15H599vFpMDheoTZ4bLIL+/QagY4cTxBFPIWm35eCDFT+s1TbdkJHkYEVtjIYxZPy1QFgmx1BGjEhx8y0z1AlemxlGs4INY4cil5xOox04qfOJlKsgEAhj3NiJ9FaNFDHZ6bl4ftEovvhiTRKBMgeZqTkoSjgtywFfuBZFJe1hJyGx3/djq8mPFBb6a//4cpTu+haFJSXIdmWJyCU/vwB5eXmkvSQxLTU3+JHygNlswX0ZaF4ykhxSxIexv7+ZSGJAWWmpaBS76Za7RM8ttd6j+UHyxspbf4G9e/di8NAhmPabm2GkULamxi00ho3CaofdiY94EpZoHFabkfKbcrRc8yPj5iHlEtrJZcToUT+Di0qqYjFi4pXT0LU3jzNt4com0grDiw3wdjsD554zCNl5uRQtecUcpzyT8e4d+9C5M/kfRiPlhellS+Qw300fzIwymXGaQ6rYjUvO7E3awk+C8MHj8aHbyb35jHpBCyJOoeqHOyuwedNW7NmzD8FgMHGGIqlAEIsWLRKT4/Ic54ocF3Ux1TVliSvSHxlFDlZy+cWd4CuvQLzKDZs5jrmPv0S/onUmOhHf6czHvy7tga3b9ol6N66h5eGWrOF4KmxZVlBQ2BZF7YpJe8h46aWXMqZiLKPIUfvuQgzqmAtz1AClogIWT1B0BWxdSBj4t09Rs38rFi9+V2gMXuynyl2BG6dOwdI3l4nKsAp63mA4glq/G7NmH0mP9dZDRpGjy2WT4A5R6BpTYIpH8dvnlgptUlcHSd5Tq9RH0vc+P3IwvP4gbA670Bw8ffbT8+aLPJk0hUKmJY87IIWjYu7TTEDaO6Qs7MjSuagp96LbnQ8hi3T3gGwD+hfl4f4po8nuu8S6KFGKCIR5sdghKRJkQ1zMxseRAw9MipPAeL0TdlpjsgwTqXxW/XJMXQkpQio/Tp8n2ollOCLCt5VgtNnFfU20NVvtQvhkz8R1wqzETZC5e4DZjNPPHglfoROjRv+czkmoqqpFz1N7oaggF2s/X4vs3CzRO81usWL6bfccYkWn9EKak0OB5/nbSRZZcEx8gEwILzZjRA9LDP97/FbwOgUkWZASEZEA/xSDFBNrpbBgtZ/GCw2zsBgKCae+NVUS41mIFuClNVjgPItflJck5b+IDIPVTKFoVEz2Irod0214RSUmnCRZxV2YgLFIFEHvbgx8+kP8dsatYpEf9j8WLHgaV1xxBXKzc+DMdhLxjKg4UI57Zv5RVPenM9KSHELIcRnhZX+E1RPGQ0s/wMz31wk1wkK22+L4ydkDYbNbqDQ7RXfACGkOLsksEBakkRjDDWJxMkFMBYtNXQOFF9vhanYrFVqeo8NsJLNEJLCSNuB1EVhDjDRGSYjky3Blhtko5knn0s7Ek8ysgSwIMcnEWixc+klT0X1tDhfefvlFLLd3xAUXDoPP64XdYcUJ7Ttg4+YtKCwsou+OwGKSMO3mGRTJqGNq0hVpSA6S2NZtiH6ygIRFAiKNkHXtwwiQamezYLPbxGI1LocF5wz9iTApZjOZAmEmSEykqk0mNWKIRkIiWjCTQKMmA0xMILY1CS3DkIzqIoG8QCAL+cvP1uKaCWNgd3JbTURoDzkUQyAcEOsTByhc9XhqUOv1iTYdr9cvrvP6ffAHZTjLD2BPfluMGnUpcvMdyMvNx5w5czH5uuuIKGSSCIVt8zDuV5NFmJvOSCty8KOUvvwg2sa8MHhDMJAZ6XndI9hN6lumsJVLMJdQkrpYXqtH145o376EPikRAeg/XcdqmydoYZJwxCjWkSUTwQLkZbf4O8RPtpq4ZYzyrKQFuF3Ej1goggIyKxOuv5Y0RP2E9LyitVjVmrQFE5RXgOSGPwabHPWc6r+wmTp91Qv42Sc+8j1Gitpb8oTEgj+BkB95eYXIdjkw6aopYs22dEZaRSvKPx5EScwHgy8g1lAzksnYZbQiJimiTygLWDwwDzcj7C+rRHlFtRiyGKbSzT3OFWKEED4VcxZMWI7ATxEDr9poJo0SJpNTRf5AZWU1wiTksnI3XUdmhUzIjq3fYsRlI8VgqFAkLO7H9+AxMFHWIqSaIkQGJgb7LhoxWKOoi+VQIjKuGno53NV7sHTpm2TmTGLJL/4sLz7IjYRsToQGS3OkDzn+cR/i4Qoo/gBMpCEMMSMck+6j0ktagvyFIBFGWAR6+QyFfI8Aqfz9FZWoqfXCQyU/Tn4GE4MFxwOgo+EQ/JRvdzqF/a/xekQzOq8UKZMJUEhzcCdk1jYhtwfnnjOUhGlGkEjBS4IyOYJ0D40kWmKSysJJJb+I/BeZ7sO9w7jHO3c4skRz8OqIfqgqD5AZVFtneeEf1lwc0ma58kRElO5IA3KQ0/j6LCghL2JlPhgNZhKwAVKbAgr7LGQiuFseCZK1QQI8ZUaMSiPHD8FgSISgwQD7Ah5UV7vF2ilU8FWHk7QF53P0EYmF6d4KcihKyCVfwGyxIScrV4SXX65dg1N6nUzXyOI4RhqGhc8+B4/SZ8JpW068xms0xgZLXT6UwcuDCmtjiGLP4MvgDJbjxb8vEuZQWwHb56uFzcqdjhMfSmO0CjlUaw34vfshv/AHGAJeKN4wrDwZilGtWs4fczdpDEmocW6bEGuyErRXyg/OJZVL8r7S/WomgQVgIp9DlHA5RBmy6JTDvbIcVodQ++yEcuQhE+ncVW5sX/81xo/7JRxZFConmv1ZePydPO6FE99XIg3Di/6q4IWLLaDAQ1zLicNcI91bknhWdTOeGT+KwlYvEUa9J2sQEzlHeXk55CO1ds3u4dEq5KDYAdjwORzLnoLByCVVJv+C1Cz5EkwEA0UePoOJ1HmEhKJGEayuuWSyzeaSynUbxnBcVH55vQF8te4bfLJ2I776egs2b/kWO/fugY9MCi/oxwSzORwU9lpFXQOHu5xsFGaGwn7kUCjcvVdPOOgal0NdyYnXnxXrxvJ1tLXTOQsJlBMLlrslWsxEAcki9pkkTEATPTdPX2mgELis3xkYVQy8ueRtOqc6wrW11eQ/OTNCc7R4tELlFcFl82Gv2i1MhYkcwb1VMg643QgFI9hdWgoP2XEeAlAbUVBRSzY/SGSgz7LG4XZP1i1sUpjZ/Ip5yxXSnM/n+dhO/7guQ6Ew1kgE43Gspe4ginLNGJzvpBMWVFR68FV+Ea66fix69ewFh9MGC92QSz47kcJnJBPBpoK7H8oKOaBkHoRg2fGlb+LKN3ZQY5SiYqS9gY5lRELkyJL5cXmqMXb6LPQ5qy8GDjwTp/bugcFnj0CXLt3SniAtTo7oK/fDSGYkHqPIQ3wzSZH7YYjHYLtMAiA17P3mKwR85CuEI3Sshojs9MlymEilahOOEBSeQZaF5KDSnZVHRoHOkVPJwmV/g30CYRYog/cVEiL/ZHZo+Z6iBZU0h6gso0cQvbgoJI2yOSHnhgnMITH3PGdh8hxgMXJmeHFjJgp/EWsyjlj4OcKUx3UqAdJ6Cvk0ISmI0+UAhr2/BePGXoaiohKMGzMJHTp04A+kNVqEHFzyorIX5mWPAeSQCZAk+KXWgc0J59HFIhytdCNQpq4MzREKl05eWpzrNzQnkJfpFmElJQM5eTw9tUQmwGK2kYXiynXVRJGUhdAZfH/umcVhJVeDyyxfIqqA6CxE9+PnksnZrHs1RCQKp/lQYoeZHGB2Tvm7tdfH2xhpCiM5sBJt/aEA4pQM5CiT14Tx/94AP2nJ2bNn41e/nCBWpEx3qG+sGcEvzeOuQOzZOylMraYXSBEDt2YQAXhVJJHojyQlFskR6pzVrcsBe14JrDYHbCRsCwnTSfvs+ZuoZFp4oX8SuJUEajOayazEYafiS8EiEUghk2KAi65xcQhJpZqXFrfSPl9rN5voPBkF0lI2Ul9OuqfLaoeLt1TacylCynKZkUPJZTci22FClsOCbPKL+Ho7idtmVOAyAU76LosSgUkOIoeey8ad3+neTvKjnPQMJr7eIOOdEd3RpqBYTA3BvkwmoNk1B9/eXVNDPsQ6vPXXeXC7qyncrEJ1TTUpER8iFIpymBdT2HEkAfJnKKlNWjyImZu7AAsRh3w8OEkROCkji3yJLHIoi7KsJGwD2uXlwmlXW1q5WjqbzvG1vNCfnWcSJIGxZjKRiTKR9xggx5b9CwNFIEFySk1cR8E92cl55e/ndhN2MIUpod+gbaNkUiThZ5hFTSyPhWUNY3YQPel+4YifqG4WJjEc4nCXvCNKPBH/wxt3YtK8JTj3p8MEydMdLWJWWGBc1+D3c0WV6rVz4nqE5OP61lKVVMkpEgkl9jliUdU5J1blnLRjPsfHbFK4VpI1FIeQcRIqh65yjK+LUcknhrEZI1XFPk2ITISJtJCoDSWHMubndpkomQefMG3BWj/2lu9FZUUNKsvLUF25H74aInc4SGZE3Io0lkrkLPrH5LZZJRRSlGNyGDDxzO7YS9HV+Q/9A926dxJkS3e0uEP6fUh+FO3lJec1Pi8cQoLmZCaDjxvnMZIJqGkDjWzaOS1fS9p5RvIxk1BDcp52bePr7OQoF7brKLaZgLQiR6Yj+VUm7ydrieT9dIdODh0p0ezRio7MhU4OHSmhk0NHSujk0JESOjl0pIRODh0poZNDR0ro5NCREjo5dKSETg4dKaGTQ0dK6OTQkRI6OXSkhE4OHSmhk0NHSujk0JESOjl0pADw/3y9f1AEujvVAAAAAElFTkSuQmCC";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Roost Laptop Stand".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if ("Nulaxy C3 Laptop Stand".equalsIgnoreCase(productName)) {
            try {
                String base64Image = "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";
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                BufferedImage image = javax.imageio.ImageIO.read(bis);
                bis.close();
                return image;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


        // Create a simple product image with text (in a real app, you'd use actual images)
        int width = 90;
        int height = 90;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        
        // Draw background
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(25, 118, 210), 
            width, height, new Color(0, 150, 136)
        );
        g2.setPaint(gradient);
        g2.fillRoundRect(0, 0, width, height, 20, 20);
        
        // Draw product name
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Split product name if too long
        String[] words = productName.split(" ");
        if (words.length > 2) {
            String line1 = words[0] + " " + (words.length > 1 ? words[1] : "");
            String line2 = productName.substring(line1.length()).trim();
            
            FontMetrics fm = g2.getFontMetrics();
            int x = (width - fm.stringWidth(line1)) / 2;
            int y = height / 2 - 10;
            g2.drawString(line1, x, y);
            
            x = (width - fm.stringWidth(line2)) / 2;
            y = height / 2 + 15;
            g2.drawString(line2, x, y);
        } else {
            FontMetrics fm = g2.getFontMetrics();
            int x = (width - fm.stringWidth(productName)) / 2;
            int y = height / 2 + 5;
            g2.drawString(productName, x, y);
        }
        
        g2.dispose();
        return image;

        
    }

    private void initializeSpecifications() {
        // Keyboards (Wired / General)
        productSpecifications.put("Logitech G Pro Keyboard",
                "Switch Type: GX Blue Clicky Mechanical\n" +
                "Connectivity: Wired USB\n" +
                "Lighting: RGB Lightsync\n" +
                "Key Rollover: 26-Key Anti-Ghosting\n" +
                "Build: Compact Tenkeyless (TKL)");
        productSpecifications.put("Razer Huntsman Keyboard Mini", // Corrected name
                "Switch Type: Razer Optical Switch\n" +
                "Connectivity: Wired USB-C\n" +
                "Lighting: Chroma RGB\n" +
                "Size: 60% Compact Layout\n" +
                "Durability: Up to 100M Keystrokes");
        productSpecifications.put("Corsair K70 Keyboard",
                "Switch Type: Cherry MX Red\n" +
                "Connectivity: Wired USB\n" +
                "Lighting: Dynamic Per-Key RGB\n" +
                "Frame: Aircraft-Grade Aluminum\n" +
                "Extras: Dedicated Media Controls, Wrist Rest");
        productSpecifications.put("SteelSeries Apex Pro Keyboard",
                "Switch Type: OmniPoint Adjustable Mechanical\n" +
                "Connectivity: Wired USB\n" +
                "Lighting: Per-Key RGB\n" +
                "Display: OLED Smart Display\n" +
                "Features: Adjustable Actuation, Magnetic Wrist Rest");
        productSpecifications.put("HyperX Alloy Origins Keyboard",
                "Switch Type: HyperX Red Mechanical\n" +
                "Connectivity: Wired USB-C\n" +
                "Lighting: RGB with Custom Effects\n" +
                "Build: Aircraft-Grade Aluminum Body\n" +
                "Size: Full Layout");

        // Wireless Keyboards
        productSpecifications.put("Logitech MX Keys",
                "Connectivity: Bluetooth / USB Receiver\n" +
                "Battery: Up to 10 Days (Rechargeable)\n" +
                "Features: Smart Backlit Keys, Multi-Device Pairing\n" +
                "Layout: Full-Size with Numpad");
        productSpecifications.put("Microsoft Surface Keyboard",
                "Connectivity: Bluetooth 4.0\n" +
                "Battery: Up to 12 Months (AAA)\n" +
                "Design: Low-Profile, Quiet Typing\n" +
                "Compatibility: Windows / macOS");
        productSpecifications.put("Apple Magic Keyboard",
                "Connectivity: Bluetooth / Lightning Charge\n" +
                "Battery: Rechargeable (Lasts ~1 Month per Charge)\n" +
                "Layout: Scissor Mechanism, Low Travel Keys\n" +
                "Compatibility: macOS / iOS");
        productSpecifications.put("Keychron K2 Wireless Keyboard",
                "Switch Type: Gateron Red / Blue / Brown\n" +
                "Connectivity: Bluetooth / Wired USB-C\n" +
                "Layout: Compact 75%\n" +
                "Battery: 4000mAh, Up to 72 Hours Use\n" +
                "Lighting: White or RGB");
        productSpecifications.put("Razer Pro Type Ultra Keyboard",
                "Switch Type: Razer Yellow Mechanical\n" +
                "Connectivity: Bluetooth / 2.4GHz / USB-C\n" +
                "Battery: Up to 200 Hours (w/o Backlight)\n" +
                "Lighting: White LED\n" +
                "Features: Noise-Dampening Foam, Soft-Touch Coating");

        // Wireless Mouse
        productSpecifications.put("Logitech MX Master 3S Mouse",
                "Sensor: 8,000 DPI Darkfield\n" +
                "Connectivity: Bluetooth / USB Receiver\n" +
                "Battery: Up to 70 Days\n" +
                "Features: MagSpeed Scroll Wheel, Multi-Device Control");
        productSpecifications.put("Razer Viper Ultimate Mouse",
                "Sensor: Focus+ Optical, 20,000 DPI\n" +
                "Connectivity: 2.4GHz Wireless / Wired\n" +
                "Weight: 74g\n" +
                "Battery: Up to 70 Hours\n" +
                "Lighting: Chroma RGB");
        productSpecifications.put("Corsair Dark Core RGB Pro Mouse",
                "Sensor: 18,000 DPI Optical\n" +
                "Connectivity: Wireless / USB / Bluetooth\n" +
                "Battery: Up to 50 Hours\n" +
                "Lighting: Customizable RGB Zones");
        productSpecifications.put("ASUS ROG Keris Wireless Mouse",
                "Sensor: 16,000 DPI Optical\n" +
                "Connectivity: 2.4GHz / Bluetooth / Wired\n" +
                "Weight: 79g\n" +
                "Battery: Up to 78 Hours\n" +
                "Features: Swappable Switches, RGB Lighting");
        productSpecifications.put("HyperX Pulsefire Dart Mouse",
                "Sensor: Pixart 3389, 16,000 DPI\n" +
                "Connectivity: Wireless / Wired\n" +
                "Battery: Up to 50 Hours\n" +
                "Charging: Qi Wireless Compatible\n" +
                "Lighting: RGB");

        // Laptop Stands
        productSpecifications.put("Rain Design mStand (Laptop Stand)",
                "Material: Aluminum\n" +
                "Height: 6 Inches\n" +
                "Compatibility: 11–17” Laptops\n" +
                "Features: Cable Management Hole, Heat Dissipation");
        productSpecifications.put("Twelve South Curve Stand (Laptop Stand)",
                "Material: Aluminum\n" +
                "Design: Curved Open Structure\n" +
                "Compatibility: MacBook & Laptops up to 17”\n" +
                "Features: Improved Airflow");
        productSpecifications.put("MOFT Z Stand (Laptop Stand)",
                "Material: PU + Fiberglass\n" +
                "Adjustable Heights: 25°, 45°, 60°, 90°\n" +
                "Foldable: Yes\n" +
                "Weight: 890g");
        productSpecifications.put("Roost Laptop Stand",
                "Material: Reinforced Nylon & Carbon Fiber\n" +
                "Adjustable Height: 6–12 Inches\n" +
                "Foldable: Ultra Portable\n" +
                "Compatibility: All Laptop Sizes");
        productSpecifications.put("Nulaxy C3 Laptop Stand",
                "Material: Aluminum Alloy\n" +
                "Adjustable: Yes (Tilt & Height)\n" +
                "Compatibility: 10–17” Laptops\n" +
                "Features: Ventilated Base");

        // Monitors
        productSpecifications.put("Dell Ultrasharp U2721DE Monitor",
                "Screen Size: 27”\n" +
                "Resolution: QHD (2560x1440)\n" +
                "Panel: IPS\n" +
                "Refresh Rate: 60Hz\n" +
                "Connectivity: USB-C, HDMI, DisplayPort");
        productSpecifications.put("ASUS ProArt PA278QV Monitor",
                "Screen Size: 27”\n" +
                "Resolution: QHD (2560x1440)\n" +
                "Panel: IPS, 100% sRGB / Rec.709\n" +
                "Refresh Rate: 75Hz\n" +
                "Ports: HDMI, DisplayPort, Mini DP, USB Hub");
        productSpecifications.put("LG UltraGear 27GN950 Monitor",
                "Screen Size: 27”\n" +
                "Resolution: 4K UHD (3840x2160)\n" +
                "Panel: Nano IPS\n" +
                "Refresh Rate: 144Hz\n" +
                "Features: G-Sync / FreeSync Compatible");
        productSpecifications.put("Samsung Odyssey G7 Monitor",
                "Screen Size: 27” / 32” (Curved)\n" +
                "Resolution: QHD (2560x1440)\n" +
                "Panel: VA 1000R Curve\n" +
                "Refresh Rate: 240Hz\n" +
                "Response Time: 1ms");
        productSpecifications.put("Acer Predator XB273K Monitor",
                "Screen Size: 27”\n" +
                "Resolution: 4K UHD (3840x2160)\n" +
                "Panel: IPS\n" +
                "Refresh Rate: 144Hz\n" +
                "Features: G-Sync, HDR400");

        // Headphones
        productSpecifications.put("Sony WH-1000XM4 Headphones",
                "Type: Wireless Over-Ear\n" +
                "Noise Cancellation: Active (ANC)\n" +
                "Battery: 30 Hours\n" +
                "Features: Touch Controls, Multi-Device Pairing");
        productSpecifications.put("Bose QuietComfort 45 Headphones",
                "Type: Wireless Over-Ear\n" +
                "Noise Cancellation: Active (ANC)\n" +
                "Battery: 24 Hours\n" +
                "Features: Aware Mode, Lightweight Design");
        productSpecifications.put("Sennheiser HD 660 S Headphones",
                "Type: Open-Back Audiophile\n" +
                "Impedance: 150 Ohms\n" +
                "Frequency: 10Hz–41kHz\n" +
                "Connectivity: Wired (3.5mm / 6.3mm)");
        productSpecifications.put("Audio-Technica ATH-M50x Headphones",
                "Type: Closed-Back Studio Monitor\n" +
                "Frequency Response: 15Hz–28kHz\n" +
                "Connectivity: Wired\n" +
                "Drivers: 45mm Dynamic");
        productSpecifications.put("Beyerdynamic DT 990 Pro Headphones",
                "Type: Open-Back Studio\n" +
                "Impedance: 250 Ohms\n" +
                "Frequency Response: 5Hz–35kHz\n" +
                "Comfort: Soft Velour Pads");

        // USB Flash Drives
        productSpecifications.put("Corsair 128GB Flash Voyager USB Drive",
                "Capacity: 128GB\n" +
                "Interface: USB 3.0\n" +
                "Durability: Shock-Resistant Rubber Housing\n" +
                "Speed: Up to 200MB/s");
        productSpecifications.put("Verbatim 128GB PinStripe USB Drive",
                "Capacity: 128GB\n" +
                "Interface: USB 3.2 Gen 1\n" +
                "Design: Retractable Connector\n" +
                "Speed: Up to 100MB/s");
        productSpecifications.put("Lexar 128GB JumpDrive M400 USB 3.2 Gen 1 Flash Drive",
                "Capacity: 128GB\n" +
                "Interface: USB 3.2 Gen 1\n" +
                "Material: Metal\n" +
                "Speed: Up to 150MB/s");
        productSpecifications.put("Patriot 128GB Supersonic Rage USB Drive",
                "Capacity: 128GB\n" +
                "Interface: USB 3.2 Gen 1\n" +
                "Housing: Rubberized Shockproof\n" +
                "Speed: Up to 180MB/s");
        productSpecifications.put("HP 128GB x796w USB Drive",
                "Capacity: 128GB\n" +
                "Interface: USB 3.1 Gen 1\n" +
                "Design: Metallic with Keyhole\n" +
                "Speed: Up to 120MB/s");
    }

    private void showProductDetailsDialog(String productName) {
        double price = productPrices.getOrDefault(productName, 0.0);
        int stock = productStocks.getOrDefault(productName, 0);
        String seller = getSellerForProduct(productName);
        String location = productLocations.getOrDefault(productName, "N/A");
        String specs = productSpecifications.getOrDefault(productName, "No specifications available for this product.");
        Image image = createProductImage(productName);

        ProductDetailsDialog detailsDialog = new ProductDetailsDialog(this, productName, price, stock, seller, location, specs, image);
        detailsDialog.setVisible(true);
    }


    public String getSellerForProduct(String productName) {
        for (Map.Entry<String, String> entry : brandSellers.entrySet()) {
            if (productName.startsWith(entry.getKey())) {
                return entry.getValue();
            }
        }
        // Return a default seller name if no brand match is found
        return "Third-party Seller";
    }


    // Public method to allow SettingsDialog to toggle dark mode
    public void toggleDarkMode() {
        darkMode = !darkMode;
        applyTheme();
        // You might need to update the toggle button text/icon in SettingsDialog
    }

    // Public getter for darkMode state
    public boolean isDarkMode() {
        return darkMode;
    }

    private void applyTheme() {
        Color fg = darkMode ? Color.WHITE : new Color(66, 66, 66); // Medium gray text
        Color cardBg = darkMode ? new Color(70, 70, 70, 200) : new Color(255, 252, 235); // Warm cream
        Color accentColor = new Color(230, 81, 0); // Softer orange accent

        gradientBackground.setColors(
            darkMode ? new Color(30, 30, 30) : new Color(255, 248, 225),
            darkMode ? new Color(50, 50, 50) : new Color(255, 241, 199)
        );

        applyThemeToComponent(gradientBackground, fg, cardBg, accentColor);

        repaint();
}

    public void performCheckout(List<Object[]> itemsToCheckout) {
        if (itemsToCheckout.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty. Add items before checkout.");
            return;
        }
        
        // --- Address Validation ---
        // Check if the user has at least one saved address before proceeding.
        if (UserDataManager.getSavedAddresses().isEmpty()) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Please add a delivery address in your Profile before placing an order.\n\nWould you like to go to your Profile now?",
                    "Address Required",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                // Open the profile screen for the user to add an address.
                new ProfileScreen(customerName);
                dispose(); // Close the main window to avoid confusion
            }
            return; // Stop the checkout process
        }

        int option = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to confirm the order?", "Confirm Order",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            int orderID = orderCounter++;

            // Select Payment Method 
            String[] paymentOptions = {"Cash on Delivery", "eWallet", "Credit Card"};
            String selectedMethod = (String) JOptionPane.showInputDialog(
                this,
                "Choose Payment Method:",
                "Payment",
                JOptionPane.PLAIN_MESSAGE,
                null,
                paymentOptions,
                paymentOptions[0]
            );
            if (selectedMethod == null) return;

            double shippingFee = 0.0;
            StringBuilder paymentDetails = new StringBuilder();

            switch (selectedMethod) {
                case "Cash on Delivery":
                    shippingFee = 50.00;
                    paymentDetails.append("Payment Method: Cash on Delivery\n");
                    break;

                case "eWallet":
                    // ... (eWallet logic remains the same)
                    shippingFee = 40.00;
                    paymentDetails.append("Payment Method: eWallet\n");
                    break;

                case "Credit Card":
                    JTextField cardNumberField = new JTextField(16);
                    ((AbstractDocument) cardNumberField.getDocument()).setDocumentFilter(new NumericDocumentFilter(16));
                    JTextField expiryField = new JTextField(5); // MM/YY
                    ((AbstractDocument) expiryField.getDocument()).setDocumentFilter(new ExpiryDateDocumentFilter());
                    JPasswordField cvvField = new JPasswordField(4);
                    ((AbstractDocument) cvvField.getDocument()).setDocumentFilter(new NumericDocumentFilter(4));

                    JPanel cardPanel = new JPanel(new GridLayout(0, 2, 5, 5));
                    cardPanel.add(new JLabel("Card Number:"));
                    cardPanel.add(cardNumberField);
                    cardPanel.add(new JLabel("Expiry (MM/DD/YY):"));
                    cardPanel.add(expiryField);
                    cardPanel.add(new JLabel("CVV:"));
                    cardPanel.add(cvvField);

                    boolean cardDetailsValid = false;
                    while (!cardDetailsValid) {
                        int cardResult = JOptionPane.showConfirmDialog(this, cardPanel, "Enter Credit Card Details", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                        if (cardResult != JOptionPane.OK_OPTION) {
                            return; // User cancelled the checkout process
                        }

                        String cardNumber = cardNumberField.getText();
                        String expiry = expiryField.getText();
                        String cvv = new String(cvvField.getPassword());

                        // Basic validation
                        if (cardNumber.length() < 15 || cardNumber.length() > 16) {
                            JOptionPane.showMessageDialog(this, "Please enter a valid 16-digit card number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                        } else if (!expiry.matches("(0[1-9]|1[0-2])/[0-9]{2}")) {
                            JOptionPane.showMessageDialog(this, "Please enter a valid expiry date in MM/DD/YY format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                        } else if (cvv.length() < 3 || cvv.length() > 4) {
                            JOptionPane.showMessageDialog(this, "Please enter a valid 3 or 4-digit CVV.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                        } else {
                            cardDetailsValid = true;
                            shippingFee = 25.00;
                            String maskedCardNumber = "**** **** **** " + cardNumber.substring(12);
                            paymentDetails.append("Payment Method: Credit Card\n");
                            paymentDetails.append("Card Used: ").append(maskedCardNumber).append("\n");
                        }
                    }
                    break;
            }
            
            // Collect delivery info
            JComboBox<String> addressDropdown = new JComboBox<>();

            List<String> savedAddresses = UserDataManager.getSavedAddresses();
            for (String addr : savedAddresses) {
                if (addr.contains("(Default)")) {
                    addressDropdown.insertItemAt(addr, 0);
                } else {
                    addressDropdown.addItem(addr);
                }
            }
            addressDropdown.setSelectedIndex(0);

            JComboBox<String> countryDropdown = new JComboBox<>(new String[]{
                "Philippines (+63)", "United States (+1)", "United Kingdom (+44)",
                "Canada (+1)", "Australia (+61)"
            });

            JTextField contactField = new JTextField(10);
            ((AbstractDocument) contactField.getDocument()).setDocumentFilter(new NumericDocumentFilter(10));

                JPanel infoPanel = new JPanel(new GridLayout(5, 1));
                infoPanel.add(new JLabel("Select Delivery Address:"));
                infoPanel.add(addressDropdown);
                infoPanel.add(new JLabel("Select Country:"));
                infoPanel.add(countryDropdown);
                infoPanel.add(new JLabel("Enter Contact Number:"));
                infoPanel.add(contactField);

            String customerAddress = null;
            String customerContact = null;

            while (true) {
                int infoResult = JOptionPane.showConfirmDialog(this, infoPanel, "Delivery Info", JOptionPane.OK_CANCEL_OPTION);
                if (infoResult != JOptionPane.OK_OPTION) return;

                customerAddress = (String) addressDropdown.getSelectedItem();
                customerContact = contactField.getText().trim();
                contactField.setBackground(Color.WHITE);
                
                String selectedCountry = (String) countryDropdown.getSelectedItem();
                String countryCode = selectedCountry.replaceAll(".*\\((\\+\\d+)\\).*", "$1");

                if (customerAddress.isEmpty() || customerContact.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill in both address and contact number.");
                    continue;
                }

                if (selectedCountry.startsWith("Philippines") && (customerContact.length() != 10 || !customerContact.startsWith("9"))) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid 10-digit PH number starting with '9'.");
                    contactField.setBackground(new Color(255, 204, 204));
                    continue;
                } else if (!selectedCountry.startsWith("Philippines") && customerContact.length() < 7) { // Generic validation for others
                    JOptionPane.showMessageDialog(this, "Please enter a valid contact number.");
                    contactField.setBackground(new Color(255, 204, 204));
                    continue;
                }

                customerContact = countryCode + customerContact;

                break;
            }

            // Build receipt 
            StringBuilder receipt = new StringBuilder();
            receipt.append("🧾 Receipt\n-------------------------\n");
            receipt.append("Order ID: #").append(orderID).append("\n\n");

            double total = 0.0;
            for (Object[] item : itemsToCheckout) {
                String product = (String) item[1];
                int qty = (int) item[2];
                String priceStr = ((String) item[3]).replace("₱ ", "").replace(",", "");
                double price = Double.parseDouble(priceStr);
                double subtotal = qty * price;
                receipt.append(product).append(" x").append(qty).append(" = ₱ ").append(formatCurrency(subtotal)).append("\n");
                total += subtotal;
            }

            receipt.append("-------------------------\n");
            receipt.append("Customer: ").append(customerName).append("\n");
            receipt.append("Address: ").append(customerAddress).append("\n");
            receipt.append("Contact No.: ").append(customerContact).append("\n\n");
            receipt.append(paymentDetails.toString());
            
            total += shippingFee;
            receipt.append("Shipping Fee: ₱ ").append(String.format("%.2f", shippingFee)).append("\n\n");
            receipt.append("Total (with shipping) : ₱ ").append(formatCurrency(total)).append("\n");

            LocalDateTime orderTime = LocalDateTime.now(ZoneId.of("Asia/Manila"));
            LocalDateTime arrivalTime = orderTime.plusMinutes(5);
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            String orderDateStr = formatter.format(orderTime);
            String estimatedArrival = formatter.format(arrivalTime);

            receipt.append("Order Date: ").append(orderDateStr).append("\n");
            receipt.append("Estimated Arrival: ").append(estimatedArrival).append("\n\n");
            receipt.append("Thank you for your purchase! 🎉");

            // Add both ORDER_DATE and ARRIVAL to the history entry for easy parsing
            orderHistory.add("ORDER_DATE: " + orderDateStr + "\n" + "ARRIVAL: " + estimatedArrival + "\n" + receipt.toString());
            saveOrderHistory();

            JTextArea receiptArea = new JTextArea(receipt.toString());
            receiptArea.setEditable(false);
            receiptArea.setFont(new Font("Consolas", Font.PLAIN, 14));
            receiptArea.setMargin(new Insets(15, 15, 15, 15));
            
            JOptionPane.showMessageDialog(this, new JScrollPane(receiptArea), "Receipt", JOptionPane.INFORMATION_MESSAGE);
            
            JLabel successLabel = new JLabel("✅ Order Placed Successfully!");
            successLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            JOptionPane.showMessageDialog(this, successLabel, "Success", JOptionPane.PLAIN_MESSAGE);
        }
    }

private void applyThemeToComponent(Component comp, Color fg, Color bg, Color accent) {
    if (comp instanceof JPanel) {
        JPanel panel = (JPanel) comp;
        panel.setOpaque(false);
        for (Component child : panel.getComponents()) {
            applyThemeToComponent(child, fg, bg, accent);
        }
    } else if (comp instanceof JLabel) {
        JLabel label = (JLabel) comp;
        label.setForeground(label.getText().startsWith("Total:") ? accent : fg);
    } else if (comp instanceof JButton) {
        JButton button = (JButton) comp;
        if (!button.equals(darkModeToggle) && !(button instanceof RoundedIconButton)) {
            button.setBackground(accent);
            button.setForeground(Color.WHITE);
        }
    } else if (comp instanceof JScrollPane) {
        JScrollPane scrollPane = (JScrollPane) comp;
        scrollPane.getViewport().setOpaque(false);
    } else {
        comp.setForeground(fg);
    }
}

    private void refreshUI() {
        SwingUtilities.invokeLater(() -> {
            getContentPane().revalidate();
            getContentPane().repaint();
        });
    }

    
    private String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance();
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
        return formatter.format(amount);
    }
    
    private String extractField(String entry, String fieldTag) {
        int start = entry.indexOf(fieldTag);
        if (start == -1) return "";
        int end = entry.indexOf("\n", start);
        return entry.substring(start + fieldTag.length(), end).trim();
    }
    
    private void showOrderInfoDialog() {
        if (orderHistory.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No orders available to manage.");
            return;
        }
        orderHistory.sort((a, b) -> {
            String arrivalA = extractField(a, "ARRIVAL:");
            String arrivalB = extractField(b, "ARRIVAL:");

            try {
                LocalDateTime dateA = LocalDateTime.parse(arrivalA);
                LocalDateTime dateB = LocalDateTime.parse(arrivalB);
                return dateA.compareTo(dateB);
            } catch (Exception ex) {
                return 0;
            }
        });
  
        JDialog dialog = new JDialog(this, "🧾 Your Orders", true);
        dialog.setSize(650, 500);
        dialog.setSize(1000, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel gridPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        gridPanel.setOpaque(false);

        JPanel containerPanel = new JPanel(new BorderLayout());
        containerPanel.setOpaque(false);
        containerPanel.add(gridPanel, BorderLayout.CENTER);

        for (int i = 0; i < orderHistory.size(); i++) {
            final int index = i;

            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            card.setBackground(new Color(255, 255, 255, 150));
            card.setOpaque(true);

            // --- Add Status Label based on Arrival Time ---
            String arrivalTime = extractField(orderHistory.get(i), "ARRIVAL:");
            String currentStatus = "🚚 In Transit";
            Color statusColor = new Color(25, 118, 210); // Blue for in transit
            try {
                java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                LocalDateTime arrivalDateTime = LocalDateTime.parse(arrivalTime.trim(), formatter);
                if (LocalDateTime.now(ZoneId.of("Asia/Manila")).isAfter(arrivalDateTime)) {
                    currentStatus = "✅ Delivered";
                    statusColor = new Color(76, 175, 80); // Green for delivered
                }
            } catch (Exception e) {
                // If parsing fails, just keep the default status
            }

            JLabel statusLabel = new JLabel("Status: " + currentStatus);
            statusLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));
            statusLabel.setForeground(statusColor);
            statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(statusLabel);

            JTextArea orderDetails = new JTextArea(orderHistory.get(i));
            orderDetails.setEditable(false);
            orderDetails.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            orderDetails.setBackground(new Color(255, 255, 255, 0));
            orderDetails.setMargin(new Insets(5, 5, 5, 5));

            // Check if the order is already canceled
            boolean isCanceled = orderHistory.get(i).startsWith("STATUS: Canceled");
            if (isCanceled) {
                card.setBackground(new Color(255, 235, 238, 150)); // Light red background for canceled orders
            }

            JButton cancelBtn = new ModernButton("Cancel This Order", new Color(244, 67, 54));
            cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));

            cancelBtn.addActionListener(cancelEvent -> {
                int confirm = JOptionPane.showConfirmDialog(dialog,
                    "Are you sure you want to cancel this order?",
                    "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    // Parse the order to return items to stock
                    if (orderHistory.get(index).startsWith("STATUS: Canceled")) {
                        JOptionPane.showMessageDialog(dialog, "This order has already been canceled.");
                        return;
                    }

                    String orderText = orderHistory.get(index);
                    String[] lines = orderText.split("\n");
                    
                    for (String line : lines) {
                        if (line.contains(" x") && line.contains(" = ₱ ")) {
                            try {
                                String productName = line.substring(0, line.indexOf(" x")).trim();
                                int quantity = Integer.parseInt(line.substring(line.indexOf("x") + 1, line.indexOf(" = ₱ ")).trim());
                                
                                // Return items to stock
                                if (productStocks.containsKey(productName)) {
                                    productStocks.put(productName, productStocks.get(productName) + quantity);
                                }
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        }
                    }
                    
                    // Mark the order as canceled instead of removing it
                    String canceledOrder = "STATUS: Canceled\n" + orderText;
                    orderHistory.set(index, canceledOrder);

                    saveOrderHistory();
                    updateProductStocks();
                    JOptionPane.showMessageDialog(dialog, "✅ Order cancelled successfully. Items returned to stock.");
                    dialog.dispose();
                    showOrderInfoDialog();
                }
            });

            if (isCanceled) {
                cancelBtn.setText("Order Canceled");
                cancelBtn.setEnabled(false);
                cancelBtn.setBackground(Color.GRAY);
            }

            card.add(orderDetails);
            card.add(Box.createVerticalStrut(10));

            // Only show the cancel button if the order is not yet delivered.
            if (!currentStatus.equals("✅ Delivered")) {
                // --- Disable cancel button if order is older than 1 day ---
                String orderDateStr = extractField(orderHistory.get(i), "ORDER_DATE:");
                if (!isCanceled && !orderDateStr.isEmpty()) {
                    try {
                        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                        LocalDateTime orderDateTime = LocalDateTime.parse(orderDateStr.trim(), formatter);
                        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Manila"));

                        // If the order was placed more than 24 hours ago
                        if (orderDateTime.plusDays(1).isBefore(now)) {
                            cancelBtn.setEnabled(false);
                            cancelBtn.setToolTipText("Orders cannot be canceled after 24 hours.");
                            cancelBtn.setBackground(Color.GRAY);
                        }

                    } catch (java.time.format.DateTimeParseException ex) {
                        // If date parsing fails, conservatively disable cancellation
                        cancelBtn.setEnabled(false);
                        cancelBtn.setToolTipText("Cannot determine order age.");
                    }
                }
                card.add(cancelBtn);
            }
            gridPanel.add(card);
        }

        JScrollPane scrollPane = new JScrollPane(containerPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                
                // Customize some UI defaults
                UIManager.put("OptionPane.background", new Color(240, 240, 240));
                UIManager.put("Panel.background", new Color(240, 240, 240));
                UIManager.put("Button.background", new Color(25, 118, 210));
                UIManager.put("Button.foreground", Color.BLACK);
                UIManager.put("Button.focus", new Color(150, 150, 150));
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LoginScreen();
        });
    }

    void setUserProfile(String name, String email, String address) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    void showMainMenu() {
        this.setVisible(true); // Simply make the main window visible again
    }
}

class CartDialog extends JDialog {
    private DefaultTableModel tableModel;
    private JTable cartTable;
    private JLabel totalLabel;
    private JCheckBox selectAllCheckbox;
    private Map<String, Double> productPrices;
    private Map<String, Integer> productStocks;
    private Runnable stockUpdater;
    private Runnable cartBadgeUpdater;
    private EcommerceSystem parentFrame;

    public CartDialog(JFrame parent, DefaultTableModel model, Map<String, Double> prices, Map<String, Integer> stocks, Runnable onStockUpdate, Runnable onBadgeUpdate) {
        super(parent, "🛒 Your Shopping Cart", true);
        this.tableModel = model;
        this.cartBadgeUpdater = onBadgeUpdate;
        this.productPrices = prices;
        this.tableModel = model; 
        this.productPrices = prices; 
        this.productStocks = stocks;
        this.stockUpdater = onStockUpdate;
        if (parent instanceof EcommerceSystem) {
            this.parentFrame = (EcommerceSystem) parent;
        }

        setSize(700, 550);
        setSize(1000, 700);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // --- Top Panel with Select All ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        selectAllCheckbox = new JCheckBox("Select All");
        topPanel.add(selectAllCheckbox, BorderLayout.WEST);

        // --- Cart Table ---
        cartTable = new JTable(tableModel);
        cartTable.setRowHeight(30);
        cartTable.setShowGrid(false);
        cartTable.setRowHeight(50);
        cartTable.setIntercellSpacing(new Dimension(0, 0));
        cartTable.getColumnModel().getColumn(0).setMaxWidth(50); // Checkbox column
        cartTable.getColumnModel().getColumn(1).setMaxWidth(60); // Image column 
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(250); // Product column
        cartTable.getColumnModel().getColumn(3).setMaxWidth(100); // Qty column
        cartTable.getColumnModel().getColumn(3).setCellRenderer(new QuantityCellRenderer()); // Keep this line
        cartTable.getColumnModel().getColumn(3).setCellEditor(new QuantityCellEditor(stocks, productPrices, onStockUpdate, onBadgeUpdate));
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(120); // Make qty column wider for buttons

        // Align the "Qty" column to the left
        javax.swing.table.DefaultTableCellRenderer leftRenderer = new javax.swing.table.DefaultTableCellRenderer(); // This can be removed if not used elsewhere
        leftRenderer.setHorizontalAlignment(JLabel.LEFT);
        cartTable.getColumnModel().getColumn(2).setCellRenderer(leftRenderer);


        JScrollPane tableScrollPane = new JScrollPane(cartTable);
        tableScrollPane.setBorder(BorderFactory.createEmptyBorder());

        // --- Bottom Panel with Controls ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setPreferredSize(new Dimension(getWidth(), 100));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JButton checkoutButton = new ModernButton("✅ Checkout", new Color(76, 175, 80));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.add(checkoutButton);

        totalLabel = new JLabel("Total (0 items): ₱ 0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalLabel.setForeground(new Color(25, 118, 210));

        bottomPanel.add(totalLabel, BorderLayout.WEST);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        // --- Add components to dialog ---
        add(topPanel, BorderLayout.NORTH);
        add(tableScrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- Action Listeners ---
        tableModel.addTableModelListener(e -> updateTotal());

        selectAllCheckbox.addActionListener(e -> {
            boolean isSelected = selectAllCheckbox.isSelected();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                tableModel.setValueAt(isSelected, i, 0);
            }
        });

        checkoutButton.addActionListener(e -> {
            List<Object[]> itemsToCheckout = new ArrayList<>();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if ((boolean) tableModel.getValueAt(i, 0)) {
                    itemsToCheckout.add(new Object[]{
                        tableModel.getValueAt(i, 0),
                        tableModel.getValueAt(i, 2), // Product name
                        tableModel.getValueAt(i, 3), // Quantity
                        tableModel.getValueAt(i, 4) // Price is now at index 4
                    });
                }
            }

            if (itemsToCheckout.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select items to checkout.", "No Items Selected", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (parentFrame != null) {
                parentFrame.performCheckout(itemsToCheckout);
                // Remove checked-out items from the cart table after successful checkout
                for (int i = tableModel.getRowCount() - 1; i >= 0; i--) {
                    if ((boolean) tableModel.getValueAt(i, 0)) {
                        tableModel.removeRow(i);
                    }
                }
                cartBadgeUpdater.run(); // Update cart badge
                parentFrame.saveCart(); // Save the cart after items are removed
            }
            dispose(); // Close the cart dialog
        });

        updateTotal(); // Initial calculation
        setVisible(true);
    }

    private void updateTotal() {
        double total = 0.0;
        int selectedItemCount = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            boolean isSelected = (boolean) tableModel.getValueAt(i, 0);
            if (isSelected) {
                int qty = (int) tableModel.getValueAt(i, 3); // Qty is at index 3
                String priceStr = ((String) tableModel.getValueAt(i, 4)).replace("₱ ", "").replace(",", ""); // Price is at index 4
                double price = Double.parseDouble(priceStr);
                total += qty * price;
                selectedItemCount++;
            }
        }
        totalLabel.setText(String.format("Total (%d items): ₱ %s", selectedItemCount, formatCurrency(total)));

        // Update "Select All" checkbox state
        if (tableModel.getRowCount() > 0 && selectedItemCount == tableModel.getRowCount()) {
            selectAllCheckbox.setSelected(true);
        } else {
            selectAllCheckbox.setSelected(false);
        }
    }

    private String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance();
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
        return formatter.format(amount);
    }
}

class GradientPanel extends JPanel {
    private Color color1 = new Color(230, 240, 255);
    private Color color2 = new Color(200, 220, 255);

    public void setColors(Color c1, Color c2) {
        this.color1 = c1;
        this.color2 = c2;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }
}

class RoundedPanel extends JPanel {
    private int cornerRadius;

    public RoundedPanel(int radius) {
        super();
        this.cornerRadius = radius;
        setOpaque(false); // We will paint our own background
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Paint background
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

        // Paint border
        g2.setColor(new Color(230, 230, 230)); // Light gray border color
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
        g2.dispose();
    }
}

class GradientCartButton extends RoundedIconButton {
    private EcommerceSystem parentFrame;
    private int itemCount = 0;

    public GradientCartButton(String icon, String text, EcommerceSystem parent) {
        super(icon, text);
        this.parentFrame = parent;
        setForeground(Color.BLACK); // Ensure icon is always visible
    }

    public void setItemCount(int count) {
        if (this.itemCount != count) {
            this.itemCount = count;
            repaint(); // Repaint the button to show the new count
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Define gradient colors based on the parent frame's theme
        Color color1 = parentFrame.isDarkMode() ? new Color(30, 30, 30) : new Color(255, 248, 225);
        Color color2 = parentFrame.isDarkMode() ? new Color(50, 50, 50) : new Color(255, 241, 199);

        GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
        g2.setPaint(gp);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

        // Draw the icon, centered
        g2.setColor(getForeground());
        Font iconFont = new Font("Segoe UI Emoji", Font.PLAIN, 30); // Increased font size
        g2.setFont(iconFont);
        FontMetrics fmIcon = g2.getFontMetrics();
        int iconX = (getWidth() - fmIcon.stringWidth(getIconString())) / 2;
        int iconY = (getHeight() - fmIcon.getHeight()) / 2 + fmIcon.getAscent();

        g2.drawString(getIconString(), iconX, iconY);

        // --- Draw Notification Badge ---
        if (itemCount > 0) {
            // Badge background
            g2.setColor(new Color(244, 67, 54)); // Red color for the badge
            int badgeDiameter = 18;
            int badgeX = getWidth() - badgeDiameter - 3;
            int badgeY = 3;
            g2.fillOval(badgeX, badgeY, badgeDiameter, badgeDiameter);

            // Badge text (the count)
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            String countStr = String.valueOf(itemCount);
            FontMetrics fm = g2.getFontMetrics();
            int textX = badgeX + (badgeDiameter - fm.stringWidth(countStr)) / 2;
            int textY = badgeY + fm.getAscent() + (badgeDiameter - (fm.getAscent() + fm.getDescent())) / 2;
            g2.drawString(countStr, textX, textY);
        }
        g2.dispose();
    }
}

/**
 * A custom JButton that paints itself with a rounded rectangle shape.
 * It handles hover and pressed states and centers an icon and text vertically.
 */
class RoundedIconButton extends JButton {
    private Color backgroundColor = new Color(255, 255, 255, 180);
    private Color hoverColor = new Color(240, 240, 240, 220);
    private Color pressedColor = new Color(220, 220, 220, 255);
    private String icon;
    private String text;

    public RoundedIconButton(String icon, String text) {
        super();
        this.icon = icon;
        this.text = text;

        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Color.BLACK);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Use a smaller width for icon-only buttons like the cart
        int width = text.isEmpty() ? 50 : 80;
        setPreferredSize(new Dimension(width, 45));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Set color based on button state
        if (getModel().isPressed()) {
            g2.setColor(pressedColor);
        } else if (getModel().isRollover()) {
            g2.setColor(hoverColor);
        } else {
            g2.setColor(backgroundColor);
        }

        // Draw the rounded background
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

        // Draw the icon and text, centered
        // Add a public getter for the icon string to be used by subclasses
        drawIconAndText(g2);
        g2.dispose();
    }

    protected void drawIconAndText(Graphics2D g2) {
        g2.setColor(getForeground());
        FontMetrics fmIcon = g2.getFontMetrics(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        int iconX = (getWidth() - fmIcon.stringWidth(icon)) / 2;

        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        g2.drawString(icon, iconX, text.isEmpty() ? 26 : 20); // Adjust Y position

        if (!text.isEmpty()) {
            FontMetrics fmText = g2.getFontMetrics(new Font("Segoe UI", Font.PLAIN, 11));
            int textX = (getWidth() - fmText.stringWidth(text)) / 2;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.drawString(text, textX, 35);
        }
    }

    public String getIconString() {
        return this.icon;
    }
}

    class ModernButton extends JButton {
        private Color backgroundColor;
        private Color hoverColor;
        private Color pressedColor;
        // For animation
        private int yOffset = 0;
        private float alpha = 1.0f;

        public ModernButton(String text, Color bgColor) {
            super(text);
            this.backgroundColor = new Color(230, 81, 0); // Softer orange primary color
            this.hoverColor = new Color(245, 124, 0); // Slightly lighter orange
            this.pressedColor = new Color(191, 54, 12); // Slightly darker orange
            
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(120, 35));
        }

        public void setAnimationOffset(int yOffset, float alpha) {
            this.yOffset = yOffset;
            this.alpha = alpha;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            if (getModel().isPressed()) {
                g2.setColor(pressedColor);
            } else if (getModel().isRollover()) {
                g2.setColor(hoverColor);
            } else {
                g2.setColor(backgroundColor);
            }
            
            g2.fillRoundRect(0, yOffset, getWidth(), getHeight(), 15, 15);
            g2.setColor(new Color(0, 0, 0, 50));
            
            if (!getModel().isPressed()) {
                g2.fillRoundRect(0, yOffset, getWidth(), getHeight() / 2, 15, 15);
            }
            FontMetrics fm = g2.getFontMetrics();
            Rectangle2D r = fm.getStringBounds(this.getText(), g2);
            int x = (this.getWidth() - (int) r.getWidth()) / 2;
            int y = yOffset + (this.getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
            g2.setColor(getForeground());
            g2.drawString(this.getText(), x, y);
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(new Color(0, 0, 0, 30));
            g2.drawRoundRect(0, yOffset, getWidth() - 1, getHeight() - 1, 15, 15);
            g2.dispose();
        }
    }

class LoginScreen extends JFrame {
    private final java.util.List<ModernButton> animatedComponents = new ArrayList<>();
    private javax.swing.Timer animationTimer = null;
    private long startTime;
    private final int startY = 50; // Pixels to slide up from
    private final int duration = 500; // Animation duration in ms
    
     LoginScreen() {
        setTitle("🔐 Login");
        setSize(600, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        // Welcome text
JLabel welcomeLabel = new JLabel("Welcome to", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLabel.setForeground(new Color(255, 90, 0)); // Match login button background color
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Logo placeholder
        JLabel logoLabel = new JLabel(new ImageIcon(createLogoImage()));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Buttons
        ModernButton signInButton = new ModernButton("Log In", new Color(25, 118, 210));
        ModernButton createAccountButton = new ModernButton("Create Account", new Color(76, 175, 80));

        signInButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        createAccountButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add components to panel
        mainPanel.add(welcomeLabel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(logoLabel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(signInButton);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(createAccountButton);

        animatedComponents.add(signInButton);
        animatedComponents.add(createAccountButton);

        add(mainPanel);


        signInButton.addActionListener(e -> {
            if (animationTimer != null) animationTimer.stop(); // Stop animation if user interacts
            JTextField userField = new JTextField(15);
            JPasswordField passField = new JPasswordField(15);

            JPanel panel = new JPanel(new GridLayout(4, 1, 5, 5));
            panel.setOpaque(false);
            panel.add(new JLabel("Username:"));
            panel.add(userField);
            panel.add(new JLabel("Password:"));
            panel.add(passField);

            int result = JOptionPane.showConfirmDialog(this, panel, "Login", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                String username = userField.getText();
                String password = new String(passField.getPassword());
                
                if (UserDataManager.validateUser(username, password)) {
                    UserDataManager.setCustomerName(username);
                    dispose();
                    new EcommerceSystem(UserDataManager.getUser(username).getName());
                } else {
                    JOptionPane.showMessageDialog(this, "🚫 Wrong credentials. Please try again.");
                }
            }
        });

        createAccountButton.addActionListener(e -> {
            if (animationTimer != null) animationTimer.stop();; // Stop animation if user interacts
            JTextField nameField = new JTextField(15);
            JTextField userField = new JTextField(15);
            JPasswordField passField = new JPasswordField(15);
            JPasswordField confirmField = new JPasswordField(15);

            JLabel userLabel = new JLabel("Username: (at least 8 characters)");
            JLabel passLabel = new JLabel("Password: (at least 8 characters)");
            JLabel confirmLabel = new JLabel("Confirm Password:");

            // Reset label colors
            userLabel.setForeground(Color.BLACK);
            passLabel.setForeground(Color.BLACK);
            confirmLabel.setForeground(Color.BLACK);

            JPanel panel = new JPanel(new GridLayout(8, 1, 5, 5));
            panel.setOpaque(false);
            panel.add(new JLabel("Name:"));
            panel.add(nameField);
            panel.add(userLabel);
            panel.add(userField);
            panel.add(passLabel);
            panel.add(passField);
            panel.add(confirmLabel);
            panel.add(confirmField);

            while (true) {
                int result = JOptionPane.showConfirmDialog(
                    LoginScreen.this,
                    panel,
                    "Create Account",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
                );

                if (result != JOptionPane.OK_OPTION) return;

                String name = nameField.getText().trim();
                String username = userField.getText().trim();
                String password = new String(passField.getPassword()).trim();
                String confirmPass = new String(confirmField.getPassword()).trim();

                // Reset colors
                userLabel.setForeground(Color.BLACK);
                passLabel.setForeground(Color.BLACK);
                confirmLabel.setForeground(Color.BLACK);

                // Validation
                if (name.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPass.isEmpty()) {
                    JOptionPane.showMessageDialog(LoginScreen.this, "All fields are required.");
                    continue;
                }
                boolean valid = true;
                if (username.length() < 8) {
                    userLabel.setForeground(Color.RED);
                    JOptionPane.showMessageDialog(LoginScreen.this, "Username must be at least 8 characters.");
                    valid = false;
                }
                if (password.length() < 8) {
                    passLabel.setForeground(Color.RED);
                    JOptionPane.showMessageDialog(LoginScreen.this, "Password must be at least 8 characters.");
                    valid = false;
                }
                if (!password.equals(confirmPass)) {
                    confirmLabel.setForeground(Color.RED);
                    JOptionPane.showMessageDialog(LoginScreen.this, "Passwords do not match.");
                    valid = false;
                }
                if (UserDataManager.userExists(username)) {
                    JOptionPane.showMessageDialog(LoginScreen.this, "Username already exists! Choose another.");
                    valid = false;
                }

                if (!valid) continue;

                // Success: Add user and log them in
                UserDataManager.addUser(username, password, name);
                UserDataManager.setCustomerName(username);
                dispose();
                new EcommerceSystem(name);
                break;
            }
        });

        // Animation Timer
        animationTimer = new javax.swing.Timer(5, e -> {
            if (startTime == 0) {
                startTime = System.currentTimeMillis();
            }
            long elapsed = System.currentTimeMillis() - startTime;
            double globalProgress = Math.min(1.0, (double) elapsed / duration);

            // Ease-out interpolation for smoother stop
            globalProgress = 1 - Math.pow(1 - globalProgress, 3);

            for (int i = 0; i < animatedComponents.size(); i++) {
                ModernButton button = animatedComponents.get(i);
                // Stagger the animation start for each button
                double componentProgress = Math.min(1.0, Math.max(0.0, (double) (elapsed - (i * 100)) / (duration - 100)));
                componentProgress = 1 - Math.pow(1 - componentProgress, 3); // Ease-out

                int yOffset = (int) (startY * (1 - componentProgress));
                float alpha = (float) componentProgress;

                button.setAnimationOffset(yOffset, alpha);
            }

            mainPanel.repaint();

            if (globalProgress >= 1.0) {
                ((javax.swing.Timer) e.getSource()).stop();
            }
        });

        setVisible(true);
        animationTimer.start();
    }

    private Image createLogoImage() {
        try {
            String base64Image = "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";
            byte[] imageBytes = Base64.getDecoder().decode(base64Image);
            java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
            BufferedImage image = javax.imageio.ImageIO.read(bis);
            bis.close();
            return image;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

class ProfileScreen extends JFrame {
    private String customerName;
    private DefaultComboBoxModel<String> addressModel = new DefaultComboBoxModel<>();
    private JComboBox<String> addressDropdown;
    private JTextArea paymentArea;
    private JTextField bldgStreetField;
    private JTextField barangayField;
    private JTextField cityField;
    private JTextField provinceField;

    public ProfileScreen(String customerName) {
        this.customerName = customerName;
        
        setTitle("👤 Customer Profile");
        setSize(600, 650);
        setLocationRelativeTo(null);
         
        
        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new BorderLayout());
        setContentPane(mainPanel);

        for (String addr : UserDataManager.getSavedAddresses()) {
            addressModel.addElement(addr);
        }

        JLabel nameLabel = new JLabel("Name: " + customerName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nameLabel.setForeground(Color.BLACK);

        addressDropdown = new JComboBox<>(addressModel);
       
        // Buttons inside profile
ModernButton addAddressButton = new ModernButton("➕ Add", Color.GRAY);
addAddressButton.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));

ModernButton setDefaultButton = new ModernButton("⭐ Set Default", Color.GRAY);
setDefaultButton.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));

ModernButton saveBtn = new ModernButton("💾 Save", new Color(76, 175, 80));
saveBtn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));

ModernButton backBtn = new ModernButton("🔙 Back", new Color(158, 158, 158));
backBtn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));

ModernButton removeAddressButton = new ModernButton("🗑️ Remove", new Color(244, 67, 54));
removeAddressButton.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));

ModernButton settingsBtn = new ModernButton("⚙️ Settings", new Color(63, 81, 181));
settingsBtn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));

ModernButton signOutBtn = new ModernButton("🚪 Sign Out", new Color(211, 47, 47));
signOutBtn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));

        // Action Listeners
        saveBtn.addActionListener(e -> {
            // In a real app, this would save all profile data (name, payment info, etc.)
            UserDataManager.clearAddresses();
            for (int i = 0; i < addressModel.getSize(); i++) {
                UserDataManager.addAddress(addressModel.getElementAt(i));
            }
            // Similarly, save payment info from paymentArea
            // For now, just show a success message
            JOptionPane.showMessageDialog(this, "Profile changes saved successfully!");
        });
        
        removeAddressButton.addActionListener(e -> {
            String selected = (String) addressDropdown.getSelectedItem();
            if (selected != null) {
                addressModel.removeElement(selected);
            }
        });
        
        addAddressButton.addActionListener(e -> {
             String bldgStreet = bldgStreetField.getText().trim();
            String barangay = barangayField.getText().trim();
            String city = cityField.getText().trim();
            String province = provinceField.getText().trim();

            if (bldgStreet.isEmpty() || barangay.isEmpty() || city.isEmpty() || province.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All address fields are required.", "Incomplete Address", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String newAddr = bldgStreet + ", " + barangay + ", " + city + ", " + province;
            
            if (addressModel.getIndexOf(newAddr) == -1) { // Avoid adding duplicate addresses
                addressModel.addElement(newAddr);
                UserDataManager.addAddress(newAddr);
                
                bldgStreetField.setText("");
                barangayField.setText("");
                cityField.setText("");
                provinceField.setText("");
            }
        });
        
        setDefaultButton.addActionListener(e -> {
            String selected = (String) addressDropdown.getSelectedItem();
            if (selected != null) {
                if (!selected.endsWith(" (Default)")) {
                    addressModel.removeElement(selected);
                    addressModel.insertElementAt(selected + " (Default)", 0);
                    addressDropdown.setSelectedIndex(0);
                    UserDataManager.setDefaultAddress(selected);
                }
            }
        });

        settingsBtn.addActionListener(e -> {
            new SettingsDialog(this, customerName);
        });

        signOutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to sign out?",
                "Confirm Sign Out",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                // The main EcommerceSystem frame is already disposed, so we just need to close this and open Login.
                dispose();
                new LoginScreen();
            }
        });

        paymentArea = new JTextArea(5, 25);
        paymentArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        paymentArea.setText("e.g.\nCredit Card: **** **** **** 1234\nGCash: 09123456789");
        paymentArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        backBtn.addActionListener(e -> {
            dispose();
            new EcommerceSystem(customerName);
        });
        
        // Profile UI
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15)); 
        topPanel.setOpaque(false);
        topPanel.add(nameLabel);

        JPanel addressPanel = new JPanel();
        addressPanel.setLayout(new BoxLayout(addressPanel, BoxLayout.Y_AXIS));
        addressPanel.setBorder(BorderFactory.createTitledBorder("Shipping Addresses"));
        addressPanel.setBackground(new Color(255, 255, 255, 150));
        addressPanel.setOpaque(true);
        
       JPanel addressInputPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        addressInputPanel.setOpaque(false);
        bldgStreetField = new JTextField(20);
        barangayField = new JTextField(20);
        cityField = new JTextField(20);
        provinceField = new JTextField(20);
        
        addressInputPanel.add(new JLabel("Bldg No./Street:"));
        addressInputPanel.add(bldgStreetField);
        addressInputPanel.add(new JLabel("Barangay:"));
        addressInputPanel.add(barangayField);
        addressInputPanel.add(new JLabel("City:"));
        addressInputPanel.add(cityField);
        addressInputPanel.add(new JLabel("Province:"));
        addressInputPanel.add(provinceField);
        
        JPanel addressButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        addressButtonPanel.setOpaque(false);
        addressButtonPanel.add(addAddressButton);
        addressButtonPanel.add(setDefaultButton);
        addressButtonPanel.add(removeAddressButton);
        
        addressPanel.add(addressDropdown);
        addressPanel.add(Box.createVerticalStrut(10));
        addressPanel.add(addressInputPanel);
        addressPanel.add(addressButtonPanel);

        JPanel paymentPanel = new JPanel(new BorderLayout());
        paymentPanel.setBorder(BorderFactory.createTitledBorder("Saved Payment Info"));
        paymentPanel.setBackground(new Color(255, 255, 255, 150));
        paymentPanel.setOpaque(true);
        
        JLabel paymentLabel = new JLabel("Saved Payment Details:");
        paymentLabel.setForeground(Color.BLACK);
        paymentPanel.add(paymentLabel, BorderLayout.NORTH);
        paymentPanel.add(new JScrollPane(paymentArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        bottomPanel.setOpaque(false);
        bottomPanel.add(saveBtn);
        bottomPanel.add(backBtn);
        bottomPanel.add(settingsBtn);
        bottomPanel.add(signOutBtn);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        centerPanel.setOpaque(false);
        centerPanel.add(addressPanel);
        centerPanel.add(Box.createVerticalStrut(20));
        centerPanel.add(paymentPanel);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        setVisible(true);
    }

    public java.util.List<String> getSavedAddresses() {
        return UserDataManager.getSavedAddresses();
    }
    
    public String getPaymentNotes() {
        return paymentArea.getText().trim();
    }
}

class SettingsDialog extends JDialog {
    private String customerName;
    private String password;
    private JFrame parentFrame;
    private UserData.User currentUser;

    // UI Components for new features
    private JTextField emailField;
    private JTextField phoneField;
    private JButton verifyEmailBtn;
    private JButton verifyPhoneBtn;
    private JToggleButton tfaButton;
    private JCheckBox privacyCheckbox;

    // Data structure to hold country info
    private static class CountryInfo {
        String display;
        String code;
        int length;
        String startsWith; // New field

        CountryInfo(String display, String code, int length, String startsWith) {
            this.display = display;
            this.code = code;
            this.length = length;
            this.startsWith = startsWith;
        }

        // Overloaded constructor for countries without a specific starting digit rule
        CountryInfo(String display, String code, int length) {
            this(display, code, length, null);
        }

        @Override
        public String toString() {
            return display;
        }
    }

    public SettingsDialog(JFrame parent, String customerName) {
        super(parent, "⚙️ Settings", true);
        this.parentFrame = parent;
        this.customerName = customerName;
        this.currentUser = UserDataManager.getUser(UserDataManager.getCustomerName());
        this.password = currentUser.getPassword();

        setSize(400, 250);
        setLocationRelativeTo(parent);
        setSize(600, 500);
        setLocationRelativeTo(parent); 
        setLayout(new BorderLayout());

        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setContentPane(mainPanel);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setOpaque(false);

        tabbedPane.addTab("🔐 Security", createSecurityPanel());
        tabbedPane.addTab("🔒 Privacy", createPrivacyPanel());
        tabbedPane.addTab("🎨 Appearance", createAppearancePanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Adjust size to fit new components
        setSize(500, 450);
        setLocationRelativeTo(parent);
        // setSize(500, 450); // No longer needed, set above
        // setLocationRelativeTo(parent); // No longer needed, set above

        setVisible(true);
    }

    private JPanel createAppearancePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel themeLabel = new JLabel("Theme:");
        JToggleButton darkModeToggle = new JToggleButton("Toggle Dark Mode");
        
        // Set initial state based on parent frame
        if (parentFrame instanceof EcommerceSystem) {
            darkModeToggle.setSelected(((EcommerceSystem) parentFrame).isDarkMode());
        }

        darkModeToggle.addActionListener(e -> {
            if (parentFrame instanceof EcommerceSystem) {
                ((EcommerceSystem) parentFrame).toggleDarkMode();
            }
        });
        panel.add(themeLabel);
        panel.add(darkModeToggle);
        return panel;
    }

    private JPanel createAccountSecurityPanel() {
        JPanel securityPanel = new JPanel();
        securityPanel.setLayout(new BoxLayout(securityPanel, BoxLayout.Y_AXIS));
        securityPanel.setBorder(BorderFactory.createTitledBorder("Account & Security"));
        securityPanel.setBackground(new Color(255, 255, 255, 150));
        securityPanel.setOpaque(true);

        ModernButton changePasswordBtn = new ModernButton("Change Password", new Color(255, 152, 0));
        ModernButton deleteAccountBtn = new ModernButton("Delete Account", new Color(244, 67, 54));

        changePasswordBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        deleteAccountBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        changePasswordBtn.addActionListener(e -> showChangePasswordDialog());
        deleteAccountBtn.addActionListener(e -> deleteAccount());

        securityPanel.add(Box.createVerticalStrut(20));
        securityPanel.add(changePasswordBtn);
        securityPanel.add(Box.createVerticalStrut(10));
        securityPanel.add(deleteAccountBtn);
        securityPanel.add(Box.createVerticalStrut(20));

        return securityPanel;
    }

    private JPanel createSecurityPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Change Password ---
        ModernButton changePasswordBtn = new ModernButton("Change Password", new Color(255, 152, 0));
        changePasswordBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        changePasswordBtn.addActionListener(e -> showChangePasswordDialog());

        // --- Email & Phone Verification ---
        JPanel verificationPanel = new JPanel();
        verificationPanel.setLayout(new BoxLayout(verificationPanel, BoxLayout.Y_AXIS));
        verificationPanel.setOpaque(false);
        verificationPanel.setBorder(BorderFactory.createTitledBorder("Email & Phone"));

        // Email Row
        JPanel emailPanel = new JPanel(new BorderLayout(5, 5));
        emailPanel.setOpaque(false);
        emailField = new JTextField(currentUser.getEmail());
        verifyEmailBtn = new JButton(currentUser.isEmailVerified() ? "✅ Verified" : "Verify");
        if (currentUser.isEmailVerified()) verifyEmailBtn.setEnabled(false);

        emailPanel.add(new JLabel("Email:"), BorderLayout.WEST);
        emailPanel.add(emailField, BorderLayout.CENTER);
        emailPanel.add(verifyEmailBtn, BorderLayout.EAST);

        // Phone Row
        JPanel phonePanel = new JPanel(new BorderLayout(5, 5));
        phonePanel.setOpaque(false);
        CountryInfo[] countries = { // Added starting digit validation for all applicable countries
            new CountryInfo("PH (+63)", "+63", 10, "9"), // Must start with 9
            new CountryInfo("US (+1)", "+1", 10), // No universal starting digit
            new CountryInfo("UK (+44)", "+44", 10, "7"), // Must start with 7
            new CountryInfo("CA (+1)", "+1", 10), // No universal starting digit
            new CountryInfo("AU (+61)", "+61", 9, "4"), // Must start with 4
            new CountryInfo("IN (+91)", "+91", 10, "[6-9]"), // Must start with 6, 7, 8, or 9
            new CountryInfo("DE (+49)", "+49", 11, "1"), // Must start with 1
            new CountryInfo("FR (+33)", "+33", 9, "[67]"), // Must start with 6 or 7
            new CountryInfo("JP (+81)", "+81", 10, "[789]"), // Must start with 70, 80, or 90
            new CountryInfo("KR (+82)", "+82", 11, "1") // Must start with 1
        };
        JComboBox<CountryInfo> countryDropdown = new JComboBox<>(countries);
        phoneField = new JTextField(currentUser.getPhone());
        verifyPhoneBtn = new JButton(currentUser.isPhoneVerified() ? "✅ Verified" : "Verify");
        if (currentUser.isPhoneVerified()) verifyPhoneBtn.setEnabled(false);

        JPanel phoneInputPanel = new JPanel(new BorderLayout(5, 5));
        phoneInputPanel.setOpaque(false);
        phoneInputPanel.add(countryDropdown, BorderLayout.WEST); 
        phoneInputPanel.add(phoneField, BorderLayout.CENTER);

        phonePanel.add(new JLabel("Phone:"), BorderLayout.WEST);
        phonePanel.add(phoneInputPanel, BorderLayout.CENTER);
        phonePanel.add(verifyPhoneBtn, BorderLayout.EAST);

        // Set initial filter and add listener to update it on change
        countryDropdown.addActionListener(e -> {
            CountryInfo selected = (CountryInfo) countryDropdown.getSelectedItem();
            ((AbstractDocument) phoneField.getDocument()).setDocumentFilter(new NumericDocumentFilter(selected.length));
            phoneField.setText(""); // Clear field on country change
        });
        countryDropdown.setSelectedIndex(0); // Trigger initial filter setup

        verifyEmailBtn.addActionListener(e -> {
            String email = emailField.getText();
            // A simple regex to validate email format.
            String emailRegex = "^[a-zA-Z0-9._%+-]+@gmail\\.com$";

            if (email.toLowerCase().matches(emailRegex)) {
                currentUser.setEmail(email);
                JOptionPane.showMessageDialog(this, "A verification code has been sent to " + email, "Verify Email", JOptionPane.INFORMATION_MESSAGE);
                // In a real app, you'd handle the code input. Here we'll just simulate success.
                currentUser.setEmailVerified(true);
                verifyEmailBtn.setText("✅ Verified");
                verifyEmailBtn.setEnabled(false);
            } else {
                JOptionPane.showMessageDialog(this, "Please enter a valid Gmail address (e.g., user@gmail.com).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        verifyPhoneBtn.addActionListener(e -> {
            String phone = phoneField.getText().trim();
            CountryInfo selectedCountry = (CountryInfo) countryDropdown.getSelectedItem();
            if (phone.length() != selectedCountry.length) {
                JOptionPane.showMessageDialog(this, "Please enter a valid " + selectedCountry.length + "-digit phone number for " + selectedCountry.display + ".", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (selectedCountry.startsWith != null && !phone.substring(0, 1).matches(selectedCountry.startsWith)) {
                String rule = selectedCountry.startsWith.contains("[") ? "a valid starting digit" : "the digit '" + selectedCountry.startsWith + "'";
                JOptionPane.showMessageDialog(this, "Phone number for " + selectedCountry.display + " must start with " + rule + ".", "Error", JOptionPane.ERROR_MESSAGE);

            } else {
                String fullPhoneNumber = selectedCountry.code + " " + phone;
                currentUser.setPhone(fullPhoneNumber);
                JOptionPane.showMessageDialog(this, "A verification code has been sent to " + fullPhoneNumber, "Verify Phone", JOptionPane.INFORMATION_MESSAGE);
                currentUser.setPhoneVerified(true);
                verifyPhoneBtn.setText("✅ Verified"); // This was a typo, should be verifyPhoneBtn
                verifyPhoneBtn.setEnabled(false);
            }
        });

        verificationPanel.add(emailPanel);
        verificationPanel.add(Box.createVerticalStrut(10));
        verificationPanel.add(phonePanel);

        // --- Two-Factor Authentication ---
        JPanel tfaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tfaPanel.setOpaque(false);
        tfaPanel.setBorder(BorderFactory.createTitledBorder("Two-Factor Authentication (2FA)"));
        tfaButton = new JToggleButton(currentUser.isTwoFactorEnabled() ? "2FA is ON" : "2FA is OFF");
        tfaButton.setSelected(currentUser.isTwoFactorEnabled());
        tfaButton.addActionListener(e -> {
            if (tfaButton.isSelected()) {
                JOptionPane.showMessageDialog(this, "2FA Setup:\nIn a real app, you would scan a QR code with an authenticator app.", "Setup 2FA", JOptionPane.INFORMATION_MESSAGE);
                currentUser.setTwoFactorEnabled(true);
                tfaButton.setText("2FA is ON");
            } else {
                currentUser.setTwoFactorEnabled(false);
                tfaButton.setText("2FA is OFF");
            }
        });
        tfaPanel.add(tfaButton);

        // --- Delete Account ---
        ModernButton deleteAccountBtn = new ModernButton("Delete Account", new Color(244, 67, 54));
        deleteAccountBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        deleteAccountBtn.addActionListener(e -> deleteAccount());

        panel.add(changePasswordBtn);
        panel.add(Box.createVerticalStrut(15));
        panel.add(verificationPanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(tfaPanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(deleteAccountBtn);

        return panel;
    }

    private JPanel createPrivacyPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Privacy Controls ---
        privacyCheckbox = new JCheckBox("Make my profile public to other users", currentUser.isProfilePublic());
        privacyCheckbox.setOpaque(false);
        privacyCheckbox.addActionListener(e -> currentUser.setProfilePublic(privacyCheckbox.isSelected()));

        panel.add(privacyCheckbox);
        return panel;
    }

    private void showChangePasswordDialog() {
        JPasswordField currentPassField = new JPasswordField(15);
        JPasswordField newPassField = new JPasswordField(15);
        JPasswordField confirmPassField = new JPasswordField(15);

        JPanel panel = new JPanel(new GridLayout(6, 1, 5, 5));
        panel.add(new JLabel("Current Password:"));
        panel.add(currentPassField);
        panel.add(new JLabel("New Password (min 8 chars):"));
        panel.add(newPassField);
        panel.add(new JLabel("Confirm New Password:"));
        panel.add(confirmPassField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Change Password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String currentPass = new String(currentPassField.getPassword());
            String newPass = new String(newPassField.getPassword());
            String confirmPass = new String(confirmPassField.getPassword());

            if (!this.password.equals(currentPass)) {
                JOptionPane.showMessageDialog(this, "Incorrect current password.", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (newPass.length() < 8) {
                JOptionPane.showMessageDialog(this, "New password must be at least 8 characters long.", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "New passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                currentUser.setPassword(newPass);
                this.password = newPass; // Update current password
                JOptionPane.showMessageDialog(this, "Password changed successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void deleteAccount() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to permanently delete your account?\nThis action cannot be undone.",
                "Confirm Account Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            JPasswordField passField = new JPasswordField(15);
            JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));
            panel.add(new JLabel("Please enter your password to confirm:"));
            panel.add(passField);

            int result = JOptionPane.showConfirmDialog(this, panel, "Confirm Deletion", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                String enteredPassword = new String(passField.getPassword());
                if (this.password.equals(enteredPassword)) {
                    UserDataManager.deleteUser(customerName);
                    JOptionPane.showMessageDialog(this, "Account deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dispose(); // Close settings dialog
                    parentFrame.dispose(); // Close profile screen
                    new LoginScreen();
                } else {
                    JOptionPane.showMessageDialog(this, "Incorrect password. Account deletion cancelled.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}

/**
 * A DocumentFilter to only allow numeric input up to a maximum length.
 */
class NumericDocumentFilter extends DocumentFilter {
    private int maxLength;

    public NumericDocumentFilter(int maxLength) {
        if (maxLength < 0) {
            throw new IllegalArgumentException("Max length must be non-negative");
        }
        this.maxLength = maxLength;
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        if (string == null) return;

        if ((fb.getDocument().getLength() + string.length()) <= maxLength && string.matches("\\d+")) {
            super.insertString(fb, offset, string, attr);
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        if (text == null) return;

        int currentLength = fb.getDocument().getLength();
        int newLength = currentLength - length + text.length();

        if (newLength <= maxLength && text.matches("\\d*")) { // Allow empty string for deletion
            super.replace(fb, offset, length, text, attrs);
        }
    }
}

class UserData {
    // Using a nested static class for the User model
    public static class User {
        private String username;
        private String password;
        private String name;
        private String email = "";
        private String phone = "";
        private boolean emailVerified = false;
        private boolean phoneVerified = false;
        private boolean twoFactorEnabled = false;
        private boolean profilePublic = true;
        private List<String> savedAddresses = new ArrayList<>();

        public User(String username, String password, String name) {
            this.username = username;
            this.password = password;
            this.name = name;
        }

        // Add getters and setters for all fields
        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public boolean isEmailVerified() { return emailVerified; }
        public void setEmailVerified(boolean verified) { this.emailVerified = verified; }
        public boolean isPhoneVerified() { return phoneVerified; }
        public void setPhoneVerified(boolean verified) { this.phoneVerified = verified; }
        public boolean isTwoFactorEnabled() { return twoFactorEnabled; }
        public void setTwoFactorEnabled(boolean enabled) { this.twoFactorEnabled = enabled; }
        public boolean isProfilePublic() { return profilePublic; }
        public void setProfilePublic(boolean isPublic) { this.profilePublic = isPublic; }
        public List<String> getSavedAddresses() { return savedAddresses; }

        public void addAddress(String address) {
            savedAddresses.add(address);
        }

        public void setDefaultAddress(String address) {
            // Remove if it exists (with or without default tag)
            savedAddresses.removeIf(addr -> addr.startsWith(address.replace(" (Default)", "")));
            
            // Remove any other default
            savedAddresses.removeIf(addr -> addr.endsWith(" (Default)"));
            
            // Add the new default at the top
            savedAddresses.add(0, address.replace(" (Default)", "") + " (Default)");
        }
    }
}

class UserDataManager {
    private static String currentCustomerName;
    private static Map<String, UserData.User> users = new HashMap<>();
    private static final String USER_DATA_FILE = "users.dat";

    // Static initializer to add a default user
    static{
        loadUsers();
    }
    static {
        UserData.User adminUser = new UserData.User("admin", "admin123", "Administrator");
        adminUser.setEmail("admin@example.com");
        adminUser.setPhone("123-456-7890");
        adminUser.setDefaultAddress("qwerqwerqwer");
        users.put("admin", adminUser);
    }

    @SuppressWarnings("unchecked")
    private static void loadUsers() {
        File dataFile = new File(USER_DATA_FILE);
        if (dataFile.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(dataFile))) {
                users = (Map<String, UserData.User>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Could not load user data. Starting fresh.");
                e.printStackTrace();
                initializeDefaultUser(); // Fallback
            }
        } else {
            // If no file exists, create the default admin user
            initializeDefaultUser();
        }
    }

    private static void initializeDefaultUser() {
        users = new HashMap<>();
        UserData.User adminUser = new UserData.User("admin", "admin123", "Administrator");
        users.put("admin", adminUser);
        saveUsers(); // Save the initial user
    }

    private static void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USER_DATA_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            System.err.println("Could not save user data.");
            e.printStackTrace();
        }
    }
    public static void setCustomerName(String name) {
        currentCustomerName = name;
    }

    public static String getCustomerName() {
        return currentCustomerName; // This was a typo, should return the static field
    }

    public static UserData.User getUser(String username) {
        return users.get(username);
    }

    public static java.util.List<String> getSavedAddresses() {
        UserData.User user = users.get(currentCustomerName);
        return user != null ? user.getSavedAddresses() : new ArrayList<>();
    }

    public static boolean validateUser(String username, String password) {
        UserData.User user = users.get(username);
        return user != null && user.getPassword().equals(password);
    }

    public static boolean userExists(String username) {
        return users.containsKey(username);
    }

    public static void addUser(String username, String password, String name) {
        users.put(username, new UserData.User(username, password, name));
        saveUsers();
    }

    public static void deleteUser(String username) {
        users.remove(username);
        saveUsers();
    }

    public static void addAddress(String address) {
        UserData.User user = users.get(currentCustomerName);
        if (user != null) {
            user.addAddress(address);
        }
        saveUsers();
    }

    public static void setDefaultAddress(String address) {
        UserData.User user = users.get(currentCustomerName);
        if (user != null) {
            user.setDefaultAddress(address);
        }
        saveUsers();
    }

    public static void clearAddresses() {
        UserData.User user = users.get(currentCustomerName);
        if (user != null) {
            user.getSavedAddresses().clear();
        }
        saveUsers();
    }
}