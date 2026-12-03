
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import student.TestCase;

public class CalendarPanelTest extends TestCase {

    private AppointmentManager manager;
    private CalendarPanel calendar;
    private LocalDate day;

    /**
     * Creates a calendar with no appointments before each test.
     */
    public void setUp() {
        manager = new AppointmentManager();
        calendar = new CalendarPanel(manager);
        day = LocalDate.now().plusDays(10);
    }

    /**
     * Tests that the calendar starts on today.
     */
    public void testStartsOnToday() {
        assertEquals(LocalDate.now(), calendar.getSelectedDate());
        assertEquals(YearMonth.now(), calendar.getDisplayedMonth());
        assertTrue(calendar.getSelectedDayAppointments().isEmpty());
    }

    /**
     * Tests moving between months.
     */
    public void testMonthNavigation() {
        YearMonth now = YearMonth.now();

        calendar.nextMonth();
        assertEquals(now.plusMonths(1), calendar.getDisplayedMonth());

        calendar.previousMonth();
        calendar.previousMonth();
        assertEquals(now.minusMonths(1), calendar.getDisplayedMonth());

        calendar.showMonth(YearMonth.of(2030, 2));
        assertEquals(YearMonth.of(2030, 2), calendar.getDisplayedMonth());
    }

    /**
     * Tests that days with appointments are marked, and the calendar
     * updates itself when one is added or cancelled.
     */
    public void testMarksDaysWithAppointments() {
        calendar.selectDate(day);
        assertFalse(calendar.isMarked(day));

        manager.scheduleAppointment(new Appointment(
            "Dr. Smith", day, LocalTime.of(14, 30), "Clinic"));

        assertTrue(calendar.isMarked(day));
        assertFalse(calendar.isMarked(day.plusDays(1)));

        manager.cancel(0);
        assertFalse(calendar.isMarked(day));
    }

    /**
     * Tests that clicking a day lists its appointments in time order.
     */
    public void testSelectDayListsAppointments() {
        Appointment afternoon = new Appointment(
            "Dr. Smith", day, LocalTime.of(14, 30), "Clinic");
        Appointment morning = new Appointment(
            "Dr. Lee", day, LocalTime.of(9, 0), "Hospital");
        manager.scheduleAppointment(afternoon);
        manager.scheduleAppointment(morning);

        calendar.selectDate(day);

        assertEquals(day, calendar.getSelectedDate());
        assertEquals(YearMonth.from(day), calendar.getDisplayedMonth());
        assertEquals(2, calendar.getSelectedDayAppointments().size());
        assertSame(morning, calendar.getSelectedDayAppointments().get(0));

        assertNull(calendar.getSelectedAppointment());
        calendar.selectAppointment(1);
        assertSame(afternoon, calendar.getSelectedAppointment());
    }

    /**
     * Tests that a detached calendar stops updating.
     */
    public void testDetach() {
        calendar.selectDate(day);
        calendar.detach();

        manager.scheduleAppointment(new Appointment(
            "Dr. Smith", day, LocalTime.of(14, 30), "Clinic"));

        assertFalse(calendar.isMarked(day));

        calendar.refresh();
        assertTrue(calendar.isMarked(day));
    }

    /**
     * Tests rejecting null arguments.
     */
    public void testNullArguments() {
        try {
            new CalendarPanel(null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }

        try {
            calendar.selectDate(null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }

        try {
            calendar.showMonth(null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            // Expected
        }
    }
}
