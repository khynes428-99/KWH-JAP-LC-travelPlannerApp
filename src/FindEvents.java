import java.util.ArrayList;
import java.awt.*;
import javax.swing.*;

public class FindEvents {
    public static void showEvents() {

        JFrame frame = new JFrame("Find Events");
        frame.setSize(650, 500);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(15,15));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(35, 75, 105));
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20));

            JLabel title = new JLabel("Find Events");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 26));

        header.add(title, BorderLayout.WEST);

        // Search form
        JPanel searchPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        searchPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Results area
        JTextArea resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Arial", Font.PLAIN, 14));

        JScrollPane resultsScroll = new JScrollPane(resultsArea);

        // Destination
        JLabel destinationLabel = new JLabel("Destination:");
        JTextField destinationField = new JTextField();

        // Event category
        JLabel categoryLabel = new JLabel("Event Category:");

        String[] categories = {
                "All Events",
                "Music",
                "Festivals",
                "Sports",
                "Attractions"
        };

        JComboBox<String> categoryBox =
                new JComboBox<>(categories);

        searchPanel.add(destinationLabel);
        searchPanel.add(destinationField);

        searchPanel.add(categoryLabel);
        searchPanel.add(categoryBox);

        // Search button
        JPanel bottomPanel = new JPanel();

        JButton searchButton = new JButton("Search Events");
        searchButton.setFont(new Font("Arial", Font.BOLD, 16));

        bottomPanel.add(searchButton);

        // Search action
        searchButton.addActionListener(e -> {

            String destination =
                    destinationField.getText().trim();

            String selectedCategory =
                    (String) categoryBox.getSelectedItem();

            if (destination.isEmpty()) {

                JOptionPane.showMessageDialog(
                        frame,
                        "Please enter a destination.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            // Load events from CSV
            ArrayList<Events> events = Events.loadEvents();

            // Clear previous results
            resultsArea.setText("");

            boolean found = false;

            // Search events
            for (Events event : events) {

                boolean matchesDestination =
                        event.getLocation().toLowerCase()
                                .contains(destination.toLowerCase());

                boolean matchesCategory =
                        selectedCategory.equals("All Events") ||
                        event.getCategory().equalsIgnoreCase(selectedCategory);

                if (matchesDestination && matchesCategory) {

                    String priceText;

                    if (event.getPrice() == 0) {
                        priceText = "Free";
                    } else {
                        priceText = "$" + String.format("%.2f",
                                event.getPrice());
                    }

                    resultsArea.append(
                            "Event: " + event.getEventName() +
                            "\nLocation: " + event.getLocation() +
                            "\nDate: " + event.getdate() +
                            "\nCategory: " + event.getCategory() +
                            "\nPrice: " + priceText +
                            "\nDescription: " + event.getDescription() +
                            "\n-----------------------------\n");

                    found = true;
                }
            }

            if (!found) {
                resultsArea.setText(
                        "No events found in " + destination);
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
