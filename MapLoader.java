import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;

public class MapLoader {

    public static JPanel createMapPanel(String location) {
        JPanel mapPanel = new JPanel(new BorderLayout());
        JLabel mapLabel = new JLabel("Loading map...", SwingConstants.CENTER);
        mapLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        mapPanel.setPreferredSize(new Dimension(600, 300));
        mapPanel.add(mapLabel, BorderLayout.CENTER);

        // Create OpenStreetMap static image URL
        String encodedLocation = location.trim().replace(" ", "+");
        String mapUrl = "https://staticmap.openstreetmap.de/staticmap.php?center="
                + encodedLocation
                + ",Philippines&zoom=14&size=600x300&markers="
                + encodedLocation
                + ",red-pushpin";

        // Load image in background
        new Thread(() -> {
            try {
                URL url = new URL(mapUrl);
                Image image = ImageIO.read(url);

                if (image != null) {
                    ImageIcon icon = new ImageIcon(image);
                    SwingUtilities.invokeLater(() -> {
                        mapLabel.setText(null);
                        mapLabel.setIcon(icon);
                    });
                } else {
                    SwingUtilities.invokeLater(() -> mapLabel.setText("⚠️ Map not found."));
                }

            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> mapLabel.setText(
                        "<html><center>❌ Failed to load map.<br>"
                        + "Please check your internet connection.<br>"
                        + "Error: " + e.getMessage() + "</center></html>"
                ));
            }
        }).start();

        return mapPanel;
    }
}