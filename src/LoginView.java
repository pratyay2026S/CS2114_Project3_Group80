
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class LoginView extends JFrame {

    /** Date of birth format shown to the user, for example 04/27/2005. */
    public static final DateTimeFormatter DOB_FORMAT =
        DateTimeFormatter.ofPattern("MM/dd/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    // Other date formats people commonly type
    private static final DateTimeFormatter[] DOB_FORMATS = {
        DOB_FORMAT,
        DateTimeFormatter.ofPattern("M/d/uuuu")
            .withResolverStyle(ResolverStyle.STRICT),
        DateTimeFormatter.ofPattern("M-d-uuuu")
            .withResolverStyle(ResolverStyle.STRICT),
        DateTimeFormatter.ISO_LOCAL_DATE
    };

    private PatientController controller;

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginView() {
        setTitle("CareSync - Patient Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        Theme.styleFrame(this);

        controller = new PatientController(this);

        showLogin();
    }

    /**
     * Displays the login screen.
     */
    public void showLogin() {
        getContentPane().removeAll();
        setTitle("CareSync - Patient Login");

        JPanel panel = newFormPanel();
        GridBagConstraints gbc = newConstraints();

        JLabel title = new JLabel("CareSync Login");
        Theme.styleTitle(title);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        JLabel subtitle = new JLabel(
            "Your medications and appointments in one place");
        Theme.styleHint(subtitle);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 8, 12, 8);
        panel.add(subtitle, gbc);
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.gridwidth = 1;

        usernameField = new JTextField(15);
        addRow(panel, gbc, 2, "Username:", usernameField);

        passwordField = new JPasswordField(15);
        addRow(panel, gbc, 3, "Password:", passwordField);

        JButton loginButton = new JButton("Login");
        Theme.stylePrimaryButton(loginButton);
        JButton registerButton = new JButton("Register");
        Theme.styleSecondaryButton(registerButton);

        gbc.gridy = 4;
        gbc.insets = new Insets(16, 8, 8, 8);
        addButtonRow(panel, gbc, loginButton, registerButton);

        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password =
                new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                showError();
                return;
            }

            controller.login(username, password);
        });

        // Pressing Enter in the form logs in
        getRootPane().setDefaultButton(loginButton);

        registerButton.addActionListener(e -> {
            showCreateAccount();
        });

        add(panel);

        setSize(460, 380);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    /**
     * Displays the account registration screen.
     */
    public void showCreateAccount() {
        getContentPane().removeAll();
        setTitle("CareSync - Create Account");

        JPanel panel = newFormPanel();
        GridBagConstraints gbc = newConstraints();

        JLabel title = new JLabel("Create Account");
        Theme.styleTitle(title);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 8, 12, 8);
        panel.add(title, gbc);
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.gridwidth = 1;

        JTextField idField = new JTextField(15);
        addRow(panel, gbc, 1, "Patient ID:", idField);

        JTextField nameField = new JTextField(15);
        addRow(panel, gbc, 2, "Username:", nameField);

        JPasswordField newPasswordField = new JPasswordField(15);
        addRow(panel, gbc, 3, "Password:", newPasswordField);

        JTextField emailField = new JTextField(15);
        addRow(panel, gbc, 4, "Email:", emailField);

        JTextField phoneField = new JTextField(15);
        addRow(panel, gbc, 5, "Phone:", phoneField);

        JTextField dobField = new JTextField(15);
        addRow(panel, gbc, 6, "Date of Birth:", dobField);

        JLabel dobHint = new JLabel("MM/DD/YYYY");
        Theme.styleHint(dobHint);
        gbc.gridx = 1;
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 10, 6, 8);
        panel.add(dobHint, gbc);

        JButton createButton = new JButton("Create Account");
        Theme.stylePrimaryButton(createButton);
        JButton backButton = new JButton("Back");
        Theme.styleSecondaryButton(backButton);

        gbc.gridy = 8;
        gbc.insets = new Insets(14, 8, 6, 8);
        addButtonRow(panel, gbc, createButton, backButton);

        getRootPane().setDefaultButton(createButton);

        createButton.addActionListener(e -> {
            int id;
            try {
                id = Integer.parseInt(idField.getText().trim());
            }
            catch (NumberFormatException ex) {
                showError("Patient ID must be a valid number.");
                return;
            }

            String name = nameField.getText().trim();
            String password = new String(newPasswordField.getPassword());
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String dobText = dobField.getText().trim();

            if (id <= 0 || name.isEmpty() || password.isEmpty()
                || email.isEmpty() || phone.isEmpty() || dobText.isEmpty()) {
                showError("Please fill in every field.");
                return;
            }

            LocalDate dateOfBirth = parseDateOfBirth(dobText);
            if (dateOfBirth == null) {
                showError("Enter your date of birth as MM/DD/YYYY.");
                return;
            }

            // The controller shows the reason if a field is invalid
            if (controller.register(
                id, name, password, email, phone, dateOfBirth)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Account created successfully!"
                );

                showLogin();
            }
        });

        backButton.addActionListener(e -> showLogin());

        add(panel);

        setSize(480, 560);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    /**
     * Reads a date of birth typed as 04/27/2005, 4/27/2005, 4-27-2005
     * or 2005-04-27.
     *
     * @return the date, or null if the text is not a real date
     */
    public static LocalDate parseDateOfBirth(String text) {
        if (text == null) {
            return null;
        }

        for (DateTimeFormatter format : DOB_FORMATS) {
            try {
                return LocalDate.parse(text.trim(), format);
            }
            catch (DateTimeParseException e) {
                // Try the next format
            }
        }

        return null;
    }

    /**
     * Displays a general error dialog.
     */
    public void showError() {
        showError("Invalid information. Please try again.");
    }

    /**
     * Displays an error dialog with a specific message.
     */
    public void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Returns the patient controller.
     */
    public PatientController getController() {
        return controller;
    }

    /**
     * Makes a padded panel in the theme's background color.
     */
    private JPanel newFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        Theme.stylePanel(panel);
        return panel;
    }

    /**
     * Makes the shared layout settings for the forms.
     */
    private GridBagConstraints newConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    /**
     * Adds two equal-width buttons across both columns of a form.
     */
    private void addButtonRow(JPanel panel, GridBagConstraints gbc,
        JButton left, JButton right) {

        JPanel row = new JPanel(new GridLayout(1, 2, Theme.GAP, 0));
        row.setOpaque(false);
        row.add(left);
        row.add(right);

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(row, gbc);
        gbc.gridwidth = 1;
    }

    /**
     * Adds a label and a field on one row of a form.
     */
    private void addRow(JPanel panel, GridBagConstraints gbc, int row,
        String text, JTextField field) {

        JLabel label = new JLabel(text);
        Theme.styleLabel(label);
        Theme.styleTextField(field);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
        gbc.weightx = 0;
    }
}
