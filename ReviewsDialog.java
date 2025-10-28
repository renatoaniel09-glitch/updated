import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class ReviewsDialog extends JDialog {
    private JPanel contentPanel;
    private JTextArea reviewText;
    private JButton saveBtn;
    private final Map<String, List<Review>> productReviews;
    private final String productName;
    private RatingUpdateListener ratingUpdateListener;
    private boolean viewOnly = false;

    // ⭐ use your StarRatingInput component
    private StarRatingInput starRatingInput;

    // --- Full Rating Mode (Tracking Info) ---
    public ReviewsDialog(JFrame parent, String productName, Map<String, List<Review>> productReviews) {
        super(parent, "Reviews for " + productName, true);
        this.productName = productName;
        this.productReviews = productReviews;

        setSize(550, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Customer Reviews for " + productName, SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        add(title, BorderLayout.NORTH);

        // --- Center scroll area for reviews ---
        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        add(scrollPane, BorderLayout.CENTER);

        // --- Bottom panel for input ---
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ⭐ Star rating component
        starRatingInput = new StarRatingInput(5);
        starRatingInput.setAlignmentX(Component.LEFT_ALIGNMENT);

        reviewText = new JTextArea(3, 30);
        reviewText.setLineWrap(true);
        reviewText.setWrapStyleWord(true);
        reviewText.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        saveBtn = new JButton("Submit Review");
        saveBtn.addActionListener(e -> saveReview());

        inputPanel.add(new JLabel("Rate this product:"));
        inputPanel.add(Box.createVerticalStrut(5));
        inputPanel.add(starRatingInput);
        inputPanel.add(Box.createVerticalStrut(10));
        inputPanel.add(new JLabel("Your Review:"));
        inputPanel.add(new JScrollPane(reviewText));
        inputPanel.add(Box.createVerticalStrut(10));
        inputPanel.add(saveBtn);

        add(inputPanel, BorderLayout.SOUTH);

        loadReviews();
         updateAverage(); // Trigger update and save
    }

    // --- Read-only Mode (Order System) ---
    public ReviewsDialog(JFrame parent, String productName, Map<String, List<Review>> productReviews, boolean viewOnly) {
        this(parent, productName, productReviews);
        this.viewOnly = viewOnly;

        if (viewOnly) {
            // Disable interaction
            saveBtn.setEnabled(false);
            starRatingInput.setEnabled(false);
            reviewText.setEditable(false);
            reviewText.setBackground(new Color(245, 245, 245));

            // Add notice
            JLabel notice = new JLabel("🔒 Read-Only Mode — You can only view reviews here.");
            notice.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            notice.setForeground(Color.GRAY);
            JPanel noticePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            noticePanel.add(notice);
            add(noticePanel, BorderLayout.NORTH);
        }
    }

    private void loadReviews() {
        contentPanel.removeAll();

        List<Review> reviews = productReviews.getOrDefault(productName, new ArrayList<>());
        if (reviews.isEmpty()) {
            JLabel noReviews = new JLabel("No reviews yet for this product.");
            noReviews.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            noReviews.setForeground(Color.GRAY);
            contentPanel.add(noReviews);
        } else {
            for (Review r : reviews) {
                JPanel reviewPanel = new JPanel();
                reviewPanel.setLayout(new BoxLayout(reviewPanel, BoxLayout.Y_AXIS));
                reviewPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 220, 220)),
                        BorderFactory.createEmptyBorder(8, 8, 8, 8)
                ));
                reviewPanel.setBackground(Color.WHITE);

                // ⭐ Show stars for each review
                StarRatingPanel stars = new StarRatingPanel();
                stars.setRating(r.getStars());

                JLabel nameLabel = new JLabel(r.getReviewerName());
                nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

                JLabel commentLabel = new JLabel("<html>" + r.getComment() + "</html>");
                commentLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

                reviewPanel.add(nameLabel);
                reviewPanel.add(stars);
                reviewPanel.add(commentLabel);

                contentPanel.add(reviewPanel);
                contentPanel.add(Box.createVerticalStrut(8));
            }
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void saveReview() {
        int rating = starRatingInput.getRating(); // ⭐ get stars from component
        String text = reviewText.getText().trim();

        if (rating == 0 || text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please provide a star rating and review.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String reviewer = "Administrator"; // change to current user if available
        Review newReview = new Review(reviewer, rating, text);
        productReviews.computeIfAbsent(productName, k -> new ArrayList<>()).add(newReview);

        JOptionPane.showMessageDialog(this, "Thank you for your review!");
        reviewText.setText("");
        starRatingInput.setRating(0); // reset stars

        loadReviews();
        updateAverage();
    }

    private void updateAverage() {
        List<Review> reviews = productReviews.get(productName);
        if (reviews == null || reviews.isEmpty()) return;
        double avg = reviews.stream().mapToInt(Review::getStars).average().orElse(0.0);
        if (ratingUpdateListener != null && !viewOnly) {
            ratingUpdateListener.onRatingUpdated(productName, avg, this.productReviews);
        }
    }

    public void setRatingUpdateListener(RatingUpdateListener listener) {
        this.ratingUpdateListener = listener;
    }
}
