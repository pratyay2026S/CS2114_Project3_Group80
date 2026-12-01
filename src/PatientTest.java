
import java.time.LocalDate;
import student.TestCase;

public class PatientTest extends TestCase {

    private Patient patient;

    /**
     * Creates a new patient before each test.
     */
    public void setUp() {
        patient = new Patient(
            1,
            "John",
            "password123"
        );
    }

    /**
     * Tests the constructor and getters.
     */
    public void testConstructorAndGetters() {
        assertEquals(1, patient.getPatientID());
        assertEquals("John", patient.getName());

        assertNotNull(patient.getTracker());
        assertNotNull(patient.getAppointmentManager());
    }

    /**
     * Tests a successful login.
     */
    public void testLoginSuccess() {
        assertTrue(
            patient.checkLogin("John", "password123")
        );
    }

    /**
     * Tests login with an incorrect password.
     */
    public void testLoginWrongPassword() {
        assertFalse(
            patient.checkLogin("John", "wrongPassword")
        );
    }

    /**
     * Tests login with an incorrect username.
     */
    public void testLoginWrongUsername() {
        assertFalse(
            patient.checkLogin("Jane", "password123")
        );
    }

    /**
     * Tests login with an empty username.
     */
    public void testLoginEmptyUsername() {
        assertFalse(
            patient.checkLogin("", "password123")
        );
    }

    /**
     * Tests login with an empty password.
     */
    public void testLoginEmptyPassword() {
        assertFalse(
            patient.checkLogin("John", "")
        );
    }

    /**
     * Tests login with null credentials.
     */
    public void testLoginNullCredentials() {
        assertFalse(patient.checkLogin(null, null));
    }

    /**
     * Tests changing the patient's name.
     */
    public void testSetName() {
        patient.setName("Jane");

        assertEquals("Jane", patient.getName());
        assertTrue(
            patient.checkLogin("Jane", "password123")
        );
    }

    /**
     * Tests rejecting an empty name.
     */
    public void testSetNameEmpty() {
        try {
            patient.setName("");
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertEquals("John", patient.getName());
        }
    }

