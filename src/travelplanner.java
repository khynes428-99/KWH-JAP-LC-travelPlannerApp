import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
 
public class travelplanner {
 
    // If we want to change the colors later... don't!
    // I even made a logo for this despite it not being a requirement.
    private static final Color BACKGROUND = new Color(244, 249, 253);
    private static final Color LIGHT_BLUE = new Color(173, 216, 230);
    private static final Color HOVER_BLUE = new Color(145, 200, 222);
    private static final Color BORDER_BLUE = new Color(180, 205, 220);
    private static final Color DARK_TEXT = new Color(30, 55, 80);
    // Specifically for the "Account created successfully" message, which is green.
    private static final Color SUCCESS_GREEN = new Color(0, 128, 0);
 
    public static void main(String[] args) {
        accountcreation accounts = new accountcreation();
        showLogin(accounts);
    }
 
    public static void showLogin(accountcreation accounts) {
 
        JFrame frame = new JFrame("Login");
        frame.setSize(600, 450);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
 
        // The background panel keeps the form centered, even if the window is resized
        // Try full screening the old version and the new version.
        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(BACKGROUND);
 
        // WELCOME BACK GRIDBAGLAYOUT FORM PANEL
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
 
        // Headings
        // Could we have come up with a better name for this?
        JLabel titleLabel = new JLabel("Travel Planner", SwingConstants.CENTER);
        // Comic Sans wouldn't work on my computer because I'm on Linux
        // Sorry guys :(
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        titleLabel.setForeground(DARK_TEXT);
 
        // Logo next to the title, scaled down to 48x48 pixels
        ImageIcon originalLogo = new ImageIcon("logo.png");
        Image scaledLogo = originalLogo.getImage()
            .getScaledInstance(48, 48, Image.SCALE_SMOOTH);
        titleLabel.setIcon(new ImageIcon(scaledLogo));
        titleLabel.setIconTextGap(12);
 
        JLabel subtitleLabel = new JLabel("Log in to plan your next trip", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.GRAY);
 
        // Text fields with placeholder text
        // These are kinda gross, but I don't know if there is a better way to do this.
        // Override and Super back to haunt us from last year.
        JTextField usernameField = new JTextField(22) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getDocument().getLength() == 0) {
                    drawPlaceholder(this, g, "Enter Username");
                }
            }
        };
 
        JPasswordField passwordField = new JPasswordField(22) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getDocument().getLength() == 0) {
                    drawPlaceholder(this, g, "Enter Password");
                }
            }
        };
 
        styleField(usernameField);
        styleField(passwordField);
 
        // Red error text shown under each field (blank until needed)
        JLabel usernameError = createErrorLabel();
        JLabel passwordError = createErrorLabel();
 
        // GRIDS!
        // They keep the buttons and stuff aligned so it looks normal.
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        buttonPanel.setOpaque(false);
 
        JButton loginButton = new JButton("Login");
 
        JButton createAccountButton = new JButton("Create Account");
 
        styleButton(loginButton);
        styleButton(createAccountButton);
 
        loginButton.addActionListener(e -> {
 
            // Get the username and password from the text fields
            String username = usernameField.getText().trim().toLowerCase();
            char[] password = passwordField.getPassword();
 
            // I dub this the "red text begone".
            usernameError.setText(" ");
            passwordError.setText(" ");
 
            // The damn windows were really getting on my nerves so now it is red text.
            // WHY DID WE USE A WINDOW IN THE FIRST PLACE???
            if (username.isEmpty() || password.length == 0) {
 
                if (username.isEmpty()) {
                    usernameError.setText("Please enter your username");
                }
 
                if (password.length == 0) {
                    passwordError.setText("Please enter your password");
                }
 
                java.util.Arrays.fill(password, '\0');
                return;
            }
 
            // Check if the username and password are correct
            boolean loginSuccessful = accounts.verifyAccount(username, password);
 
            // Clear the password after checking it
            java.util.Arrays.fill(password, '\0');
            passwordField.setText("");
 
            if (loginSuccessful) {
 
                frame.dispose();
 
                // Open the dashboard
                Dashboard.showDashboard(accounts, username);
 
            } else {
                // I hate this. Everyone hates this. I know a grand total of 0 people who like this.
                // But, we can't just give out usernames, even if we hash the passwords
                // Set it to red so it never shows as green after a successful account creation
                // Why was this an issue? I don't know. But it was. And now it is fixed.
                passwordError.setForeground(Color.RED);
                passwordError.setText("Incorrect username or password");
            }
        });
 
        createAccountButton.addActionListener(e -> {
 
            // Remove any old login error messages
            // We don't want
            /*
            Please enter your username
            Please enter your username
            Please enter your username
            Please enter your username
            Please enter your username
            Please enter your username
            Please enter your username
            Please enter your username
            Please enter your username
            etc.
            */
           // Under the username and password fields, so we just clear them out before checking for new errors.
            usernameError.setText(" ");
            passwordError.setText(" ");
            passwordError.setForeground(Color.RED);
 
            String username = usernameField.getText();
            char[] password = passwordField.getPassword();
 
            if (username.trim().isEmpty() || password.length == 0) {
 
                if (username.trim().isEmpty()) {
                    usernameError.setText("Please enter your username");
                }
 
                if (password.length == 0) {
                    passwordError.setText("Please enter your password");
                }
 
                java.util.Arrays.fill(password, '\0');
                return;
            }
 
            String result = accounts.createAccount(username, password);
            java.util.Arrays.fill(password, '\0');
            // When your account is created make it greener than these comments.
            if (result.equals("Account created successfully!")) {
                // My green text...
                passwordError.setForeground(SUCCESS_GREEN);
                passwordError.setText(result);
            } else if (result.startsWith("Username")) {
                usernameError.setText(result);

            } else {
                // If the account creation failed for any other reason, show it in red text
                // Prints the error message in red text under the password field
                passwordError.setText(result);
            }
        });
 
        buttonPanel.add(loginButton);
        buttonPanel.add(createAccountButton);
        // Panel components.
        addRow(formPanel, titleLabel, 12);
        addRow(formPanel, subtitleLabel, 18);
        addRow(formPanel, usernameField, 2);
        addRow(formPanel, usernameError, 6);
        addRow(formPanel, passwordField, 2);
        addRow(formPanel, passwordError, 6);
        addRow(formPanel, buttonPanel, 0);
 
        background.add(formPanel);
        frame.add(background);
 
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
 
    // Creates a small red label for error messages
    // Type an incorrect password to test it! I'm proud of this.
    private static JLabel createErrorLabel() {
        // The super secret " " 
        // Saves the formatting.
        JLabel label = new JLabel(" ");
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setForeground(Color.RED);
        return label;
    }
 
    // Adds a component as the next row of the form
    private static void addRow(JPanel panel, JComponent component, int spaceBelow) {
        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.fill = GridBagConstraints.HORIZONTAL;
        row.insets = new Insets(0, 0, spaceBelow, 0);
        panel.add(component, row);
    }
 
    // Gives a text field its font, border and padding
    private static void styleField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setForeground(DARK_TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_BLUE),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
    }
 
    // Draws gray hint text without putting it into the field itself.
    // I could've also just been a pain and make it so the user has to delete the text themselves.
    // I think we'd all get mad at that so I didn't. I thought about it though.
    private static void drawPlaceholder(JTextField field, Graphics g, String text) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(field.getFont());
        g2.setColor(Color.GRAY);
 
        FontMetrics metrics = g2.getFontMetrics();
        int y = (field.getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
 
        g2.drawString(text, field.getInsets().left + 2, y);
        g2.dispose();
    }
 
    // MAH PPRETTAY BUTTONS
    private static void styleButton(JButton button) {
        // This actually just sets the buttons to blue, and darkens it when you hover over it.
        // It isn't anything special, just thought it would be good.
        button.setUI(new BasicButtonUI());
        // Also I chose the blue text from the old login page and went with it.
        button.setBackground(LIGHT_BLUE);
        button.setForeground(DARK_TEXT);
        // CURSE YOU LINUX FOR NOT HAVING COMIC SANS.
        // SansSerif is on every computer, fun fact. Even Mac users have it!
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
 
        button.getModel().addChangeListener(e -> button.setBackground(
            // This just checks if you are hovering over the button, then changes the color.
            button.getModel().isRollover() ? HOVER_BLUE : LIGHT_BLUE
        ));
    }
}
 
// I added way too much for something we didn't even need to do 😭
// Yes, you now have an emoji in your IDE. 
// This should still work if I forgot to commit the logo. Anything in a 1:1 ratio will work
// just name it logo.png
// "It works on my system"
