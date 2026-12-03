
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Medication {

    /** Unit used when none is given. */
    public static final String DEFAULT_UNIT = "mg";

    private String name;
    private int dosage;
    private String unit;
    private int frequency;
    private int quantity;

    // Times each dose was taken, oldest first
    private final List<LocalDateTime> doseHistory;

    /**
     * Creates a new medication.
     */
    public Medication(
        String name,
        int dosage,
        int frequency,
        int quantity
    ) {
        this(name, dosage, DEFAULT_UNIT, frequency, quantity);
    }

    /**
     * Creates a new medication with a dosage unit, such as "mg",
     * "mL" or "tablet".
     */
    public Medication(
        String name,
        int dosage,
        String unit,
        int frequency,
        int quantity
    ) {
        doseHistory = new ArrayList<LocalDateTime>();
        setName(name);
        setDosage(dosage);
        setUnit(unit);
        setFrequency(frequency);
        setQuantity(quantity);
    }

    /**
     * Returns the medication name.
     */
    public String getName() {
        return name;
    }

    /**
     * Changes the medication name.
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Medication name cannot be empty."
            );
        }

        this.name = name;
    }

    /**
     * Returns the medication dosage.
     */
    public int getDosage() {
        return dosage;
    }

    /**
     * Updates the dosage.
     */
    public void setDosage(int dosage) {
        if (dosage <= 0) {
            throw new IllegalArgumentException(
                "Dosage must be greater than zero."
            );
        }

        this.dosage = dosage;
    }

    /**
     * Returns the dosage unit, such as "mg".
     */
    public String getUnit() {
        return unit;
    }

    /**
     * Updates the dosage unit.
     */
    public void setUnit(String unit) {
        if (unit == null || unit.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Dosage unit cannot be empty."
            );
        }

        this.unit = unit.trim();
    }

    /**
     * Returns the dosage with its unit, for example "200 mg".
     */
    public String getDosageText() {
        return dosage + " " + unit;
    }

    /**
     * Returns the number of doses per day.
     */
    public int getFrequency() {
        return frequency;
    }

    /**
     * Updates the number of doses per day.
     */
    public void setFrequency(int frequency) {
        if (frequency <= 0) {
            throw new IllegalArgumentException(
                "Frequency must be greater than zero."
            );
        }

        this.frequency = frequency;
    }

    /**
     * Returns the remaining medication quantity.
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Updates the remaining medication quantity.
     */
    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(
                "Quantity cannot be negative."
            );
        }

        this.quantity = quantity;
    }

    /**
     * Records that a dose was taken at the given time.
     */
    public void recordDose(LocalDateTime takenAt) {
        if (takenAt == null) {
            throw new IllegalArgumentException(
                "Dose time cannot be null."
            );
        }

        doseHistory.add(takenAt);
    }

    /**
     * Returns every time a dose was taken, oldest first.
     */
    public List<LocalDateTime> getDoseHistory() {
        return new ArrayList<LocalDateTime>(doseHistory);
    }

    /**
     * Returns when the last dose was taken, or null if never.
     */
    public LocalDateTime getLastTaken() {
        if (doseHistory.isEmpty()) {
            return null;
        }

        return doseHistory.get(doseHistory.size() - 1);
    }

    /**
     * Returns how many doses were taken on the given day.
     */
    public int getDosesTakenOn(LocalDate day) {
        int count = 0;

        for (LocalDateTime time : doseHistory) {
            if (time.toLocalDate().equals(day)) {
                count++;
            }
        }

        return count;
    }

    /**
     * Checks whether medication supply is low.
     * A quantity of 5 or fewer is considered low.
     */
    public boolean isRunningLow(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(
                "Quantity cannot be negative."
            );
        }

        return quantity <= 5;
    }
}
