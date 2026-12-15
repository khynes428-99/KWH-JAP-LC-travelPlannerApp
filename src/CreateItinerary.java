import java.awt.*;
import java.io.IOException;
import java.util.Locale;
import javax.swing.*;

public class CreateItinerary {

    private static class Option {
        final String key;
        final String label;
        final double price;

        Option(String key, String label, double price) {
            this.key = key;
            this.label = label;
            this.price = price;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public static void showCreateItinerary(JFrame parent, String username) {

        JDialog frame = new JDialog(parent, "Create Itinerary", true);
        frame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(15, 15));
        frame.getContentPane().setBackground(new Color(244, 249, 253));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(173, 216, 230));
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel title = new JLabel("Create Itinerary");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(new Color(30, 55, 80));
        header.add(title, BorderLayout.WEST);
        
            // Logo next to the title, same as the dashboard
                ImageIcon originalLogo = new ImageIcon("logo.png");
        Image scaledLogo = originalLogo.getImage()
            .getScaledInstance(48, 48, Image.SCALE_SMOOTH);
        title.setIcon(new ImageIcon(scaledLogo));
        title.setIconTextGap(12);

        JTextField destinationField = new JTextField(20);
        JButton searchButton = new JButton("Search Destination");
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Destination:"));
        searchPanel.add(destinationField);
        searchPanel.add(searchButton);

        JComboBox<Option> flightBox = new JComboBox<>();
        JComboBox<Option> hotelBox = new JComboBox<>();
        JComboBox<Option> transportBox = new JComboBox<>();
        JComboBox<Option> eventBox = new JComboBox<>();
        JComboBox<?>[] boxes = {flightBox, hotelBox, transportBox, eventBox};
        for (JComboBox<?> box : boxes) {
            box.setEnabled(false);
        }

