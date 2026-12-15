import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;

public class FindFlights {

    // Same theme colors as travelplanner.java and Dashboard.java
    // Whiten't
    // Again, pretty much identical themeing to the other windows. Check travelplanner.java
    // I even compared the code, they're almost 1:1 
    private static final Color BACKGROUND = new Color(244, 249, 253);
    // Fun Fact: I originally picked this color by randomly clicking a color wheel!
    private static final Color LIGHT_BLUE = new Color(173, 216, 230);
    private static final Color HOVER_BLUE = new Color(145, 200, 222);
    private static final Color BORDER_BLUE = new Color(180, 205, 220);
    private static final Color DARK_TEXT = new Color(30, 55, 80);

    public static void showFlights() {

        JFrame frame = new JFrame("Find Flights");
        frame.setSize(650, 500);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(15, 15));
        frame.getContentPane().setBackground(BACKGROUND);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LIGHT_BLUE);
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Find Flights");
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
        JPanel searchPanel = new JPanel(
            new GridLayout(4, 2, 10, 15));

        searchPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Departure location
        JLabel departureLabel = new JLabel("Departure:");
        styleLabel(departureLabel);
        JTextField departureField = new JTextField();
        styleField(departureField);

        // Destination
        JLabel destinationLabel = new JLabel("Destination:");
        styleLabel(destinationLabel);
        JTextField destinationField = new JTextField();
        styleField(destinationField);

        // Departure date
        JLabel dateLabel = new JLabel("Departure Date:");
        styleLabel(dateLabel);
        JTextField dateField = new JTextField();
        styleField(dateField);
        dateField.setToolTipText("Example: 2026-12-15");

        // Number of passengers
        JLabel passengersLabel = new JLabel("Passengers:");
        styleLabel(passengersLabel);
        JSpinner passengersSpinner = new JSpinner(
            new SpinnerNumberModel(1, 1, 20, 1));

        searchPanel.add(departureLabel);
        searchPanel.add(departureField);

        searchPanel.add(destinationLabel);
        searchPanel.add(destinationField);

        searchPanel.add(dateLabel);
        searchPanel.add(dateField);

        searchPanel.add(passengersLabel);
        searchPanel.add(passengersSpinner);

        // Results area
        JTextArea resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        resultsArea.setForeground(DARK_TEXT);

        JScrollPane resultsScroll =
            new JScrollPane(resultsArea);
        resultsScroll.setBorder(BorderFactory.createLineBorder(BORDER_BLUE));

        // Search button
        JPanel bottomPanel = new JPanel();

        JButton searchButton = new JButton("Search Flights");
        styleButton(searchButton);

        bottomPanel.add(searchButton);

        // Search action
        searchButton.addActionListener(e -> {

            String departure = departureField.getText().trim();
            String destination = destinationField.getText().trim();
            String date = dateField.getText().trim();

            int passengers = (int) passengersSpinner.getValue();

            // Check for missing information
            if (departure.isEmpty() ||
                destination.isEmpty() ||
                date.isEmpty()) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);

                return;
            }

            // Load flights from CSV
            ArrayList<Flight> flights;

            try {
                flights = Flight.loadFlights();
            } catch (RuntimeException ex) {
                resultsArea.setText("Unable to load flight data.");
                return;
            }

            // Clear previous search results
            resultsArea.setText("");

            boolean found = false;

            // Search through available flights
            for (Flight flight : flights) {

                if (flight.getDeparture().equalsIgnoreCase(departure) &&
                    flight.getDestination().equalsIgnoreCase(destination) &&
                    flight.getDate().equals(date)) {

                    resultsArea.append(
                        "Airline: " + flight.getAirline() +
                        "\nDeparture: " + flight.getDeparture() +
                        "\nDestination: " + flight.getDestination() +
                        "\nDate: " + flight.getDate() +
                        "\nDeparture Time: " + flight.getDepartureTime() +
                        "\nArrival Time: " + flight.getArrivalTime() +
                        "\nPrice per Passenger: $" +
                            String.format("%.2f", flight.getPrice()) +
                        "\nTotal Price: $" +
                            String.format("%.2f",
                                flight.getPrice() * passengers) +
                        "\n-----------------------------------\n\n");

                    found = true;
                }
            }

            // Display message if no flights match
            if (!found) {
                resultsArea.setText("No matching flights found.");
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
