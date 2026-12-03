
import java.time.LocalDateTime;
import student.TestCase;

public class DoseRecordTest extends TestCase {

    /**
     * Tests the record's details and text.
     */
    public void testRecord() {
        Medication ibuprofen = new Medication("Ibuprofen", 200, 2, 20);
        LocalDateTime time = LocalDateTime.of(2026, 12, 2, 19, 15);

        DoseRecord record = new DoseRecord(ibuprofen, time);

        assertEquals("Ibuprofen", record.getMedicationName());
        assertEquals(200, record.getDosage());
        assertEquals("mg", record.getUnit());
        assertEquals(time, record.getTakenAt());
        assertEquals("Took 200 mg Ibuprofen", record.getDescription());
        assertEquals("Took 200 mg Ibuprofen on Dec 2 at 7:15 PM",
            record.toString());
    }

    /**
     * Tests that the record keeps the dosage at the time it was taken,
     * even if the medication changes later.
     */
    public void testRecordKeepsOldDosage() {
        Medication ibuprofen = new Medication("Ibuprofen", 200, 2, 20);
        DoseRecord record = new DoseRecord(
            ibuprofen, LocalDateTime.of(2026, 12, 2, 9, 0));

        ibuprofen.setDosage(400);

        assertEquals(200, record.getDosage());
    }

    /**
     * Tests rejecting null arguments.
     */
    public void testNullArguments() {
        try {
            new DoseRecord(null, LocalDateTime.now());
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }

        try {
            new DoseRecord(new Medication("A", 1, 1, 1), null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }
}
