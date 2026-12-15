import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;

public class ViewItinerary {

    // Same theme colors as travelplanner.java and Dashboard.java
    // This is the last one I needed to do. I am free! FREE! FREEDOM! 
    // I can see the light at the end of the horizon!
    // HATSUNE MIKU?!?!?
    private static final Color BACKGROUND = new Color(244, 249, 253);
    private static final Color LIGHT_BLUE = new Color(173, 216, 230);
    private static final Color HOVER_BLUE = new Color(145, 200, 222);
    private static final Color BORDER_BLUE = new Color(180, 205, 220);
    private static final Color DARK_TEXT = new Color(30, 55, 80);
    // EVIL RED BUTTON RETURNS! EXTRA RED EDITION!
    private static final Color RED = new Color(200, 60, 60);
    // Dark, Darker, Yet Darker.
    // Undertale Reference!
    private static final Color HOVER_RED = new Color(170, 40, 40);

    public static void showItineraries(JFrame parent, String username) {

        JDialog frame = new JDialog(parent, "My Itineraries", true);
        frame.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        frame.setSize(850, 500);
        frame.setLocationRelativeTo(parent);
        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(BACKGROUND);

        // Header
        JLabel title = new JLabel("My Saved Itineraries");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(DARK_TEXT);

        // Light blue header with the logo, same as the dashboard
        title.setOpaque(true);
        title.setBackground(LIGHT_BLUE);
        title.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        ImageIcon originalLogo = new ImageIcon("logo.png");
        Image scaledLogo = originalLogo.getImage()
            .getScaledInstance(48, 48, Image.SCALE_SMOOTH);
        title.setIcon(new ImageIcon(scaledLogo));
        title.setIconTextGap(12);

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
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setForeground(DARK_TEXT);
        table.setGridColor(BORDER_BLUE);
        table.setSelectionBackground(LIGHT_BLUE);
        table.setSelectionForeground(DARK_TEXT);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.getTableHeader().setBackground(LIGHT_BLUE);
        table.getTableHeader().setForeground(DARK_TEXT);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_BLUE));
        scrollPane.getViewport().setBackground(Color.WHITE);

        // Buttons
        JButton viewButton = new JButton("View");
        styleButton(viewButton, LIGHT_BLUE, HOVER_BLUE, DARK_TEXT);
        JButton modifyButton = new JButton("Modify");
        styleButton(modifyButton, LIGHT_BLUE, HOVER_BLUE, DARK_TEXT);
        JButton deleteButton = new JButton("Delete");
        styleButton(deleteButton, RED, HOVER_RED, Color.WHITE);
        JButton refreshButton = new JButton("Refresh");
        styleButton(refreshButton, LIGHT_BLUE, HOVER_BLUE, DARK_TEXT);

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

        // See-through panel, so the background color shows
        buttonPanel.setOpaque(false);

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

    // Same button style as the other windows, with its own colors
    private static void styleButton(JButton button, Color normal,
                                    Color hover, Color text) {
        button.setUI(new BasicButtonUI());
        button.setBackground(normal);
        button.setForeground(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.getModel().addChangeListener(e -> button.setBackground(
            button.getModel().isRollover() ? hover : normal
        ));
    }
}
