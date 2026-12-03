
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MedicationTracker {

    // Instance variables
    private ArrayList<Medication> medications;
    private LinkedQueue<Medication> doseQueue;
    private List<Observer> observers;
    private Map<Medication, Integer> dosesTaken;
    private List<DoseRecord> doseHistory;

    // Format for "Last taken" in the medication list
    private static final DateTimeFormatter LAST_TAKEN_FORMAT =
        DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.US);

    // Constructor
    public MedicationTracker() {
        medications = new ArrayList<Medication>();
        doseQueue = new LinkedQueue<Medication>();
        observers = new ArrayList<Observer>();
        dosesTaken = new HashMap<Medication, Integer>();
        doseHistory = new ArrayList<DoseRecord>();
    }

    // Adds an observer
    public void addObserver(Observer o) {
        if (o == null) {
            throw new IllegalArgumentException("Observer cannot be null.");
        }

        observers.add(o);
    }

    // Removes an observer when its view is closed
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    // Notifies observers
    public void notifyObservers() {
        List<String> medicationInfo = new ArrayList<String>();

        for (Medication m : medications) {
            LocalDateTime last = m.getLastTaken();
            medicationInfo.add(
                "Name: " + m.getName()
                + ", Dosage: " + m.getDosageText()
                + ", Frequency: " + m.getFrequency() + "/day"
                + ", Quantity: " + m.getQuantity()
                + ", Last taken: " + (last == null
                    ? "never" : LAST_TAKEN_FORMAT.format(last))
            );
        }

        for (Observer o : observers) {
            o.update(medicationInfo);
        }
    }

    // Adds a medication
    public void addMedication(Medication m) {
        if (m == null) {
            throw new IllegalArgumentException("Medication cannot be null.");
        }

        for (Medication existing : medications) {
            if (existing.getName().equalsIgnoreCase(m.getName())) {
                throw new IllegalArgumentException(
                    "A medication with this name already exists.");
            }
        }

        medications.add(m);
        dosesTaken.put(m, 0);

        // Add weekly doses to the queue
        for (int i = 0; i < m.getFrequency() * 7; i++) {
            doseQueue.enqueue(m);
        }

        notifyObservers();
    }

    /**
     * Updates medication details and adjusts the remaining weekly doses.
     * Doses already taken are not restored when the frequency changes.
     */
    public void updateMedication(Medication medication) {
        if (medication == null) {
            throw new IllegalArgumentException("Medication cannot be null.");
        }

        for (Medication existing : medications) {
            if (existing.getName().equalsIgnoreCase(medication.getName())) {
                if (existing.getFrequency() != medication.getFrequency()) {
                    List<Medication> remaining = new ArrayList<Medication>();
                    while (!doseQueue.isEmpty()) {
                        Medication dose = doseQueue.dequeue();
                        remaining.add(dose);
                    }
                    int newCount = Math.max(0,
                        medication.getFrequency() * 7 - dosesTaken.get(existing));
                    boolean inserted = false;
                    for (Medication dose : remaining) {
                        if (dose == existing) {
                            if (!inserted) {
                                for (int i = 0; i < newCount; i++) {
                                    doseQueue.enqueue(existing);
                                }
                                inserted = true;
                            }
                        }
                        else {
                            doseQueue.enqueue(dose);
                        }
                    }
                    if (!inserted) {
                        for (int i = 0; i < newCount; i++) {
                            doseQueue.enqueue(existing);
                        }
                    }
                }
                existing.setDosage(medication.getDosage());
                existing.setUnit(medication.getUnit());
                existing.setFrequency(medication.getFrequency());
                existing.setQuantity(medication.getQuantity());
                notifyObservers();
                return;
            }
        }
        throw new IllegalArgumentException(
            "Medication not found: " + medication.getName());
    }

    // Removes a medication by name
    public boolean removeMedication(String medicationName) {
        if (medicationName == null || medicationName.trim().isEmpty()) {
            throw new IllegalArgumentException("Medication name cannot be empty.");
        }

        Medication removed = null;

        for (Medication m : medications) {
            if (m.getName().equalsIgnoreCase(medicationName)) {
                removed = m;
                break;
            }
        }

        if (removed == null) {
            return false;
        }

        medications.remove(removed);
        dosesTaken.remove(removed);

        // Rebuild the queue without the removed medication
        List<Medication> remainingDoses = new ArrayList<Medication>();

        while (!doseQueue.isEmpty()) {
            Medication current = doseQueue.dequeue();

            if (current != removed) {
                remainingDoses.add(current);
            }
        }

        for (Medication m : remainingDoses) {
            doseQueue.enqueue(m);
        }

        notifyObservers();
        return true;
    }

    /**
     * Takes the next dose in the queue. A medication that has run out
     * is skipped, so it no longer blocks the medications behind it.
     */
    public Medication takeNextDose() {
        if (doseQueue.isEmpty()) {
            throw new IllegalStateException("No doses remaining.");
        }

        Medication next = null;
        LinkedQueue<Medication> rebuilt = new LinkedQueue<Medication>();

        // Move the first dose that still has supply out of the queue,
        // keeping every other dose in its original order.
        while (!doseQueue.isEmpty()) {
            Medication dose = doseQueue.dequeue();

            if (next == null && dose.getQuantity() > 0) {
                next = dose;
            }
            else {
                rebuilt.enqueue(dose);
            }
        }

        doseQueue = rebuilt;

        if (next == null) {
            throw new IllegalStateException("Medication supply is empty.");
        }

        recordDose(next, LocalDateTime.now());
        notifyObservers();

        return next;
    }

    /**
     * Takes a dose of the named medication right now.
     *
     * @return the record of the dose, for example "Took 200 mg Ibuprofen"
     */
    public DoseRecord takeDose(String medicationName) {
        return takeDose(medicationName, LocalDateTime.now());
    }

    /**
     * Takes a dose of the named medication at the given time.
     *
     * @throws IllegalArgumentException if the medication does not exist
     * @throws IllegalStateException if it has run out or has no doses
     *         left this week
     */
    public DoseRecord takeDose(String medicationName, LocalDateTime takenAt) {
        if (takenAt == null) {
            throw new IllegalArgumentException("Dose time cannot be null.");
        }

        Medication medication = getMedication(medicationName);

        if (medication == null) {
            throw new IllegalArgumentException(
                "Medication not found: " + medicationName);
        }

        if (medication.getQuantity() <= 0) {
            throw new IllegalStateException(
                medication.getName() + " has run out. Update the quantity "
                + "after you refill it.");
        }

        if (!removeFirstDose(medication)) {
            throw new IllegalStateException(
                "All of this week's doses of " + medication.getName()
                + " have been taken.");
        }

        DoseRecord record = recordDose(medication, takenAt);
        notifyObservers();

        return record;
    }

    /**
     * Returns the medication with this name (ignoring case), or null.
     */
    public Medication getMedication(String medicationName) {
        if (medicationName == null) {
            return null;
        }

        for (Medication m : medications) {
            if (m.getName().equalsIgnoreCase(medicationName.trim())) {
                return m;
            }
        }

        return null;
    }

    /**
     * Returns every dose taken, oldest first.
     */
    public List<DoseRecord> getDoseHistory() {
        return new ArrayList<DoseRecord>(doseHistory);
    }

    /**
     * Returns when the named medication was last taken, or null if
     * it was never taken or does not exist.
     */
    public LocalDateTime getLastTaken(String medicationName) {
        Medication medication = getMedication(medicationName);
        return medication == null ? null : medication.getLastTaken();
    }

    /**
     * Returns how many doses of this medication are still scheduled
     * for this week.
     */
    public int getRemainingDoses(Medication medication) {
        int count = 0;
        LinkedQueue<Medication> rebuilt = new LinkedQueue<Medication>();

        while (!doseQueue.isEmpty()) {
            Medication dose = doseQueue.dequeue();
            if (dose == medication) {
                count++;
            }
            rebuilt.enqueue(dose);
        }

        doseQueue = rebuilt;
        return count;
    }

    /**
     * Removes the first queued dose of this medication.
     *
     * @return false if it had no doses left in the queue
     */
    private boolean removeFirstDose(Medication medication) {
        boolean removed = false;
        LinkedQueue<Medication> rebuilt = new LinkedQueue<Medication>();

        while (!doseQueue.isEmpty()) {
            Medication dose = doseQueue.dequeue();

            if (!removed && dose == medication) {
                removed = true;
            }
            else {
                rebuilt.enqueue(dose);
            }
        }

        doseQueue = rebuilt;
        return removed;
    }

    /**
     * Uses up one dose: lowers the quantity, counts it for the week
     * and saves the time.
     */
    private DoseRecord recordDose(Medication medication,
        LocalDateTime takenAt) {

        medication.setQuantity(medication.getQuantity() - 1);
        dosesTaken.put(medication, dosesTaken.get(medication) + 1);
        medication.recordDose(takenAt);

        DoseRecord record = new DoseRecord(medication, takenAt);
        doseHistory.add(record);
        return record;
    }

    // Returns medications running low
    public List<Medication> getLowSupply() {
        List<Medication> lowSupply = new ArrayList<Medication>();

        for (Medication m : medications) {
            if (m.isRunningLow(m.getQuantity())) {
                lowSupply.add(m);
            }
        }

        return lowSupply;
    }

    // Returns all medications
    public List<Medication> getMedications() {
        return new ArrayList<Medication>(medications);
    }
}