        JSpinner nightsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 365, 1));
        JSpinner unitsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 365, 1));

        JPanel optionsPanel = new JPanel(new GridBagLayout());
        optionsPanel.setOpaque(false);
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));
        addRow(optionsPanel, 0, "Flight:", flightBox);
        addRow(optionsPanel, 1, "Hotel:", hotelBox);
        addRow(optionsPanel, 2, "Hotel nights:", nightsSpinner);
        addRow(optionsPanel, 3, "Transportation:", transportBox);
        addRow(optionsPanel, 4, "Transport units (rides/days/etc.):", unitsSpinner);
        addRow(optionsPanel, 5, "Event:", eventBox);

        JLabel statusLabel = new JLabel("Enter a destination to load available options.");
        addRow(optionsPanel, 6, "Results:", statusLabel);
        JLabel estimateNote = new JLabel("Estimate: one traveler, one-way flight, one event ticket; hotel price per night.");
        addRow(optionsPanel, 7, "Cost basis:", estimateNote);

        JLabel totalLabel = new JLabel("Estimated Total: $0.00");
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        JButton saveButton = new JButton("Save Itinerary");
        saveButton.setEnabled(false);
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        bottomPanel.setOpaque(false);
        bottomPanel.add(totalLabel);
        bottomPanel.add(saveButton);

        Runnable updateTotal = () -> {
            nightsSpinner.setEnabled(hasSelection(hotelBox));
            unitsSpinner.setEnabled(hasSelection(transportBox));
            double total = selectedPrice(flightBox)
                    + selectedPrice(hotelBox) * (int) nightsSpinner.getValue()
                    + selectedPrice(transportBox) * (int) unitsSpinner.getValue()
                    + selectedPrice(eventBox);
            totalLabel.setText("Estimated Total: $" + money(total));
        };
        for (JComboBox<?> box : boxes) {
            box.addActionListener(e -> updateTotal.run());
        }
        nightsSpinner.addChangeListener(e -> updateTotal.run());
        unitsSpinner.addChangeListener(e -> updateTotal.run());
        updateTotal.run();

        final String[] searchedDestination = {""};

        searchButton.addActionListener(e -> {
            String destination = destinationField.getText().trim();
            searchedDestination[0] = "";
            saveButton.setEnabled(false);
            reset(flightBox);
            reset(hotelBox);
            reset(transportBox);
            reset(eventBox);
            nightsSpinner.setValue(1);
            unitsSpinner.setValue(1);

            if (destination.isEmpty()) {
                statusLabel.setText("Please enter a destination.");
                return;
            }

            try {
                for (Flight flight : Flight.loadFlights()) {
                    if (matches(flight.getDestination(), destination)) {
                        flightBox.addItem(new Option(String.valueOf(flight.getId()),
                                flight.getAirline() + " | " + flight.getDeparture()
                                + " to " + flight.getDestination() + " | "
                                + flight.getDate() + " " + flight.getDepartureTime()
                                + " | $" + money(flight.getPrice()), flight.getPrice()));
                    }
                }

                for (Hotel hotel : Hotel.loadHotels()) {
                    if (matches(hotel.getLocation(), destination)) {
                        hotelBox.addItem(new Option(String.valueOf(hotel.getId()),
                                hotel.getName() + " | $" + money(hotel.getPrice())
                                + " | Rating: " + hotel.getRating(), hotel.getPrice()));
                    }
                }

                for (transportation transport : transportation.loadTransportation()) {
                    if (matches(transport.getLocation(), destination)) {
                        transportBox.addItem(new Option(String.valueOf(transport.getId()),
                                transport.getProvider() + " | " + transport.getType()
                                + " | $" + money(transport.getPrice()) + " "
                                + transport.getPriceUnit(), transport.getPrice()));
                    }
                }

                for (Events event : Events.loadEvents()) {
                    if (matches(event.getLocation(), destination)) {
                        // The current Events class has no ID.
                        String key = event.getEventName() + " | " + event.getdate();
                        eventBox.addItem(new Option(key,
                                key + " | " + event.getCategory() + " | $"
                                + money(event.getPrice()), event.getPrice()));
                    }
                }
            } catch (RuntimeException ex) {
                reset(flightBox);
                reset(hotelBox);
                reset(transportBox);
                reset(eventBox);
                statusLabel.setText("Unable to load trip options.");
                JOptionPane.showMessageDialog(frame, ex.getMessage(),
                        "Search Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            for (JComboBox<?> box : boxes) {
                box.setEnabled(box.getItemCount() > 1);
            }
            statusLabel.setText((flightBox.getItemCount() - 1) + " flights, "
                    + (hotelBox.getItemCount() - 1) + " hotels, "
                    + (transportBox.getItemCount() - 1) + " transport, "
                    + (eventBox.getItemCount() - 1) + " events");
            searchedDestination[0] = destination;
            saveButton.setEnabled(true);
            updateTotal.run();
        });

        saveButton.addActionListener(e -> {
            if (!destinationField.getText().trim().equalsIgnoreCase(searchedDestination[0])) {
                JOptionPane.showMessageDialog(frame, "Search the new destination first.");
                return;
            }
            if (!hasSelection(flightBox) && !hasSelection(hotelBox)
                    && !hasSelection(transportBox) && !hasSelection(eventBox)) {
                JOptionPane.showMessageDialog(frame, "Select at least one trip option.");
                return;
            }

            int nights = hasSelection(hotelBox) ? (int) nightsSpinner.getValue() : 0;
            int units = hasSelection(transportBox) ? (int) unitsSpinner.getValue() : 0;
            double total = selectedPrice(flightBox) + selectedPrice(hotelBox) * nights
                    + selectedPrice(transportBox) * units + selectedPrice(eventBox);

            Itinerary itinerary = new Itinerary(username, searchedDestination[0],
                    selectedKey(flightBox), selectedKey(hotelBox),
                    selectedKey(transportBox), selectedKey(eventBox), nights, units, total);
            try {
                Itinerary.saveItinerary(itinerary);
                JOptionPane.showMessageDialog(frame, "Itinerary saved successfully!");
                frame.dispose();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Unable to save itinerary: " + ex.getMessage(),
                        "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(searchPanel, BorderLayout.NORTH);
        center.add(optionsPanel, BorderLayout.CENTER);
        frame.add(header, BorderLayout.NORTH);
        frame.add(center, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);
        frame.setSize(920, 500);
        frame.setMinimumSize(new Dimension(760, 460));
        frame.setLocationRelativeTo(parent);
        frame.setVisible(true);
    }

    private static void addRow(JPanel panel, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(5, 5, 5, 10);
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, c);
    }

    private static boolean matches(String location, String destination) {
        return location.trim().equalsIgnoreCase(destination.trim());
    }

    private static void reset(JComboBox<Option> box) {
        box.removeAllItems();
        box.addItem(new Option("", "None selected", 0.0));
        box.setEnabled(false);
    }

    private static String selectedKey(JComboBox<Option> box) {
        Option option = (Option) box.getSelectedItem();
        return option == null ? "" : option.key;
    }

    private static boolean hasSelection(JComboBox<Option> box) {
        return !selectedKey(box).isEmpty();
    }

    private static double selectedPrice(JComboBox<Option> box) {
        Option option = (Option) box.getSelectedItem();
        return option == null ? 0.0 : option.price;
    }

    private static String money(double amount) {
        return String.format(Locale.ROOT, "%.2f", amount);
    }
}