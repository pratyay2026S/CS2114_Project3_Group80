
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A month calendar that marks the days with appointments. Clicking a day
 * lists that day's appointments underneath. It watches the appointment
 * manager, so it updates itself when appointments change.
 *
 * Call detach() when the window that holds it closes.
 */
public class CalendarPanel extends JPanel implements Observer {

    private static final DateTimeFormatter MONTH_FORMAT =
        DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US);

    private static final DateTimeFormatter DAY_FORMAT =
        DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.US);

    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    // Six weeks always fit any month
    private static final int CELLS = 42;

    private final AppointmentManager manager;

    private YearMonth month;
    private LocalDate selectedDate;
    private List<Appointment> dayAppointments;

    private JLabel monthLabel;
    private JLabel[] dayCells;
    private LocalDate[] cellDates;
    private JLabel dayTitle;
    private DefaultListModel<String> dayListModel;
    private JList<String> dayList;

    /**
     * Creates a calendar showing the current month with today selected.
     */
    public CalendarPanel(AppointmentManager manager) {
        if (manager == null) {
            throw new IllegalArgumentException(
                "Appointment manager cannot be null.");
        }

        this.manager = manager;
        this.selectedDate = LocalDate.now();
        this.month = YearMonth.from(selectedDate);
        this.dayAppointments = new ArrayList<Appointment>();

        buildLayout();
        manager.addObserver(this);
        refresh();
    }

    // ----- Layout -----

    private void buildLayout() {
        setLayout(new BorderLayout(0, Theme.GAP));
        setOpaque(false);

        // Header: < December 2026 > Today
        JButton previous = new JButton("<");
        JButton next = new JButton(">");
        JButton today = new JButton("Today");
        Theme.styleSecondaryButton(previous);
        Theme.styleSecondaryButton(next);
        Theme.styleSecondaryButton(today);
        previous.setToolTipText("Previous month");
        next.setToolTipText("Next month");

        previous.addActionListener(e -> previousMonth());
        next.addActionListener(e -> nextMonth());
        today.addActionListener(e -> selectDate(LocalDate.now()));

        monthLabel = new JLabel("", SwingConstants.CENTER);
        Theme.styleHeading(monthLabel);

        JPanel arrows = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        arrows.setOpaque(false);
        arrows.add(previous);
        arrows.add(next);
        arrows.add(today);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(monthLabel, BorderLayout.WEST);
        header.add(arrows, BorderLayout.EAST);

        // Grid: weekday names, then 6 weeks of days
        JPanel grid = new JPanel(new GridLayout(7, 7, 3, 3));
        grid.setOpaque(false);

        for (DayOfWeek day : weekOrder()) {
            JLabel name = new JLabel(
                day.getDisplayName(TextStyle.SHORT, Locale.US),
                SwingConstants.CENTER);
            Theme.styleHint(name);
            grid.add(name);
        }

        dayCells = new JLabel[CELLS];
        cellDates = new LocalDate[CELLS];

        for (int i = 0; i < CELLS; i++) {
            final int cell = i;
            JLabel label = new JLabel("", SwingConstants.CENTER);
            label.setOpaque(true);
            label.setFont(Theme.BODY_FONT);
            label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            label.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectDate(cellDates[cell]);
                }
            });
            dayCells[i] = label;
            grid.add(label);
        }

        JPanel top = new JPanel(new BorderLayout(0, Theme.GAP));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(grid, BorderLayout.CENTER);

        // Day list under the grid
        dayTitle = new JLabel();
        Theme.styleLabel(dayTitle);
        dayTitle.setFont(Theme.BUTTON_FONT);

        dayListModel = new DefaultListModel<String>();
        dayList = new JList<String>(dayListModel);
        Theme.styleList(dayList);
        dayList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dayList.setVisibleRowCount(3);

        JPanel bottom = new JPanel(new BorderLayout(0, 4));
        bottom.setOpaque(false);
        bottom.add(dayTitle, BorderLayout.NORTH);
        bottom.add(new JScrollPane(dayList), BorderLayout.CENTER);

        add(top, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    /**
     * Sunday first, the way US calendars show weeks.
     */
    private static DayOfWeek[] weekOrder() {
        return new DayOfWeek[] {
            DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY
        };
    }

    // ----- Navigation -----

    /**
     * Shows a different month. The selected day stays the same.
     */
    public void showMonth(YearMonth newMonth) {
        if (newMonth == null) {
            throw new IllegalArgumentException("Month cannot be null.");
        }

        month = newMonth;
        refresh();
    }

    public void nextMonth() {
        showMonth(month.plusMonths(1));
    }

    public void previousMonth() {
        showMonth(month.minusMonths(1));
    }

    /**
     * Selects a day, switching months if needed, and lists its
     * appointments.
     */
    public void selectDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }

        selectedDate = date;
        month = YearMonth.from(date);
        refresh();
    }

    // ----- Information for other classes and tests -----

    public YearMonth getDisplayedMonth() {
        return month;
    }

    public LocalDate getSelectedDate() {
        return selectedDate;
    }

    /**
     * Returns the selected day's appointments, earliest first.
     */
    public List<Appointment> getSelectedDayAppointments() {
        return new ArrayList<Appointment>(dayAppointments);
    }

    /**
     * Returns the appointment highlighted in the day list, or null.
     */
    public Appointment getSelectedAppointment() {
        int index = dayList.getSelectedIndex();

        if (index < 0 || index >= dayAppointments.size()) {
            return null;
        }

        return dayAppointments.get(index);
    }

    /**
     * Highlights an appointment in the day list.
     */
    public void selectAppointment(int index) {
        dayList.setSelectedIndex(index);
    }

    /**
     * Returns true if the day is shown as having appointments.
     */
    public boolean isMarked(LocalDate date) {
        for (int i = 0; i < CELLS; i++) {
            if (date.equals(cellDates[i])) {
                return dayCells[i].getToolTipText() != null;
            }
        }

        return false;
    }

    /**
     * Stops watching the appointment manager.
     */
    public void detach() {
        manager.removeObserver(this);
    }

    // ----- Updating -----

    /**
     * Called by the appointment manager when appointments change.
     */
    @Override
    public void update(List<String> appointments) {
        if (!SwingUtilities.isEventDispatchThread()
            && !GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(this::refresh);
            return;
        }

        refresh();
    }

    /**
     * Redraws the grid and the selected day's list.
     */
    public void refresh() {
        monthLabel.setText(MONTH_FORMAT.format(month));

        LocalDate first = month.atDay(1);
        int offset = first.getDayOfWeek().getValue() % 7; // Sunday = 0
        LocalDate start = first.minusDays(offset);
        LocalDate today = LocalDate.now();

        for (int i = 0; i < CELLS; i++) {
            LocalDate date = start.plusDays(i);
            cellDates[i] = date;
            styleCell(dayCells[i], date, today);
        }

        dayAppointments = manager.getAppointmentsOn(selectedDate);
        dayTitle.setText(DAY_FORMAT.format(selectedDate)
            + (dayAppointments.isEmpty() ? " - no appointments" : ""));

        dayListModel.clear();
        for (Appointment a : dayAppointments) {
            dayListModel.addElement(TIME_FORMAT.format(a.getTime())
                + "  " + a.getDoctor() + "  (" + a.getLocation() + ")");
        }

        repaint();
    }

    /**
     * Colors one day: selected days are teal, days with appointments are
     * light teal with a dot, today has an orange outline, and days from
     * other months are grey.
     */
    private void styleCell(JLabel cell, LocalDate date, LocalDate today) {
        int count = manager.getAppointmentsOn(date).size();
        boolean inMonth = YearMonth.from(date).equals(month);
        boolean selected = date.equals(selectedDate);

        String number = String.valueOf(date.getDayOfMonth());
        cell.setText(count > 0
            ? "<html><center>" + number
                + "<br><font size='2'>&#9679;</font></center></html>"
            : number);
        cell.setToolTipText(count > 0
            ? count + " appointment" + (count == 1 ? "" : "s") : null);

        Color background = Theme.SURFACE;
        Color text = inMonth ? Theme.TEXT : Theme.BORDER;
        Font font = Theme.BODY_FONT;

        if (count > 0) {
            background = Theme.PRIMARY_LIGHT;
            text = inMonth ? Theme.PRIMARY_DARK : Theme.TEXT_MUTED;
            font = Theme.BUTTON_FONT;
        }

        if (selected) {
            background = Theme.PRIMARY;
            text = Color.WHITE;
            font = Theme.BUTTON_FONT;
        }

        cell.setBackground(background);
        cell.setForeground(text);
        cell.setFont(font);
        cell.setBorder(date.equals(today)
            ? BorderFactory.createLineBorder(Theme.ACCENT, 2)
            : BorderFactory.createLineBorder(Theme.BORDER, 1));
    }
}
