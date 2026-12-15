import java.util.ArrayList;
import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;

public class FindHotels {

    // Same theme colors as travelplanner.java and Dashboard.java
    // I've run out of things to say. Same UI. 
    private static final Color BACKGROUND = new Color(244, 249, 253);
    private static final Color LIGHT_BLUE = new Color(173, 216, 230);
    private static final Color HOVER_BLUE = new Color(145, 200, 222);
    private static final Color BORDER_BLUE = new Color(180, 205, 220);
    private static final Color DARK_TEXT = new Color(30, 55, 80);

    public static void showHotels() {

        JFrame frame = new JFrame("Find Hotels");
        frame.setSize(650, 500);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(15, 15));
        frame.getContentPane().setBackground(BACKGROUND);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LIGHT_BLUE);
        header.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Find Hotels");
        title.setForeground(DARK_TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        // Logo next to the title, same as the dashboard
        ImageIcon originalLogo = new ImageIcon("logo.png");
        Image scaledLogo = originalLogo.getImage()
            .getScaledInstance(48, 48, Image.SCALE_SMOOTH);
        title.setIcon(new ImageIcon(scaledLogo));
        title.setIconTextGap(12);

        header.add(title, BorderLayout.WEST);

        // Search form
        JPanel searchPanel = new JPanel(new GridLayout(4, 2, 10, 15));
        JTextArea resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        resultsArea.setForeground(DARK_TEXT);

        JScrollPane resultsScroll = new JScrollPane(resultsArea);
        resultsScroll.setBorder(BorderFactory.createLineBorder(BORDER_BLUE));

        searchPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Destination
        JLabel destinationLabel = new JLabel("Destination:");
        styleLabel(destinationLabel);
        JTextField destinationField = new JTextField();
        styleField(destinationField);

        // Check-in date
        JLabel checkInLabel = new JLabel("Check-in Date:");
        styleLabel(checkInLabel);
        JTextField checkInField = new JTextField();
        styleField(checkInField);
        checkInField.setToolTipText("Example: 2026-12-15");

        // Check-out date
        JLabel checkOutLabel = new JLabel("Check-out Date:");
        styleLabel(checkOutLabel);
        JTextField checkOutField = new JTextField();
        styleField(checkOutField);
        checkOutField.setToolTipText("Example: 2026-12-20");

        // Number of guests
        JLabel guestsLabel = new JLabel("Number of Guests:");
        styleLabel(guestsLabel);
        JSpinner guestsSpinner = new JSpinner(
                new SpinnerNumberModel(2, 1, 20, 1));

        searchPanel.add(destinationLabel);
        searchPanel.add(destinationField);

        searchPanel.add(checkInLabel);
        searchPanel.add(checkInField);

        searchPanel.add(checkOutLabel);
        searchPanel.add(checkOutField);

        searchPanel.add(guestsLabel);
        searchPanel.add(guestsSpinner);

        // Search button
        JPanel bottomPanel = new JPanel();

        JButton searchButton = new JButton("Search Hotels");
        styleButton(searchButton);

        bottomPanel.add(searchButton);

        // Search action
        searchButton.addActionListener(e -> {

            String destination = destinationField.getText().trim();
            String checkIn = checkInField.getText().trim();
            String checkOut = checkOutField.getText().trim();

            int guests = (int) guestsSpinner.getValue();

            if (destination.isEmpty() ||
                    checkIn.isEmpty() ||
                    checkOut.isEmpty()) {

                JOptionPane.showMessageDialog(
                        frame,
                        "Please fill in all fields.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

        });
        searchButton.addActionListener(e -> {

            String destination = destinationField.getText().trim();
            String checkIn = checkInField.getText().trim();
            String checkOut = checkOutField.getText().trim();

            int guests = (int) guestsSpinner.getValue();

            if (destination.isEmpty() ||
                    checkIn.isEmpty() ||
                    checkOut.isEmpty()) {

                JOptionPane.showMessageDialog(
                        frame,
                        "Please fill in all fields.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            // Load hotels from CSV
            ArrayList<Hotel> hotels = Hotel.loadHotels();

            // Clear previous search results
            resultsArea.setText("");

            boolean found = false;

            for (Hotel hotel : hotels) {

                if (hotel.getLocation().toLowerCase()
                        .contains(destination.toLowerCase())) {

                    resultsArea.append(
                            "Hotel: " + hotel.getName() +
                                    "\nLocation: " + hotel.getLocation() +
                                    "\nPrice: $" + hotel.getPrice() +
                                    "\nRating: " + hotel.getRating() +
                                    "\n-----------------------------\n");

                    found = true;
                }
            }

            if (!found) {
                resultsArea.setText("No hotels found in " + destination);
            }
        });

// Add components
        // See-through panels, so the background color shows
        searchPanel.setOpaque(false);
        bottomPanel.setOpaque(false);
frame.add(header, BorderLayout.NORTH);
frame.add(searchPanel, BorderLayout.WEST);
frame.add(resultsScroll, BorderLayout.CENTER);
frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // Same button style as the other windows
    private static void styleButton(JButton button) {
        button.setUI(new BasicButtonUI());
        button.setBackground(LIGHT_BLUE);
        button.setForeground(DARK_TEXT);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.getModel().addChangeListener(e -> button.setBackground(
            button.getModel().isRollover() ? HOVER_BLUE : LIGHT_BLUE
        ));
    }

    // Same text field style as the login page
    private static void styleField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(DARK_TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_BLUE),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
    }

    // Dark blue text for the form labels
    private static void styleLabel(JLabel label) {
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setForeground(DARK_TEXT);
    }
}
