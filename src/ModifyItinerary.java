
import java.awt.*;
import java.io.IOException;
import java.util.Locale;
import javax.swing.*;

public class ModifyItinerary {

    private static class Option {
        String key;
        String label;
        double price;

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

    public static void showModifyItinerary(JFrame parent,
                                           String username,
                                           Itinerary existing) {

        
        JDialog frame = new JDialog(parent, "Modify Itinerary", true);
        frame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        frame.setSize(750, 500);
        frame.setLocationRelativeTo(parent);
        frame.setLayout(new BorderLayout(10, 10));

        // Title
        JLabel title = new JLabel("Modify Your Itinerary");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        // Destination
        JTextField destinationField =
                new JTextField(existing.getDestination(), 20);

        JButton searchButton = new JButton("Search Destination");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Destination:"));
        searchPanel.add(destinationField);
        searchPanel.add(searchButton);

        // Dropdown options
        JComboBox<Option> flightBox = new JComboBox<>();
        JComboBox<Option> hotelBox = new JComboBox<>();
        JComboBox<Option> transportBox = new JComboBox<>();
        JComboBox<Option> eventBox = new JComboBox<>();

        // Default selections
        flightBox.addItem(new Option("", "None selected", 0));
        hotelBox.addItem(new Option("", "None selected", 0));
        transportBox.addItem(new Option("", "None selected", 0));
        eventBox.addItem(new Option("", "None selected", 0));

        // Hotel nights and transportation units
        JSpinner nightsSpinner = new JSpinner(
                new SpinnerNumberModel(
                        Math.max(1, existing.getHotelNights()), 1, 365, 1));

        JSpinner unitsSpinner = new JSpinner(
                new SpinnerNumberModel(
                        Math.max(1, existing.getTransportationUnits()), 1, 365, 1));

        // Options panel
        JPanel optionsPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        optionsPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20));

        optionsPanel.add(new JLabel("Flight:"));
        optionsPanel.add(flightBox);

        optionsPanel.add(new JLabel("Hotel:"));
        optionsPanel.add(hotelBox);

        optionsPanel.add(new JLabel("Hotel nights:"));
        optionsPanel.add(nightsSpinner);

        optionsPanel.add(new JLabel("Transportation:"));
        optionsPanel.add(transportBox);

        optionsPanel.add(new JLabel("Transportation units:"));
        optionsPanel.add(unitsSpinner);

        optionsPanel.add(new JLabel("Event:"));
        optionsPanel.add(eventBox);

        // Total and save
        JLabel totalLabel = new JLabel("Estimated Total: $0.00");
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        JButton saveButton = new JButton("Save Changes");
        Runnable updateTotal = () -> {

    double total = selectedPrice(flightBox)
            + selectedPrice(hotelBox) * (int) nightsSpinner.getValue()
            + selectedPrice(transportBox) * (int) unitsSpinner.getValue()
            + selectedPrice(eventBox);

    totalLabel.setText("Estimated Total: $"
            + String.format(Locale.ROOT, "%.2f", total));
};

flightBox.addActionListener(e -> updateTotal.run());
hotelBox.addActionListener(e -> updateTotal.run());
transportBox.addActionListener(e -> updateTotal.run());
eventBox.addActionListener(e -> updateTotal.run());

nightsSpinner.addChangeListener(e -> updateTotal.run());
unitsSpinner.addChangeListener(e -> updateTotal.run());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(totalLabel);
        bottomPanel.add(saveButton);

        // Main layout
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(optionsPanel, BorderLayout.CENTER);

        frame.add(title, BorderLayout.NORTH);
        frame.add(centerPanel, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);


        final String[] searchedDestination = {""};

