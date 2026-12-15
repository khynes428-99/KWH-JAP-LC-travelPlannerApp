import java.util.ArrayList;
import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;

public class FindEvents {

    // Same theme colors as travelplanner.java and Dashboard.java
    // I wanted another comment here so...
    // INTRODUCING OUR FAVORITE COLOR WHITEN'T! IT'S ALMOST WHITE, BUT NOT QUITE!
    private static final Color BACKGROUND = new Color(244, 249, 253);
    private static final Color LIGHT_BLUE = new Color(173, 216, 230);
    private static final Color HOVER_BLUE = new Color(145, 200, 222);
    private static final Color BORDER_BLUE = new Color(180, 205, 220);
    private static final Color DARK_TEXT = new Color(30, 55, 80);
    // Nothing cool happens. Same design different page. 
    public static void showEvents() {

        JFrame frame = new JFrame("Find Events");
        frame.setSize(650, 500);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(15,15));
        frame.getContentPane().setBackground(BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LIGHT_BLUE);
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20));

            JLabel title = new JLabel("Find Events");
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
        JPanel searchPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        searchPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Results area
        JTextArea resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        resultsArea.setForeground(DARK_TEXT);

        JScrollPane resultsScroll = new JScrollPane(resultsArea);
        resultsScroll.setBorder(BorderFactory.createLineBorder(BORDER_BLUE));

        // Destination
        JLabel destinationLabel = new JLabel("Destination:");
        styleLabel(destinationLabel);
        JTextField destinationField = new JTextField();
        styleField(destinationField);

        // Event category
        JLabel categoryLabel = new JLabel("Event Category:");
        styleLabel(categoryLabel);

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
        styleButton(searchButton);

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
    // This was pretty much all just ctrl + c and ctrl + v after the first one... lol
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

// Some day there will be a very comical font... comic... sans... 
