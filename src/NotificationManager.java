
import javax.swing.*;
import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Checks once a minute for things the patient should know about and shows
 * a pop-up for each new one:
 * <ul>
 *   <li>an appointment in the next 24 hours, and again in the last hour</li>
 *   <li>a medication that is running low or has run out</li>
 *   <li>a medication dose that is due</li>
 * </ul>
 * Each reminder is shown once.
 *
 * Doses are spread evenly from 8:00 AM to 8:00 PM. One dose a day is due
 * at 8:00 AM, two at 8:00 AM and 8:00 PM, three at 8:00 AM, 2:00 PM and
 * 8:00 PM, and so on.
 */
public class NotificationManager {

    /** How often to check, in seconds. */
    public static final int CHECK_SECONDS = 60;

    /** First dose of the day. */
    public static final LocalTime DAY_START = LocalTime.of(8, 0);

    /** Last dose of the day. */
    public static final LocalTime DAY_END = LocalTime.of(20, 0);

    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private final MedicationTracker tracker;
    private final AppointmentManager appointments;
    private final Component parent;

    // Reminders already shown, so each is shown only once
    private final Set<String> sent;
    private Timer timer;

    /**
     * Creates a notification manager. The parent is the window pop-ups
     * appear over; it can be null.
     */
    public NotificationManager(MedicationTracker tracker,
        AppointmentManager appointments, Component parent) {

        if (tracker == null || appointments == null) {
            throw new IllegalArgumentException(
                "Tracker and appointment manager cannot be null.");
        }

        this.tracker = tracker;
        this.appointments = appointments;
        this.parent = parent;
        this.sent = new HashSet<String>();
    }

    /**
     * Checks right away, then once a minute.
     */
    public void start() {
        stop();
        timer = new Timer(CHECK_SECONDS * 1000, e -> checkAndShow());
        timer.setInitialDelay(1500);
        timer.start();
    }

    /**
     * Stops checking. Call this when the patient logs out.
     */
    public void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    /**
     * Returns true while the minute-by-minute checks are running.
     */
    public boolean isRunning() {
        return timer != null && timer.isRunning();
    }

    /**
     * Checks now and shows any new reminders in one pop-up.
     */
    public void checkAndShow() {
        List<String> messages = checkNow(LocalDateTime.now());

        if (messages.isEmpty() || GraphicsEnvironment.isHeadless()) {
            return;
        }

        StringBuilder text = new StringBuilder();
        for (String message : messages) {
            if (text.length() > 0) {
                text.append("\n\n");
            }
            text.append(message);
        }

        // Not modal, so the patient can keep using the app
        JOptionPane pane = new JOptionPane(
            text.toString(), JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = pane.createDialog(parent, "CareSync Reminder");
        dialog.setModal(false);
        dialog.setAlwaysOnTop(true);
        dialog.setVisible(true);
    }

    /**
     * Finds reminders that are due at the given time and have not been
     * shown yet, and marks them as shown.
     */
    public List<String> checkNow(LocalDateTime now) {
        if (now == null) {
            throw new IllegalArgumentException("Time cannot be null.");
        }

        List<String> messages = new ArrayList<String>();
        checkAppointments(now, messages);
        checkSupply(messages);
        checkDoses(now, messages);
        return messages;
    }

    // ----- Appointments -----

    private void checkAppointments(LocalDateTime now, List<String> messages) {
        for (Appointment a : appointments.getAppointmentsBetween(
            now, now.plusHours(24))) {

            long minutes = Duration.between(now, a.getDateTime()).toMinutes();
            String id = System.identityHashCode(a) + "|" + a.getDateTime();
            String when = TIME_FORMAT.format(a.getTime());

            if (minutes <= 60) {
                if (send("soon|" + id)) {
                    // Do not also send the 24-hour reminder later
                    sent.add("day|" + id);
                    messages.add("Your appointment with " + a.getDoctor()
                        + " is at " + when + " (in " + minutes
                        + " minutes) at " + a.getLocation() + ".");
                }
            }
            else if (send("day|" + id)) {
                String day = a.getDate().equals(now.toLocalDate())
                    ? "today" : "tomorrow";
                messages.add("Reminder: appointment with " + a.getDoctor()
                    + " " + day + " at " + when + " at "
                    + a.getLocation() + ".");
            }
        }
    }

    // ----- Supply -----

    private void checkSupply(List<String> messages) {
        for (Medication m : tracker.getMedications()) {
            String low = "low|" + m.getName().toLowerCase();
            String out = "out|" + m.getName().toLowerCase();

            if (m.getQuantity() == 0) {
                if (send(out)) {
                    sent.add(low);
                    messages.add("You are out of " + m.getName()
                        + ". Refill it and update the quantity.");
                }
            }
            else if (m.isRunningLow(m.getQuantity())) {
                sent.remove(out);
                if (send(low)) {
                    messages.add(m.getName() + " is running low: only "
                        + m.getQuantity() + " dose(s) left.");
                }
            }
            else {
                // Refilled, so remind again the next time it runs low
                sent.remove(low);
                sent.remove(out);
            }
        }
    }

    // ----- Doses -----

    private void checkDoses(LocalDateTime now, List<String> messages) {
        LocalDate today = now.toLocalDate();

        for (Medication m : tracker.getMedications()) {
            if (m.getQuantity() == 0) {
                continue;
            }

            int due = dosesDueBy(m.getFrequency(), now.toLocalTime());
            int taken = m.getDosesTakenOn(today);

            if (taken < due && send("dose|" + m.getName().toLowerCase()
                + "|" + today + "|" + due)) {

                messages.add("Time to take " + m.getDosageText() + " of "
                    + m.getName() + ". " + taken + " of "
                    + m.getFrequency() + " dose(s) taken today.");
            }
        }
    }

    /**
     * Marks a reminder as shown.
     *
     * @return true if it had not been shown before
     */
    private boolean send(String key) {
        return sent.add(key);
    }

    // ----- Dose schedule (also used by the dashboard) -----

    /**
     * Returns the times of day a medication taken this many times a day
     * is due.
     */
    public static List<LocalTime> doseTimes(int frequency) {
        if (frequency <= 0) {
            throw new IllegalArgumentException(
                "Frequency must be greater than zero.");
        }

        List<LocalTime> times = new ArrayList<LocalTime>();

        if (frequency == 1) {
            times.add(DAY_START);
            return times;
        }

        long span = Duration.between(DAY_START, DAY_END).toMinutes();

        for (int i = 0; i < frequency; i++) {
            times.add(DAY_START.plusMinutes(span * i / (frequency - 1)));
        }

        return times;
    }

    /**
     * Returns how many doses should have been taken by this time of day.
     */
    public static int dosesDueBy(int frequency, LocalTime time) {
        int count = 0;

        for (LocalTime doseTime : doseTimes(frequency)) {
            if (!doseTime.isAfter(time)) {
                count++;
            }
        }

        return count;
    }

    /**
     * Returns when the next dose of this medication is due today, or null
     * if every dose for today has been taken.
     */
    public static LocalTime nextDoseTime(Medication medication,
        LocalDate today) {

        List<LocalTime> times = doseTimes(medication.getFrequency());
        int taken = medication.getDosesTakenOn(today);

        if (taken >= times.size()) {
            return null;
        }

        return times.get(taken);
    }
}
