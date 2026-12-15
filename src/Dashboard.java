import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
 
public class Dashboard {
    // Remembers the open dashboard so other windows can close it.
    private static JFrame dashboardFrame;
    // Carried over from travelplanner.java, These are our theme colors. 
    // If you change these, change them everywhere or the differnt windows won't match
    private static final Color BACKGROUND = new Color(244, 249, 253);
    private static final Color LIGHT_BLUE = new Color(173, 216, 230);
    private static final Color HOVER_BLUE = new Color(145, 200, 222);
   // private static final Color BORDER_BLUE = new Color(180, 205, 220); // unused, but keeping it here just in case we need it
    private static final Color DARK_TEXT = new Color(30, 55, 80);

    // Closes the dashboard, e.g. when the user logs out
    public static void closeDashboard() {
        if (dashboardFrame != null) {
         // Dispose instead of closing everything
        dashboardFrame.dispose();
        dashboardFrame = null;
    }
}
 
    public static void showDashboard(
            accountcreation accounts, String username) {
        JFrame frame = new JFrame("Travel Planner");
        dashboardFrame = frame;
        frame.setSize(700,400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(15,15));
        frame.getContentPane().setBackground(BACKGROUND);

        
 
        JPanel header = new JPanel();
        header.setBackground(new Color(173, 216, 230));
        header.setLayout(new BorderLayout());
        header.setBorder( BorderFactory.createEmptyBorder(20, 20, 20, 20));
 
        JLabel title = new JLabel("Travel Planner");
        title.setForeground(DARK_TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
 
        // Guess who's back? Back again? logo.png, tell a friend. 
        ImageIcon originalLogo = new ImageIcon("logo.png");
        Image scaledLogo = originalLogo.getImage()
            .getScaledInstance(48, 48, Image.SCALE_SMOOTH);
        title.setIcon(new ImageIcon(scaledLogo));
        title.setIconTextGap(12);
 
        header.add (title, BorderLayout.WEST);

        // Username on the right of the header, also opens the account page
        // Might be a replacement for the account button at the bottom?
        JButton usernameButton = new JButton(username);
        usernameButton.setUI(new BasicButtonUI());
        usernameButton.setBackground(LIGHT_BLUE);
        usernameButton.setForeground(DARK_TEXT);
        usernameButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        usernameButton.setOpaque(true);
        usernameButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        usernameButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        usernameButton.getModel().addChangeListener(e -> usernameButton.setBackground(
            usernameButton.getModel().isRollover() ? HOVER_BLUE : LIGHT_BLUE
        ));
        usernameButton.addActionListener(e -> {
            AccountPage.showAccountPage(accounts, username);
        });

        // A wrapper centers the button vertically in the header
        JPanel userPanel = new JPanel(new GridBagLayout());
        userPanel.setOpaque(false);
        userPanel.add(usernameButton);
        header.add(userPanel, BorderLayout.EAST);
 
        // One column of buttons, top to bottom
        JPanel buttonPanel = new JPanel(new GridLayout(0, 3, 40, 12));
        buttonPanel.setOpaque(false);
 
        JButton  itineraryButton = new JButton("Create Itinerary");
        JButton  viewItineraryButton = new JButton("View Itinerary");
        JButton  hotelButton = new JButton("Find Hotels");
        JButton  flightButton = new JButton("Find Flights");
        JButton  findTransportation = new JButton("Find Transportation");
        JButton  findEvents = new JButton("Find Events");
        JButton  accountButton = new JButton("Account");
 
        itineraryButton.addActionListener(e -> {
            CreateItinerary.showCreateItinerary(frame, username);
        });
 
        viewItineraryButton.addActionListener(e -> {
            ViewItinerary.showItineraries(frame, username);
        });
 
        hotelButton.addActionListener(e -> {
            FindHotels.showHotels();
        });
 
        flightButton.addActionListener(e -> {
            FindFlights.showFlights();
        });
        
        findEvents.addActionListener(e -> {
            FindEvents.showEvents();
        });

        findTransportation.addActionListener(e -> {
            FindTransportation.showTransportation();
        });
 
        accountButton.addActionListener(e -> {
            AccountPage.showAccountPage(accounts, username);
        });
 
        // Added to the column in the order they appear on screen
        JButton[] buttons = {
            itineraryButton, viewItineraryButton, hotelButton,
            flightButton, findTransportation, findEvents
        };
 
        for (JButton button : buttons) {
            styleButton(button);
            buttonPanel.add(button);
        }
 
        // Keeps the buttons as rectangles at the top instead of stretching
        JPanel sidePanel = new JPanel(new BorderLayout());
        sidePanel.setOpaque(false);
        sidePanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 0));
        sidePanel.add(buttonPanel, BorderLayout.NORTH);
 
        // This is specifically for the account button to be set to the bottom.
        // It wouldn't be properly centered if elft in the other grid. 
        styleButton(accountButton);
        JPanel accountPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        accountPanel.setOpaque(false);
        accountPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        accountPanel.add(accountButton);

        // Empty space on the right for something else later
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
 
        frame.add(header, BorderLayout.NORTH);
        frame.add(sidePanel, BorderLayout.WEST);
        frame.add(contentPanel, BorderLayout.CENTER);
        frame.add(accountPanel, BorderLayout.SOUTH);
 
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
 
    // Same button style as travelplanner.java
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
}
