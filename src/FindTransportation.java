import java.awt.*;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;

public class FindTransportation {

    // Same theme colors as travelplanner.java and Dashboard.java
    private static final Color BACKGROUND = new Color(244, 249, 253);
    private static final Color LIGHT_BLUE = new Color(173, 216, 230);
    private static final Color HOVER_BLUE = new Color(145, 200, 222);
    private static final Color BORDER_BLUE = new Color(180, 205, 220);
    private static final Color DARK_TEXT = new Color(30, 55, 80);

    public static void showTransportation() {

        JFrame frame = new JFrame("Find Transportation");
        frame.setSize(650, 500);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(15, 15));
        frame.getContentPane().setBackground(BACKGROUND);

    
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LIGHT_BLUE);
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Find Transportation");
        title.setForeground(DARK_TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        // Logo next to the title, same as the dashboard
        // This is literally the same code as the other pages. I just copy-pasted it.
        // It works, so I don't care.
        ImageIcon originalLogo = new ImageIcon("logo.png");
        Image scaledLogo = originalLogo.getImage()
            .getScaledInstance(48, 48, Image.SCALE_SMOOTH);
        title.setIcon(new ImageIcon(scaledLogo));
        title.setIconTextGap(12);

        header.add(title, BorderLayout.WEST);

        
        JPanel searchPanel = new JPanel(
            new GridLayout(2, 2, 10, 15));

        searchPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 20, 25, 20));

        
        JLabel destinationLabel = new JLabel("Destination:");
        styleLabel(destinationLabel);
        JTextField destinationField = new JTextField(10);
        styleField(destinationField);

    
        JLabel typeLabel = new JLabel("Type:");
        styleLabel(typeLabel);

        String[] types = {
            "All Types",
            "Taxi",
            "Bus",
            "Train",
            "Car Rental",
            "Shuttle"
        };

        JComboBox<String> typeBox = new JComboBox<>(types);

        searchPanel.add(destinationLabel);
        searchPanel.add(destinationField);

        searchPanel.add(typeLabel);
        searchPanel.add(typeBox);

        
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.add(searchPanel, BorderLayout.NORTH);


        JTextArea resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        resultsArea.setForeground(DARK_TEXT);

        JScrollPane resultsScroll =
            new JScrollPane(resultsArea);
        resultsScroll.setBorder(BorderFactory.createLineBorder(BORDER_BLUE));

    
        JPanel bottomPanel = new JPanel();

        JButton searchButton =
            new JButton("Search Transportation");

        styleButton(searchButton);

        bottomPanel.add(searchButton);

        searchButton.addActionListener(e -> {

            String destination =
                destinationField.getText().trim();

            String selectedType =
                (String) typeBox.getSelectedItem();


            if (destination.isEmpty()) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Please enter a destination.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);

                return;
            }

            ArrayList<transportation> transportationList;

            try {
                transportationList =
                    transportation.loadTransportation();

            } catch (RuntimeException ex) {

                resultsArea.setText(
                    "Unable to load transportation data.");

                return;
            }

            resultsArea.setText("");

            boolean found = false;

            for (transportation transport : transportationList) {

                boolean locationMatches =
                    transport.getLocation()
                        .toLowerCase(Locale.ROOT)
                        .contains(
                            destination.toLowerCase(Locale.ROOT));

                boolean typeMatches =
                    selectedType.equals("All Types") ||
                    transport.getType()
                        .equalsIgnoreCase(selectedType);

                if (locationMatches && typeMatches) {

                    resultsArea.append(
                        "Provider: " + transport.getProvider() +
                        "\nType: " + transport.getType() +
                        "\nLocation: " + transport.getLocation() +
                        "\nPrice: $" +
                            String.format("%.2f",
                                transport.getPrice()) +
                        " " + transport.getPriceUnit() +
                        "\n-----------------------------\n\n");

                    found = true;
                }
            }

            if (!found) {

                resultsArea.setText(
                    "No matching transportation found in "
                    + destination);
            }

            resultsArea.setCaretPosition(0);
        });

        // See-through panels, so the background color shows
        searchPanel.setOpaque(false);
        bottomPanel.setOpaque(false);
        formContainer.setOpaque(false);
        frame.add(header, BorderLayout.NORTH);
        frame.add(formContainer, BorderLayout.WEST);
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
