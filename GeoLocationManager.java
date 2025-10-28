import java.awt.geom.Point2D;
import java.util.HashMap;
import java.util.Map;

import java.util.Set;
/**
 * Manages geolocations for addresses.
 * In a real-world application, this would connect to a geocoding service.
 * For this demo, it uses a predefined map of addresses to coordinates.
 */
public class GeoLocationManager {

    private static final Map<String, Point2D.Double> locationCoordinates = new HashMap<>();

    static {
        // Predefined coordinates for the sample addresses (Latitude, Longitude)
        locationCoordinates.put("Brgy. Poblacion, Makati City", new Point2D.Double(14.5547, 121.0244));
        locationCoordinates.put("Brgy. Sta. Cruz, Manila City", new Point2D.Double(14.6042, 120.9822));
        locationCoordinates.put("Brgy. Lahug, Cebu City", new Point2D.Double(10.3181, 123.9064));
        locationCoordinates.put("Brgy. San Roque, Quezon City", new Point2D.Double(14.6760, 121.0437));
        locationCoordinates.put("Brgy. Pampang, Angeles City", new Point2D.Double(15.1667, 120.5833));
        locationCoordinates.put("Brgy. Bajada, Davao City", new Point2D.Double(7.0931, 125.6231));
        locationCoordinates.put("Brgy. Baclaran, Parañaque City", new Point2D.Double(14.5167, 120.9958));
        locationCoordinates.put("Brgy. Zone II, Legazpi City", new Point2D.Double(13.1391, 123.7438));
        locationCoordinates.put("Brgy. 3, Batangas City", new Point2D.Double(13.7565, 121.0583));
        locationCoordinates.put("Brgy. San Agustin, Dasmariñas", new Point2D.Double(14.3297, 120.9383));
        locationCoordinates.put("Brgy. Tinago, Dumaguete City", new Point2D.Double(9.3087, 123.3054));
        locationCoordinates.put("Brgy. Tagapo, Santa Rosa City", new Point2D.Double(14.3158, 121.1114));
        locationCoordinates.put("Brgy. San Isidro, Taytay, Rizal", new Point2D.Double(14.5667, 121.1333));
        locationCoordinates.put("Brgy. Singcang, Bacolod City", new Point2D.Double(10.6500, 122.9500));
        locationCoordinates.put("Brgy. Capitol Site, Baguio City", new Point2D.Double(16.4133, 120.5950));
    }

    public static Point2D.Double getCoordinates(String location) {
        if (location == null) {
            return null;
        }
        return locationCoordinates.get(location);
    }

    public static Set<String> getAllLocations() {
        return locationCoordinates.keySet();
    }
}
