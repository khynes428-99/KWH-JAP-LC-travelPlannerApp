import java.awt.*;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.*;

public class FindTransportation {

    public static void showTransportation() {

        JFrame frame = new JFrame("Find Transportation");
        frame.setSize(650, 500);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(15, 15));

    
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(35, 75, 105));
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Find Transportation");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 26));

        header.add(title, BorderLayout.WEST);

        
        JPanel searchPanel = new JPanel(
            new GridLayout(2, 2, 10, 15));

        searchPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 20, 25, 20));

        
        JLabel destinationLabel = new JLabel("Destination:");
        JTextField destinationField = new JTextField(10);

    
        JLabel typeLabel = new JLabel("Type:");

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
        resultsArea.setFont(
            new Font("Arial", Font.PLAIN, 14));

        JScrollPane resultsScroll =
            new JScrollPane(resultsArea);

    
        JPanel bottomPanel = new JPanel();

        JButton searchButton =
            new JButton("Search Transportation");

        searchButton.setFont(
            new Font("Arial", Font.BOLD, 16));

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

        frame.add(header, BorderLayout.NORTH);
        frame.add(formContainer, BorderLayout.WEST);
        frame.add(resultsScroll, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}