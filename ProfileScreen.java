import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;

public class ProfileScreen extends JFrame {
    
    private JTextField nameField, addressField, phoneField, emailField;
    private JButton saveBtn, backBtn;
    private EcommerceSystem parentSystem; // Add a reference to the main system
    private String customerName;

    public ProfileScreen(String customerName) {
        this.customerName = customerName;
        setTitle("Profile");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        nameField = new JTextField(20);
        addressField = new JTextField(20); // This was initialized in the previous fix
        phoneField = new JTextField(20);
        emailField = new JTextField(20);

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Address (Brgy, City, Province):"));
        formPanel.add(addressField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        saveBtn = new JButton("Save Profile");
        backBtn = new JButton("Back to Dashboard");

        saveBtn.addActionListener(e -> saveProfile());
        backBtn.addActionListener(e -> {
            this.dispose();
            // Re-create the main frame when going back
            if (customerName != null) {
                new EcommerceSystem(customerName).setVisible(true);
            }
        });

        buttonPanel.add(saveBtn);
        buttonPanel.add(backBtn);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load existing user data if available
        // In a real app, you would load this from a user object
        nameField.setText(this.customerName);

        setVisible(true);
    }

        private void saveProfile() {
        String name = nameField.getText().trim();
        String address = addressField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || address.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill out all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate address
        if (!isValidAddress(address)) {
            JOptionPane.showMessageDialog(this, 
                "Invalid address.\nPlease enter a real Philippine address (Barangay, City, Province).", 
                "Invalid Address", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Profile saved successfully!");
    }

     // === Address Validation with Barangay, City, Province ===
    private boolean isValidAddress(String address) {
        address = address.trim();

        // Must have 3 parts: Barangay, City, Province
        String[] parts = address.split(",");
        if (parts.length != 3) return false;

        String barangay = parts[0].trim();
        String city = parts[1].trim();
        String province = parts[2].trim();

        // Block nonsense or repeated letters
        if (barangay.matches(".*(asdf|qwer|zxcv|test|sample|none|fake).*")) return false;
        if (city.matches(".*(asdf|qwer|zxcv|test|sample|none|fake).*")) return false;
        if (province.matches(".*(asdf|qwer|zxcv|test|sample|none|fake).*")) return false;

        // Block single-word or too-short addresses
        if (barangay.length() < 3 || city.length() < 3 || province.length() < 3) return false;

        // Block characters that aren’t letters or spaces
        if (!barangay.matches("[A-Za-z\\s]+") || !city.matches("[A-Za-z\\s]+") || !province.matches("[A-Za-z\\s]+")) 
            return false;

        // Barangay-City-Province Map
        HashMap<String, HashMap<String, String[]>> regions = new HashMap<>();

        HashMap<String, String[]> metroManila = new HashMap<>();
        metroManila.put("Quezon City", new String[]{"Batasan Hills", "Commonwealth", "Tandang Sora", "Novaliches"});
        metroManila.put("Manila", new String[]{"Ermita", "Malate", "Sampaloc", "Tondo"});
        metroManila.put("Makati", new String[]{"Poblacion", "Bel-Air", "San Lorenzo"});
        metroManila.put("Taguig", new String[]{"Fort Bonifacio", "Pinagsama", "Western Bicutan"});
        regions.put("Metro Manila", metroManila);

        HashMap<String, String[]> cebu = new HashMap<>();
        cebu.put("Cebu City", new String[]{"Lahug", "Banilad", "Guadalupe"});
        cebu.put("Mandaue City", new String[]{"Basak", "Subangdaku", "Centro"});
        regions.put("Cebu", cebu);

        HashMap<String, String[]> davao = new HashMap<>();
        davao.put("Davao City", new String[]{"Buhangin", "Talomo", "Matina"});
        regions.put("Davao del Sur", davao);

        HashMap<String, String[]> laguna = new HashMap<>();
        laguna.put("Calamba", new String[]{"Canlubang", "Paciano", "Halang"});
        laguna.put("San Pablo City", new String[]{"Del Remedio", "San Roque", "San Rafael"});
        regions.put("Laguna", laguna);

        if (!regions.containsKey(province)) return false;
        HashMap<String, String[]> validCities = regions.get(province);
        if (!validCities.containsKey(city)) return false;

        String[] validBarangays = validCities.get(city);
        for (String b : validBarangays) {
            if (b.equalsIgnoreCase(barangay)) return true;
        }

        return false;
    }

    public static void main(String[] args) {
        // This main method is for testing. It needs a dummy EcommerceSystem to work.
        // We can pass 'null' since we are only testing the UI layout, and the back
        // button will simply close the window.
        SwingUtilities.invokeLater(() -> new ProfileScreen("TestUser")); // Pass a test user for testing
    }
}
