
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ViewItinerary {

    public static void showItineraries(JFrame parent, String username) {

        JDialog frame = new JDialog(parent, "My Itineraries", true);
        frame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        frame.setSize(850, 500);
        frame.setLocationRelativeTo(parent);
        frame.setLayout(new BorderLayout(10, 10));

        // Header
        JLabel title = new JLabel("My Saved Itineraries");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Table
        String[] columns = {
            "ID", "Destination", "Flight", "Hotel",
            "Transportation", "Event", "Total Cost"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);

        // Buttons
        JButton viewButton = new JButton("View");
        JButton modifyButton = new JButton("Modify");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        buttonPanel.add(refreshButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(modifyButton);
        buttonPanel.add(deleteButton);

        // Store loaded itineraries
        ArrayList<Itinerary> itineraries = new ArrayList<>();

        // Load itinerary data
        Runnable loadData = () -> {

            model.setRowCount(0);
            itineraries.clear();

            try {
                itineraries.addAll(
                        Itinerary.loadItineraries(username));

                for (Itinerary itinerary : itineraries) {

                    model.addRow(new Object[] {
                        itinerary.getId(),
                        itinerary.getDestination(),
                        display(itinerary.getFlightId()),
                        display(itinerary.getHotelId()),
                        display(itinerary.getTransportationId()),
                        display(itinerary.getEventNameAndDate()),
                        String.format("$%.2f",
                                itinerary.getTotalCost())
                    });
                }

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Unable to load itineraries: "
                        + ex.getMessage());
            }
        };

        // Get selected itinerary
        java.util.function.Supplier<Itinerary> selectedItinerary = () -> {

            int selectedRow = table.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(frame,
                        "Please select an itinerary first.");
                return null;
            }

            int modelRow = table.convertRowIndexToModel(selectedRow);

            return itineraries.get(modelRow);
        };

        // View button
        viewButton.addActionListener(e -> {

            Itinerary itinerary = selectedItinerary.get();

            if (itinerary == null) {
                return;
            }

            String details =
                    "Destination: " + itinerary.getDestination()
                    + "\nFlight ID: " + display(itinerary.getFlightId())
                    + "\nHotel ID: " + display(itinerary.getHotelId())
                    + "\nHotel Nights: " + itinerary.getHotelNights()
                    + "\nTransportation ID: "
                    + display(itinerary.getTransportationId())
                    + "\nTransportation Units: "
                    + itinerary.getTransportationUnits()
                    + "\nEvent: "
                    + display(itinerary.getEventNameAndDate())
                    + "\nTotal Cost: $"
                    + String.format("%.2f", itinerary.getTotalCost());

            JOptionPane.showMessageDialog(frame, details,
                    "Itinerary Details", JOptionPane.INFORMATION_MESSAGE);
        });

        modifyButton.addActionListener(e -> {
              Itinerary itinerary = selectedItinerary.get();

            if (itinerary == null) {
        
                return;
    }

    ModifyItinerary.showModifyItinerary(parent, username, itinerary);

             loadData.run();
        });

        // Delete button
        deleteButton.addActionListener(e -> {

            Itinerary itinerary = selectedItinerary.get();

            if (itinerary == null) {
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    frame,
                    "Are you sure you want to delete this itinerary?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {

                try {
                    Itinerary.deleteItinerary(
                            itinerary.getId(), username);

                    JOptionPane.showMessageDialog(frame,
                            "Itinerary deleted successfully!");

                    loadData.run();

                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(frame,
                            "Unable to delete itinerary: "
                            + ex.getMessage());
                }
            }
        });

        // Refresh button
        refreshButton.addActionListener(e -> loadData.run());

        frame.add(title, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        loadData.run();

        frame.setVisible(true);
    }

    private static String display(String value) {
        return value == null || value.isEmpty()
                ? "None" : value;
    }
}

