 
import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
 
public class AccountPage {
 
    // Same theme colors as travelplanner.java and Dashboard.java
    private static final Color BACKGROUND = new Color(244, 249, 253);
    private static final Color LIGHT_BLUE = new Color(173, 216, 230);
    private static final Color HOVER_BLUE = new Color(145, 200, 222);
    private static final Color DARK_TEXT = new Color(30, 55, 80);
    // Red button of doom and despair! 
    private static final Color RED = new Color(200, 120, 120);
    // and the hover color too :)
    private static final Color HOVER_RED = new Color(170, 40, 40);
 
// These all work the same so I'm not going to bother commenting them again and again.
// UI comments are in travelplanner.java and Dashboard.java, so check those out if you want to know more about the UI.

    public static void showAccountPage(accountcreation accounts, String username) {
 
        
        JFrame frame = new JFrame("Account Settings");
        frame.setSize(450, 400);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(BACKGROUND);
 
        
        JLabel title = new JLabel("Account Settings");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(DARK_TEXT);
        title.setHorizontalAlignment(JLabel.CENTER);
 
        // Same light blue header as the dashboard, with the logo
        title.setOpaque(true);
        title.setBackground(LIGHT_BLUE);
        title.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
 
        ImageIcon originalLogo = new ImageIcon("logo.png");
        Image scaledLogo = originalLogo.getImage()
            .getScaledInstance(48, 48, Image.SCALE_SMOOTH);
        title.setIcon(new ImageIcon(scaledLogo));
        title.setIconTextGap(12);
 
        
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        buttonPanel.setOpaque(false);
 
        buttonPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 70, 30, 70)
        );
 
        
        JButton updateButton = new JButton("Update Account");
        JButton deleteButton = new JButton("Delete Account");
        JButton logoutButton = new JButton("Log Out");
        JButton backButton = new JButton("Exit");
 
        
        styleButton(updateButton, LIGHT_BLUE, HOVER_BLUE, DARK_TEXT);
        styleButton(deleteButton, RED, HOVER_RED, Color.WHITE);
        styleButton(logoutButton, LIGHT_BLUE, HOVER_BLUE, DARK_TEXT);
        styleButton(backButton, LIGHT_BLUE, HOVER_BLUE, DARK_TEXT);
 
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(logoutButton);
        buttonPanel.add(backButton);
 
       
updateButton.addActionListener(e -> {
 
 
    JPasswordField currentPasswordField = new JPasswordField();
    JTextField newUsernameField = new JTextField();
    JPasswordField newPasswordField = new JPasswordField();
 
    
    Object[] fields = {
        "Current Password:", currentPasswordField,
        "New Username:", newUsernameField,
        "New Password:", newPasswordField
    };
 
 
    int choice = JOptionPane.showConfirmDialog(
        frame,
        fields,
        "Update Account",
        JOptionPane.OK_CANCEL_OPTION
    );
 
    
    if (choice == JOptionPane.OK_OPTION) {
 
        String newUsername = newUsernameField.getText();
        char[] currentPassword = currentPasswordField.getPassword();
        char[] newPassword = newPasswordField.getPassword();
 
        
        String result;
 
        try {
            result = accounts.updateAccount(
                username,
                currentPassword,
                newUsername,
                newPassword
            );
        } finally {
            java.util.Arrays.fill(currentPassword, '\0');
            java.util.Arrays.fill(newPassword, '\0');
            currentPasswordField.setText("");
            newPasswordField.setText("");
        }
 
 
        JOptionPane.showMessageDialog(frame, result);
 
        
        if (result.equals("Account updated successfully!")) {
            Dashboard.closeDashboard();
            frame.dispose();
            travelplanner.showLogin(accounts);
        }
    }
}
);
 
 
        
deleteButton.addActionListener(e -> {
 
 
    int confirmation = JOptionPane.showConfirmDialog(
        frame,
        "Are you sure you want to delete your account?",
        "Delete Account",
        JOptionPane.YES_NO_OPTION
    );
 
    
    if (confirmation == JOptionPane.YES_OPTION) {
 
        
        JPasswordField passwordField = new JPasswordField();
 
        Object[] fields = {
            "Enter your current password:",
            passwordField
        };
 
        int choice = JOptionPane.showConfirmDialog(
            frame,
            fields,
            "Confirm Password",
            JOptionPane.OK_CANCEL_OPTION
        );
 
        if (choice == JOptionPane.OK_OPTION) {
 
            char[] password = passwordField.getPassword();
 
            
            String result;
 
            try {
                result = accounts.deleteAccount(username, password);
            } finally {
                java.util.Arrays.fill(password, '\0');
                passwordField.setText("");
            }
 
            JOptionPane.showMessageDialog(frame, result);
 
        
            if (result.equals("Account deleted successfully!")) {
                Dashboard.closeDashboard();
                frame.dispose();
                travelplanner.showLogin(accounts);
            }
        }
    }
}
);
 
 
        
        logoutButton.addActionListener(e -> {
            Dashboard.closeDashboard();
            frame.dispose();
            travelplanner.showLogin(accounts);
        });
 
        
        backButton.addActionListener(e -> {
            frame.dispose();
        });
 
        
        frame.add(title, BorderLayout.NORTH);
        frame.add(buttonPanel, BorderLayout.CENTER);
 
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
 
    // Same button style as the other windows...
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
 