        searchButton.addActionListener(e -> {

            String destination = destinationField.getText().trim();

            if (destination.isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                        "Please enter a destination.");
                return;
            }

            // Clear previous options
            flightBox.removeAllItems();
            hotelBox.removeAllItems();
            transportBox.removeAllItems();
            eventBox.removeAllItems();

            flightBox.addItem(new Option("", "None selected", 0));
            hotelBox.addItem(new Option("", "None selected", 0));
            transportBox.addItem(new Option("", "None selected", 0));
            eventBox.addItem(new Option("", "None selected", 0));

            try {

                // Load flights
                for (Flight flight : Flight.loadFlights()) {
                    if (flight.getDestination().toLowerCase(Locale.ROOT)
                            .contains(destination.toLowerCase(Locale.ROOT))) {

                        flightBox.addItem(new Option(
                                String.valueOf(flight.getId()),
                                flight.getAirline() + " | "
                                + flight.getDeparture() + " to "
                                + flight.getDestination() + " | $"
                                + String.format("%.2f", flight.getPrice()),
                                flight.getPrice()));
                    }
                }

                // Load hotels
                for (Hotel hotel : Hotel.loadHotels()) {
                    if (hotel.getLocation().toLowerCase(Locale.ROOT)
                            .contains(destination.toLowerCase(Locale.ROOT))) {

                        hotelBox.addItem(new Option(
                                String.valueOf(hotel.getId()),
                                hotel.getName() + " | $"
                                + String.format("%.2f", hotel.getPrice()),
                                hotel.getPrice()));
                    }
                }

                // Load transportation
                for (transportation transport :
                        transportation.loadTransportation()) {

                    if (transport.getLocation().toLowerCase(Locale.ROOT)
                            .contains(destination.toLowerCase(Locale.ROOT))) {

                        transportBox.addItem(new Option(
                                String.valueOf(transport.getId()),
                                transport.getProvider() + " | "
                                + transport.getType() + " | $"
                                + String.format("%.2f", transport.getPrice()),
                                transport.getPrice()));
                    }
                }

                // Load events
                for (Events event : Events.loadEvents()) {
                    if (event.getLocation().toLowerCase(Locale.ROOT)
                            .contains(destination.toLowerCase(Locale.ROOT))) {

                        String key = event.getEventName()
                                + " | " + event.getdate();

                        eventBox.addItem(new Option(
                                key,
                                key + " | $" + String.format("%.2f",
                                        event.getPrice()),
                                event.getPrice()));
                    }
                }

                // Restore the existing selections
                selectOption(flightBox, existing.getFlightId());
                selectOption(hotelBox, existing.getHotelId());
                selectOption(transportBox,
                        existing.getTransportationId());
                selectOption(eventBox,
                        existing.getEventNameAndDate());

                JOptionPane.showMessageDialog(frame,
                        "Destination options loaded!");
                        searchedDestination[0] = destination;
                        updateTotal.run();

            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Unable to load options: " + ex.getMessage());
            }
        });
        
            saveButton.addActionListener(e -> {

    String destination = destinationField.getText().trim();

    if (destination.isEmpty()) {
        JOptionPane.showMessageDialog(frame,
                "Please enter a destination.");
        return;
    }

    if (!destination.equalsIgnoreCase(
            searchedDestination[0])) {
        JOptionPane.showMessageDialog(frame,
                "Search the destination before saving.");
        return;
    }

    if (!hasSelection(flightBox) && !hasSelection(hotelBox)
            && !hasSelection(transportBox)
            && !hasSelection(eventBox)) {
        JOptionPane.showMessageDialog(frame,
                "Select at least one trip option.");
        return;
    }

    int nights = hasSelection(hotelBox)
            ? (int) nightsSpinner.getValue() : 0;

    int units = hasSelection(transportBox)
            ? (int) unitsSpinner.getValue() : 0;

    double total = selectedPrice(flightBox)
            + selectedPrice(hotelBox) * nights
            + selectedPrice(transportBox) * units
            + selectedPrice(eventBox);

    Itinerary updated = new Itinerary(
            existing.getId(),
            username,
            destination,
            selectedKey(flightBox),
            selectedKey(hotelBox),
            selectedKey(transportBox),
            selectedKey(eventBox),
            nights,
            units,
            total
    );

    try {
        Itinerary.updateItinerary(updated);

        JOptionPane.showMessageDialog(frame,
                "Itinerary updated successfully!");

        frame.dispose();

    } catch (IOException ex) {
        JOptionPane.showMessageDialog(frame,
                "Unable to update itinerary: " + ex.getMessage());
    }
});
        frame.setVisible(true);

    }

    private static void selectOption(JComboBox<Option> box,
                                     String key) {

        for (int i = 0; i < box.getItemCount(); i++) {

            Option option = box.getItemAt(i);

            if (option.key.equals(key)) {
                box.setSelectedIndex(i);
                return;
            }
        }

        box.setSelectedIndex(0);
    }
    private static boolean hasSelection(JComboBox<Option> box) {
    return !selectedKey(box).isEmpty();
}
    private static String selectedKey(JComboBox<Option> box) {
    Option option = (Option) box.getSelectedItem();
    return option == null ? "" : option.key;
}

private static double selectedPrice(JComboBox<Option> box) {
    Option option = (Option) box.getSelectedItem();
    return option == null ? 0.0 : option.price;
}
}

