import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import javax.swing.*;

public class StarRatingPanel extends JPanel {
    private double rating;
    private int starSize = 16;
    private int starGap = 2;
    private Color emptyColor = Color.LIGHT_GRAY;
    private Color fillColor = new Color(255, 193, 7); // Gold

    public StarRatingPanel() {
        setOpaque(false);
    }

    public void setRating(double rating) {
        this.rating = rating;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(starSize * 5 + starGap * 4, starSize);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int i = 0; i < 5; i++) {
            Shape star = createStar(i * (starSize + starGap), 0, starSize);
            g2.setColor(emptyColor);
            g2.fill(star);

            if (rating > i) {
                g2.setColor(fillColor);
                if (rating < i + 1) { // Half star
                    Area starArea = new Area(star);
                    starArea.intersect(new Area(new Rectangle(star.getBounds().x, 0, starSize / 2, starSize)));
                    g2.fill(starArea);
                } else { // Full star
                    g2.fill(star);
                }
            }
        }
        g2.dispose();
    }

    private Shape createStar(int x, int y, int size) {
        Path2D path = new Path2D.Double();
        double outerRadius = size / 2.0;
        double innerRadius = size / 4.0;
        for (int i = 0; i < 10; i++) {
            double radius = (i % 2 == 0) ? outerRadius : innerRadius;
            double angle = Math.PI / 5.0 * i - Math.PI / 2.0;
            path.lineTo(x + size / 2.0 + radius * Math.cos(angle), y + size / 2.0 + radius * Math.sin(angle));
        }
        path.closePath();
        return path;
    }
}