
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import student.TestCase;

public class CalendarExportTest extends TestCase {

    private static final ZoneId EASTERN = ZoneId.of("America/New_York");

    private List<Appointment> appointments;
    private LocalDate date;

    /**
     * Creates one appointment before each test.
     */
    public void setUp() {
        // A fixed future January date, so Eastern time is UTC-5
        date = LocalDate.of(LocalDate.now().getYear() + 1, 1, 15);

        appointments = new ArrayList<Appointment>();
        appointments.add(new Appointment(
            "Dr. Smith", date, LocalTime.of(14, 30), "Schiffert Health Center"));
    }

    /**
     * Tests the calendar header and footer.
     */
    public void testCalendarWrapper() {
        String ics = CalendarExport.toIcs(appointments, EASTERN);

        assertTrue(ics.startsWith("BEGIN:VCALENDAR\r\n"));
        assertTrue(ics.contains("VERSION:2.0\r\n"));
        assertTrue(ics.contains("PRODID:"));
        assertTrue(ics.endsWith("END:VCALENDAR\r\n"));
    }

    /**
     * Tests that an appointment becomes an event with the right
     * details, converted to UTC.
     */
    public void testEventDetails() {
        String ics = CalendarExport.toIcs(appointments, EASTERN);
        String day = date.toString().replace("-", "");

        assertEquals(1, count(ics, "BEGIN:VEVENT"));
        assertTrue(ics.contains("DTSTART:" + day + "T193000Z\r\n"));
        assertTrue(ics.contains("DTEND:" + day + "T203000Z\r\n"));
        assertTrue(ics.contains("SUMMARY:Appointment with Dr. Smith\r\n"));
        assertTrue(ics.contains("LOCATION:Schiffert Health Center\r\n"));
        assertTrue(ics.contains("UID:"));
        assertTrue(ics.contains("DTSTAMP:"));
        assertTrue(ics.contains("TRIGGER:-PT1H"));
    }

    /**
     * Tests exporting several appointments.
     */
    public void testMultipleEvents() {
        appointments.add(new Appointment(
            "Dr. Lee", date.plusDays(3), LocalTime.of(9, 0), "Clinic"));

        String ics = CalendarExport.toIcs(appointments, EASTERN);

        assertEquals(2, count(ics, "BEGIN:VEVENT"));
        assertEquals(2, count(ics, "END:VEVENT"));
    }

    /**
     * Tests that an empty list still makes a valid calendar.
     */
    public void testEmptyList() {
        String ics = CalendarExport.toIcs(
            new ArrayList<Appointment>(), EASTERN);

        assertEquals(0, count(ics, "BEGIN:VEVENT"));
        assertTrue(ics.contains("BEGIN:VCALENDAR"));
        assertTrue(ics.contains("END:VCALENDAR"));
    }

    /**
     * Tests that the same appointment gets the same ID every export.
     */
    public void testStableUid() {
        String first = uid(CalendarExport.toIcs(appointments, EASTERN));
        String second = uid(CalendarExport.toIcs(appointments, EASTERN));

        assertEquals(first, second);
    }

    /**
     * Tests escaping commas, semicolons, backslashes and new lines.
     */
    public void testEscape() {
        assertEquals("a\\, b\\; c\\\\ d\\ne",
            CalendarExport.escape("a, b; c\\ d\ne"));
        assertEquals("", CalendarExport.escape(null));

        appointments.clear();
        appointments.add(new Appointment(
            "Dr. Smith, MD", date, LocalTime.of(10, 0), "Room 2; Floor 1"));

        String ics = CalendarExport.toIcs(appointments, EASTERN);
        assertTrue(ics.contains("LOCATION:Room 2\\; Floor 1"));
        assertTrue(ics.contains("Dr. Smith\\, MD"));
    }

    /**
     * Tests that no line is longer than 75 characters.
     */
    public void testLongLinesAreFolded() {
        appointments.clear();
        appointments.add(new Appointment("Dr. Smith", date,
            LocalTime.of(10, 0),
            "Virginia Tech Schiffert Health Center, McComas Hall, "
            + "895 Washington Street SW, Blacksburg, VA 24061"));

        String ics = CalendarExport.toIcs(appointments, EASTERN);

        for (String line : ics.split("\r\n")) {
            assertTrue(line.length() <= 75);
        }

        // Unfolding gives back the full location
        String unfolded = ics.replace("\r\n ", "");
        assertTrue(unfolded.contains("Blacksburg\\, VA 24061"));
    }

    /**
     * Tests rejecting null arguments.
     */
    public void testNullArguments() {
        try {
            CalendarExport.toIcs(null, EASTERN);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }

        try {
            CalendarExport.toIcs(appointments, null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Tests writing the file and adding ".ics" to the name.
     */
    public void testExportToFile() throws IOException {
        File folder = Files.createTempDirectory("caresync").toFile();
        File saved = CalendarExport.exportToFile(
            appointments, new File(folder, "my-appointments"));

        assertEquals("my-appointments.ics", saved.getName());
        assertTrue(saved.exists());

        String text = new String(
            Files.readAllBytes(saved.toPath()), StandardCharsets.UTF_8);
        assertTrue(text.contains("SUMMARY:Appointment with Dr. Smith"));

        saved.delete();
        folder.delete();
    }

    /**
     * Counts how many times a piece of text appears.
     */
    private int count(String text, String part) {
        int total = 0;
        int index = text.indexOf(part);

        while (index >= 0) {
            total++;
            index = text.indexOf(part, index + part.length());
        }

        return total;
    }

    /**
     * Returns the first UID line.
     */
    private String uid(String ics) {
        int start = ics.indexOf("UID:");
        return ics.substring(start, ics.indexOf("\r\n", start));
    }
}
