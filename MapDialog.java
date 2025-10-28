import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

/**
 * A dialog to display a static map image from a URL.
 */
public class MapDialog extends JDialog {

    public MapDialog(JFrame parent, String title, String mapUrl) {
        super(parent, title, true);
        setSize(850, 650);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JLabel loadingLabel = new JLabel("Loading map...", SwingConstants.CENTER);
        loadingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        add(loadingLabel, BorderLayout.CENTER);

        // Load the image in a background thread to avoid freezing the UI
        SwingWorker<ImageIcon, Void> worker = new SwingWorker<>() {
            private String detailedErrorMessage = null;
            @Override
            protected ImageIcon doInBackground() throws Exception {
                try {
                    URL url = new URL(mapUrl);
                    BufferedImage image = ImageIO.read(url);
                    if (image == null) return null; // Server returned something that isn't an image
                    return new ImageIcon(image);
                } catch (IOException e) {
                    e.printStackTrace();
                    detailedErrorMessage = e.getClass().getSimpleName() + ": " + e.getMessage(); // Store the specific error
                    return null;
                }
            }

            @Override
            protected void done() {
                remove(loadingLabel);
                try {
                    ImageIcon imageIcon = get();
                    if (imageIcon != null && imageIcon.getImage() != null) {
                        add(new JScrollPane(new JLabel(imageIcon)), BorderLayout.CENTER);
                    } else if (detailedErrorMessage != null) {
                        add(new JLabel("<html><center>Failed to load map. Check firewall or internet connection.<br><b>Error:</b> " + detailedErrorMessage + "</center></html>", SwingConstants.CENTER), BorderLayout.CENTER);
                    } else {
                        add(new JLabel("Failed to load map.", SwingConstants.CENTER), BorderLayout.CENTER);
                    }
                } catch (Exception e) {
                    add(new JLabel("An unexpected error occurred: " + e.getClass().getSimpleName(), SwingConstants.CENTER), BorderLayout.CENTER);
                }
                revalidate();
                repaint();
            }
        };

        worker.execute();
    }
}
