
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * One dose that was taken: which medication, how much, and when.
 */
public class DoseRecord {

    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("MMM d 'at' h:mm a", Locale.US);

    private final String medicationName;
    private final int dosage;
    private final String unit;
    private final LocalDateTime takenAt;

    /**
     * Records a dose of a medication taken at the given time.
     */
    public DoseRecord(Medication medication, LocalDateTime takenAt) {
        if (medication == null || takenAt == null) {
            throw new IllegalArgumentException(
                "Medication and time cannot be null.");
        }

        this.medicationName = medication.getName();
        this.dosage = medication.getDosage();
        this.unit = medication.getUnit();
        this.takenAt = takenAt;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public int getDosage() {
        return dosage;
    }

    public String getUnit() {
        return unit;
    }

    public LocalDateTime getTakenAt() {
        return takenAt;
    }

    /**
     * Returns a short description, for example "Took 200 mg Ibuprofen".
     */
    public String getDescription() {
        return "Took " + dosage + " " + unit + " " + medicationName;
    }

    /**
     * Returns the description with the time, for example
     * "Took 200 mg Ibuprofen on Dec 2 at 7:15 PM".
     */
    @Override
    public String toString() {
        return getDescription() + " on " + TIME_FORMAT.format(takenAt);
    }
}
