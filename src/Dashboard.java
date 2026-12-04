import java.awt.*;
import javax.swing.*;

public class Dashboard {

        public static void showDashboard(
            accountcreation accounts, String username) {

    
        JFrame frame = new JFrame("Travel Planner");
        frame.setSize(700,500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(15,15));

        JPanel header = new JPanel();
        header.setBackground(new Color(35, 75, 105));
        header.setLayout(new BorderLayout());
        header.setBorder( BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Travel Planner");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 28));

        header.add (title, BorderLayout.WEST);

            
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 15, 15));

        buttonPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        JButton  itineraryButton = new JButton("Create Itenerary");
        JButton  hotelButton = new JButton("Find Hotels");
        JButton  flightButton = new JButton("Find Flights");
        JButton  viewItineraryButton = new JButton("View Itenerary");
        JButton  findEventsButton = new JButton("Find Nearby Events");
        JButton  findTransportationButton = new JButton("Find Transportation");

        Font buttonFont = new Font("Arial", Font.BOLD, 18);

        itineraryButton.setFont(buttonFont);
        hotelButton.setFont(buttonFont);
        flightButton.setFont(buttonFont);
        viewItineraryButton.setFont(buttonFont);
        findEventsButton.setFont(buttonFont);
        findTransportationButton.setFont(buttonFont);

        itineraryButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame, "iternerary button hit");

    });

        hotelButton.addActionListener(e -> {
            FindHotels.showHotels();

    });

        flightButton.addActionListener(e -> {
            FindFlights.showFlights();

    });

        viewItineraryButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame, "View button hit");

    });
        findEventsButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame, "event button hit");

    });
        findTransportationButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame, "You did it you hit the button you hit yipeee");

    });

    buttonPanel.add(itineraryButton);
    buttonPanel.add(hotelButton);
    buttonPanel.add(flightButton);
    buttonPanel.add(viewItineraryButton);
    buttonPanel.add(findEventsButton);
    buttonPanel.add(findTransportationButton);
    
     
    JPanel accountPanel = new JPanel();
    accountPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

    
    JButton accountButton = new JButton("Account");
    accountButton.setFont(new Font("Arial", Font.BOLD, 18));

    
    accountPanel.add(accountButton);

    
   
accountButton.addActionListener(e -> {

    
    frame.dispose();

    
    AccountPage.showAccountPage(accounts, username);

});

    frame.add(header, BorderLayout.NORTH);
    frame.add(buttonPanel, BorderLayout.CENTER);
    frame.add(accountPanel, BorderLayout.SOUTH);

    frame.setLocationRelativeTo(null);
    frame.setVisible(true);

    }


}
