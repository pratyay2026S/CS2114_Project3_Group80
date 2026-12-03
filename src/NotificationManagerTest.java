
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import student.TestCase;

public class NotificationManagerTest extends TestCase {

    private MedicationTracker tracker;
    private AppointmentManager appointments;
    private NotificationManager notifications;
    private LocalDate future;

    /**
     * Creates empty models before each test.
     */
    public void setUp() {
        tracker = new MedicationTracker();
        appointments = new AppointmentManager();
        notifications = new NotificationManager(tracker, appointments, null);
        future = LocalDate.now().plusDays(5);
    }

    /**
     * Tests the dose schedule for different frequencies.
     */
    public void testDoseTimes() {
        assertEquals(1, NotificationManager.doseTimes(1).size());
        assertEquals(LocalTime.of(8, 0),
            NotificationManager.doseTimes(1).get(0));

        List<LocalTime> twice = NotificationManager.doseTimes(2);
        assertEquals(LocalTime.of(8, 0), twice.get(0));
        assertEquals(LocalTime.of(20, 0), twice.get(1));

        List<LocalTime> three = NotificationManager.doseTimes(3);
        assertEquals(LocalTime.of(14, 0), three.get(1));

        try {
            NotificationManager.doseTimes(0);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Tests counting doses due by a time of day.
     */
    public void testDosesDueBy() {
        assertEquals(0, NotificationManager.dosesDueBy(2, LocalTime.of(7, 59)));
        assertEquals(1, NotificationManager.dosesDueBy(2, LocalTime.of(8, 0)));
        assertEquals(1, NotificationManager.dosesDueBy(2, LocalTime.of(19, 0)));
        assertEquals(2, NotificationManager.dosesDueBy(2, LocalTime.of(21, 0)));
    }

    /**
     * Tests the next dose time as doses are taken.
     */
    public void testNextDoseTime() {
        Medication ibuprofen = new Medication("Ibuprofen", 200, 2, 20);
        LocalDate today = LocalDate.of(2026, 12, 2);

        assertEquals(LocalTime.of(8, 0),
            NotificationManager.nextDoseTime(ibuprofen, today));

        ibuprofen.recordDose(today.atTime(8, 5));
        assertEquals(LocalTime.of(20, 0),
            NotificationManager.nextDoseTime(ibuprofen, today));

        ibuprofen.recordDose(today.atTime(20, 1));
        assertNull(NotificationManager.nextDoseTime(ibuprofen, today));
    }

    /**
     * Tests the 24-hour and 1-hour appointment reminders, each shown once.
     */
    public void testAppointmentReminders() {
        appointments.scheduleAppointment(new Appointment(
            "Dr. Smith", future, LocalTime.of(14, 30), "Clinic"));

        // Two days before: nothing yet
        assertTrue(notifications.checkNow(
            future.minusDays(2).atTime(14, 30)).isEmpty());

        // The day before: a reminder
        List<String> dayBefore = notifications.checkNow(
            future.minusDays(1).atTime(15, 0));
        assertEquals(1, dayBefore.size());
        assertTrue(dayBefore.get(0).contains("Dr. Smith"));
        assertTrue(dayBefore.get(0).contains("tomorrow at 2:30 PM"));

        // Not repeated
        assertTrue(notifications.checkNow(
            future.minusDays(1).atTime(16, 0)).isEmpty());

        // 30 minutes before: a second reminder
        List<String> soon = notifications.checkNow(future.atTime(14, 0));
        assertEquals(1, soon.size());
        assertTrue(soon.get(0).contains("in 30 minutes"));

        assertTrue(notifications.checkNow(future.atTime(14, 10)).isEmpty());
    }

    /**
     * Tests low supply and out-of-supply reminders.
     */
    public void testSupplyReminders() {
        Medication vitamin = new Medication("Vitamin C", 500, 1, 3);
        tracker.addMedication(vitamin);
        LocalDateTime night = LocalDate.now().atTime(7, 0);

        List<String> first = notifications.checkNow(night);
        assertEquals(1, first.size());
        assertTrue(first.get(0).contains("running low"));

        // Only once while it stays low
        assertTrue(notifications.checkNow(night.plusMinutes(1)).isEmpty());

        vitamin.setQuantity(0);
        List<String> out = notifications.checkNow(night.plusMinutes(2));
        assertEquals(1, out.size());
        assertTrue(out.get(0).contains("out of Vitamin C"));

        // After a refill it can warn again later
        vitamin.setQuantity(30);
        assertTrue(notifications.checkNow(night.plusMinutes(3)).isEmpty());
        vitamin.setQuantity(2);
        assertEquals(1, notifications.checkNow(night.plusMinutes(4)).size());
    }

    /**
     * Tests reminders for doses that are due.
     */
    public void testDoseReminders() {
        Medication ibuprofen = new Medication("Ibuprofen", 200, 2, 20);
        tracker.addMedication(ibuprofen);
        LocalDate today = LocalDate.now();

        // Before 8 AM nothing is due
        assertTrue(notifications.checkNow(today.atTime(7, 0)).isEmpty());

        // At 8 AM the first dose is due
        List<String> morning = notifications.checkNow(today.atTime(8, 1));
        assertEquals(1, morning.size());
        assertTrue(morning.get(0).contains("Time to take 200 mg of Ibuprofen"));

        // Shown once
        assertTrue(notifications.checkNow(today.atTime(9, 0)).isEmpty());

        // Taking it means no reminder until the evening dose
        tracker.takeDose("Ibuprofen", today.atTime(9, 5));
        assertTrue(notifications.checkNow(today.atTime(19, 0)).isEmpty());

        List<String> evening = notifications.checkNow(today.atTime(20, 0));
        assertEquals(1, evening.size());
        assertTrue(evening.get(0).contains("1 of 2"));
    }

    /**
     * Tests that a medication that has run out gets no dose reminder.
     */
    public void testNoDoseReminderWhenOut() {
        tracker.addMedication(new Medication("Vitamin D", 1000, 1, 0));

        List<String> messages = notifications.checkNow(
            LocalDate.now().atTime(9, 0));

        assertEquals(1, messages.size());
        assertTrue(messages.get(0).contains("out of"));
    }

    /**
     * Tests starting and stopping the timer.
     */
    public void testStartStop() {
        assertFalse(notifications.isRunning());
        notifications.start();
        assertTrue(notifications.isRunning());
        notifications.stop();
        assertFalse(notifications.isRunning());
    }

    /**
     * Tests rejecting null arguments.
     */
    public void testNullArguments() {
        try {
            new NotificationManager(null, appointments, null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }

        try {
            notifications.checkNow(null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }
}
