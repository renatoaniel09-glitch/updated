import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class StarRatingInput extends JPanel {
    private int rating = 0;
    private final JLabel[] stars = new JLabel[5];
    private final Color starColor = new Color(255, 193, 7);

    public StarRatingInput() {
        this(0);
    }

    public StarRatingInput(int initialRating) {
        this.rating = initialRating;
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setOpaque(false);

        for (int i = 0; i < stars.length; i++) {
            final int starIndex = i + 1;
            stars[i] = new JLabel("★");
            stars[i].setFont(new Font("Segoe UI Symbol", Font.PLAIN, 24));
            stars[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            stars[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    setRating(starIndex);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    updateStars(starIndex);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    updateStars(rating);
                }
            });

            add(stars[i]);
        }

        updateStars(rating);
    }

    private void updateStars(int currentRating) {
        for (int i = 0; i < stars.length; i++) {
            stars[i].setForeground(i < currentRating ? starColor : Color.LIGHT_GRAY);
        }
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
        updateStars(this.rating);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        for (JLabel star : stars) {
            star.setEnabled(enabled);
        }
    }
}