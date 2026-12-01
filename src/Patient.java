
import java.time.LocalDate;
import java.util.regex.Pattern;

public class Patient {

    /** Oldest age accepted for a date of birth. */
    public static final int MAX_AGE = 130;

    // Simple email check: something@something.domain
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Instance variables
    private final int patientID;
    private String name;
    private String password;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private final MedicationTracker tracker;
    private final AppointmentManager appointment;

    /**
     * Creates a patient with only login information. Email, phone and
     * date of birth stay empty until they are set.
     */
    public Patient(int patientID, String name, String password) {
        if (patientID <= 0) {
            throw new IllegalArgumentException("Invalid patient ID.");
        }

        if (name == null || name.trim().isEmpty()
            || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Name and password are required.");
        }

        this.patientID = patientID;
        this.name = name;
        this.password = password;
        this.tracker = new MedicationTracker();
        this.appointment = new AppointmentManager();
    }

    /**
     * Creates a patient with full registration information.
     * Every field is validated.
     */
    public Patient(int patientID, String name, String password,
        String email, String phone, LocalDate dateOfBirth) {

        this(patientID, name, password);
        setEmail(email);
        setPhone(phone);
        setDateOfBirth(dateOfBirth);
    }

    // Getters
    public int getPatientID() {
        return patientID;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    /**
     * Returns the email, or null if it was never set.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the phone number formatted as (555) 123-4567,
     * or null if it was never set.
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Returns the date of birth, or null if it was never set.
     */
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    /**
     * Returns the patient's age in whole years, or -1 if the
     * date of birth was never set.
     */
    public int getAge() {
        if (dateOfBirth == null) {
            return -1;
        }

        return java.time.Period.between(
            dateOfBirth, LocalDate.now()).getYears();
    }

    public MedicationTracker getTracker() {
        return tracker;
    }

    public AppointmentManager getAppointmentManager() {
        return appointment;
    }

    // Setters
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }

        this.name = name;
    }

    public void setPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        this.password = password;
    }

    /**
     * Sets the email after checking its format. Extra spaces are removed.
     */
    public void setEmail(String email) {
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException(
                "Enter a valid email, such as name@example.com.");
        }

        this.email = email.trim();
    }

    /**
     * Sets the phone number. Accepts a 10-digit US number in any common
     * format (5551234567, 555-123-4567, (555) 123-4567, +1 555 123 4567)
     * and stores it as (555) 123-4567.
     */
    public void setPhone(String phone) {
        this.phone = formatPhone(phone);
    }

    /**
     * Sets the date of birth. It cannot be in the future or more than
     * MAX_AGE years ago.
     */
    public void setDateOfBirth(LocalDate dateOfBirth) {
        if (dateOfBirth == null) {
            throw new IllegalArgumentException(
                "Date of birth is required.");
        }

        if (dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Date of birth cannot be in the future.");
        }

        if (dateOfBirth.isBefore(LocalDate.now().minusYears(MAX_AGE))) {
            throw new IllegalArgumentException(
                "Enter a real date of birth.");
        }

        this.dateOfBirth = dateOfBirth;
    }

    /**
     * Returns true if the text looks like an email address.
     */
    public static boolean isValidEmail(String email) {
        return email != null
            && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Turns a US phone number into the format (555) 123-4567.
     *
     * @throws IllegalArgumentException if it is not a 10-digit number
     *         (an 11-digit number starting with 1 is also accepted)
     */
    public static String formatPhone(String phone) {
        if (phone == null || !phone.matches("[0-9+()\\-. ]+")) {
            throw new IllegalArgumentException(
                "Enter a 10-digit phone number, such as 555-123-4567.");
        }

        String digits = phone.replaceAll("[^0-9]", "");

        if (digits.length() == 11 && digits.charAt(0) == '1') {
            digits = digits.substring(1);
        }

        if (digits.length() != 10) {
            throw new IllegalArgumentException(
                "Enter a 10-digit phone number, such as 555-123-4567.");
        }

        return "(" + digits.substring(0, 3) + ") "
            + digits.substring(3, 6) + "-" + digits.substring(6);
    }

    // Checks login credentials
    public boolean checkLogin(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        return this.name.equals(username)
            && this.password.equals(password);
    }
}