    /**
     * Tests rejecting a null name.
     */
    public void testSetNameNull() {
        try {
            patient.setName(null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertEquals("John", patient.getName());
        }
    }

    /**
     * Tests changing the patient's password.
     */
    public void testSetPassword() {
        patient.setPassword("newPassword123");

        assertTrue(
            patient.checkLogin("John", "newPassword123")
        );

        assertFalse(
            patient.checkLogin("John", "password123")
        );
    }

    /**
     * Tests rejecting an empty password.
     */
    public void testSetPasswordEmpty() {
        try {
            patient.setPassword("");
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertTrue(
                patient.checkLogin("John", "password123")
            );
        }
    }

    /**
     * Tests rejecting a null password.
     */
    public void testSetPasswordNull() {
        try {
            patient.setPassword(null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertTrue(
                patient.checkLogin("John", "password123")
            );
        }
    }

    /**
     * Tests rejecting a zero patient ID.
     */
    public void testConstructorZeroID() {
        try {
            new Patient(0, "John", "password123");
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Tests rejecting a negative patient ID.
     */
    public void testConstructorNegativeID() {
        try {
            new Patient(-1, "John", "password123");
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Tests rejecting an empty name
     * in the constructor.
     */
    public void testConstructorEmptyName() {
        try {
            new Patient(1, "", "password123");
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Tests rejecting a null name
     * in the constructor.
     */
    public void testConstructorNullName() {
        try {
            new Patient(1, null, "password123");
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Tests rejecting an empty password
     * in the constructor.
     */
    public void testConstructorEmptyPassword() {
        try {
            new Patient(1, "John", "");
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Tests rejecting a null password
     * in the constructor.
     */
    public void testConstructorNullPassword() {
        try {
            new Patient(1, "John", null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Tests that the patient has a
     * functioning medication tracker.
     */
    public void testMedicationTracker() {
        MedicationTracker tracker = patient.getTracker();

        Medication medication = new Medication(
            "Vitamin D", 1000, 1, 30
        );

        tracker.addMedication(medication);

        assertEquals(1, tracker.getMedications().size());
    }

    /**
     * Tests that the patient has a
     * functioning appointment manager.
     */
    public void testAppointmentManager() {
        AppointmentManager manager =
            patient.getAppointmentManager();

        assertNotNull(manager);
        assertTrue(manager.getAppointments().isEmpty());
    }

    // ----- Registration fields -----

    /**
     * Creates a patient with every registration field.
     */
    private Patient fullPatient() {
        return new Patient(2, "Abby", "pass123",
            "abby@vt.edu", "703-555-1234", LocalDate.of(2005, 4, 27));
    }

    /**
     * Tests the full constructor and the new getters.
     */
    public void testFullConstructor() {
        Patient p = fullPatient();

        assertEquals(2, p.getPatientID());
        assertEquals("Abby", p.getName());
        assertEquals("abby@vt.edu", p.getEmail());
        assertEquals("(703) 555-1234", p.getPhone());
        assertEquals(LocalDate.of(2005, 4, 27), p.getDateOfBirth());
        assertTrue(p.checkLogin("Abby", "pass123"));
    }

    /**
     * Tests that the short constructor leaves the new fields empty.
     */
    public void testShortConstructorLeavesFieldsEmpty() {
        assertNull(patient.getEmail());
        assertNull(patient.getPhone());
        assertNull(patient.getDateOfBirth());
        assertEquals(-1, patient.getAge());
    }

    /**
     * Tests the full constructor with a bad email.
     */
    public void testFullConstructorBadEmail() {
        try {
            new Patient(2, "Abby", "pass123",
                "not-an-email", "703-555-1234", LocalDate.of(2005, 4, 27));
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Tests the full constructor with a bad phone number.
     */
    public void testFullConstructorBadPhone() {
        try {
            new Patient(2, "Abby", "pass123",
                "abby@vt.edu", "12345", LocalDate.of(2005, 4, 27));
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Tests the full constructor with a missing date of birth.
     */
    public void testFullConstructorNullDateOfBirth() {
        try {
            new Patient(2, "Abby", "pass123",
                "abby@vt.edu", "703-555-1234", null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Tests valid email formats and removing extra spaces.
     */
    public void testSetEmailValid() {
        patient.setEmail("john.smith+health@mail.example.com");
        assertEquals("john.smith+health@mail.example.com",
            patient.getEmail());

        patient.setEmail("  john@vt.edu  ");
        assertEquals("john@vt.edu", patient.getEmail());
    }

    /**
     * Tests rejecting invalid emails without changing the old one.
     */
    public void testSetEmailInvalid() {
        patient.setEmail("john@vt.edu");

        String[] bad = {null, "", "   ", "john", "john@", "@vt.edu",
            "john@vt", "john vt@edu.com", "john@@vt.edu"};

        for (String email : bad) {
            try {
                patient.setEmail(email);
                fail("Expected IllegalArgumentException for " + email);
            }
            catch (IllegalArgumentException e) {
                assertEquals("john@vt.edu", patient.getEmail());
            }
        }
    }

    /**
     * Tests the isValidEmail helper.
     */
    public void testIsValidEmail() {
        assertTrue(Patient.isValidEmail("a@b.co"));
        assertFalse(Patient.isValidEmail(null));
        assertFalse(Patient.isValidEmail("a@b"));
    }

    /**
     * Tests that common phone formats are accepted and formatted the same.
     */
    public void testSetPhoneFormats() {
        String[] good = {"7035551234", "703-555-1234", "(703) 555-1234",
            "703.555.1234", "+1 703 555 1234", "1-703-555-1234"};

        for (String phone : good) {
            patient.setPhone(phone);
            assertEquals("(703) 555-1234", patient.getPhone());
        }
    }

    /**
     * Tests rejecting invalid phone numbers without changing the old one.
     */
    public void testSetPhoneInvalid() {
        patient.setPhone("703-555-1234");

        String[] bad = {null, "", "555-1234", "703-555-12345",
            "2703-555-1234", "703-555-abcd", "phone"};

        for (String phone : bad) {
            try {
                patient.setPhone(phone);
                fail("Expected IllegalArgumentException for " + phone);
            }
            catch (IllegalArgumentException e) {
                assertEquals("(703) 555-1234", patient.getPhone());
            }
        }
    }

    /**
     * Tests setting a valid date of birth and the age.
     */
    public void testSetDateOfBirthValid() {
        LocalDate dob = LocalDate.now().minusYears(20);
        patient.setDateOfBirth(dob);

        assertEquals(dob, patient.getDateOfBirth());
        assertEquals(20, patient.getAge());

        // Born today is allowed
        patient.setDateOfBirth(LocalDate.now());
        assertEquals(0, patient.getAge());
    }

    /**
     * Tests rejecting a date of birth in the future.
     */
    public void testSetDateOfBirthFuture() {
        try {
            patient.setDateOfBirth(LocalDate.now().plusDays(1));
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertNull(patient.getDateOfBirth());
        }
    }

    /**
     * Tests rejecting a date of birth that is too long ago.
     */
    public void testSetDateOfBirthTooOld() {
        try {
            patient.setDateOfBirth(
                LocalDate.now().minusYears(Patient.MAX_AGE).minusDays(1));
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertNull(patient.getDateOfBirth());
        }
    }

    /**
     * Tests rejecting a null date of birth.
     */
    public void testSetDateOfBirthNull() {
        try {
            patient.setDateOfBirth(null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertNull(patient.getDateOfBirth());
        }
    }
}
