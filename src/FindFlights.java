import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class FindFlights {

    public static void showFlights() {

        JFrame frame = new JFrame("Find Flights");
        frame.setSize(650, 500);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(15, 15));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(35, 75, 105));
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Find Flights");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 26));

        header.add(title, BorderLayout.WEST);

        // Search form
        JPanel searchPanel = new JPanel(
            new GridLayout(4, 2, 10, 15));

        searchPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Departure location
        JLabel departureLabel = new JLabel("Departure:");
        JTextField departureField = new JTextField();

        // Destination
        JLabel destinationLabel = new JLabel("Destination:");
        JTextField destinationField = new JTextField();

        // Departure date
        JLabel dateLabel = new JLabel("Departure Date:");
        JTextField dateField = new JTextField();
        dateField.setToolTipText("Example: 2026-12-15");

        // Number of passengers
        JLabel passengersLabel = new JLabel("Passengers:");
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
        resultsArea.setFont(
            new Font("Arial", Font.PLAIN, 14));

        JScrollPane resultsScroll =
            new JScrollPane(resultsArea);

        // Search button
        JPanel bottomPanel = new JPanel();

        JButton searchButton = new JButton("Search Flights");
        searchButton.setFont(
            new Font("Arial", Font.BOLD, 16));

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
        frame.add(header, BorderLayout.NORTH);
        frame.add(searchPanel, BorderLayout.WEST);
        frame.add(resultsScroll, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}