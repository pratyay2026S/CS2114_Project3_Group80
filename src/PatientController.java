
import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

public class PatientController {

    private Patient patient;
    private LoginView loginView;

    /**
     * Creates a PatientController.
     */
    public PatientController(LoginView loginView) {
        if (loginView == null) {
            throw new IllegalArgumentException("LoginView cannot be null.");
        }

        this.loginView = loginView;
    }

    /**
     * Registers a new patient with only login information.
     *
     * @return true if the account was created
     */
    public boolean register(int patientID, String name, String password) {
        try {
            patient = new Patient(patientID, name, password);
            return true;
        }
        catch (IllegalArgumentException e) {
            loginView.showError(e.getMessage());
            return false;
        }
    }

    /**
     * Registers a new patient with full information. If any field is
     * invalid, the login view shows the reason and no account is created.
     *
     * @return true if the account was created
     */
    public boolean register(int patientID, String name, String password,
        String email, String phone, LocalDate dateOfBirth) {

        try {
            patient = new Patient(
                patientID, name, password, email, phone, dateOfBirth);
            return true;
        }
        catch (IllegalArgumentException e) {
            loginView.showError(e.getMessage());
            return false;
        }
    }

    /**
     * Checks the patient's login information.
     */
    public void login(String username, String password) {
        if (patient != null && patient.checkLogin(username, password)) {

            DashboardView dashboard =
                new DashboardView(patient, this);

            dashboard.setVisible(true);
            loginView.dispose();

        }
        else {
            loginView.showError();
        }
    }

    /**
     * Adds the patient's initial medication.
     */
    public void setupMedication(Medication medication) {
        if (patient == null || medication == null) {
            loginView.showError();
            return;
        }

        patient.getTracker().addMedication(medication);
    }

    /**
     * Returns the current patient.
     */
    public Patient getPatient() {
        return patient;
    }

    /**
     * Saves the patient's appointments to a .ics file.
     *
     * @return the file that was written
     */
    public File exportAppointments(File file) throws IOException {
        if (patient == null) {
            throw new IllegalStateException("No patient is logged in.");
        }

        return CalendarExport.exportToFile(
            patient.getAppointmentManager().getAppointments(), file);
    }

    /**
     * Asks where to save, then exports the appointments for Google Calendar
     * or Outlook. Any view can call this from a button, for example:
     * <pre>
     *     exportButton.addActionListener(
     *         e -> patientController.exportCalendar(this));
     * </pre>
     */
    public void exportCalendar(Component parent) {
        if (patient == null) {
            return;
        }

        List<Appointment> appointments =
            patient.getAppointmentManager().getAppointments();

        if (appointments.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                "You have no appointments to export.",
                "Export to Calendar", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export appointments");
        chooser.setSelectedFile(new File(CalendarExport.DEFAULT_FILE_NAME));
        chooser.setFileFilter(new FileNameExtensionFilter(
            "Calendar file (*.ics)", "ics"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            File saved = exportAppointments(chooser.getSelectedFile());
            JOptionPane.showMessageDialog(parent,
                "Exported " + appointments.size() + " appointment(s) to\n"
                + saved.getAbsolutePath() + "\n\n"
                + "Google Calendar: Settings > Import & export.\n"
                + "Outlook: open the file or drag it onto your calendar.",
                "Export to Calendar", JOptionPane.INFORMATION_MESSAGE);
        }
        catch (IOException e) {
            JOptionPane.showMessageDialog(parent,
                "Could not save the file: " + e.getMessage(),
                "Export to Calendar", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Returns to login while preserving the registered account and its data.
     */
    public void logout() {
        loginView.showLogin();
        loginView.setVisible(true);
    }
}
