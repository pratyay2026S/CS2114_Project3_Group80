
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class DashboardView extends JFrame implements Observer {

    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.US);

    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private Patient patient;
    private PatientController patientController;

    private JLabel welcomeLabel;
    private JButton medicationButton;
    private JButton appointmentButton;
    private JButton logoutButton;
    private JButton exportButton;
    private AppointmentView appointmentView;

    private CalendarPanel calendarPanel;
    private JPanel medicationListPanel;
    private NotificationManager notifications;

    /**
     * Creates the patient dashboard.
     */
    public DashboardView(
        Patient patient,
        PatientController patientController
    ) {
        if (patient == null || patientController == null) {
            throw new IllegalArgumentException(
                "Patient and controller cannot be null."
            );
        }

        this.patient = patient;
        this.patientController = patientController;

        setTitle("CareSync - Dashboard");
        setSize(1000, 660);
        setMinimumSize(new Dimension(860, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        Theme.styleFrame(this);

        initializeComponents();
        patient.getTracker().addObserver(this);
        patient.getAppointmentManager().addObserver(this);

        // Pop-up reminders for appointments, low supply and due doses
        notifications = new NotificationManager(
            patient.getTracker(),
            patient.getAppointmentManager(),
            this
        );
        notifications.start();
    }

    /**
     * Creates the dashboard interface.
     */
    private void initializeComponents() {
        setLayout(new BorderLayout(15, 15));

        // ----- Header -----
        JPanel headerPanel = new JPanel(
            new BorderLayout()
        );
        headerPanel.setOpaque(false);
        headerPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 24, 0, 24)
        );

        JLabel titleLabel = new JLabel("CareSync Dashboard");
        Theme.styleTitle(titleLabel);

        welcomeLabel = new JLabel(
            "Welcome, " + patient.getName() + "!"
        );
        Theme.styleLabel(welcomeLabel);

        JLabel dateLabel = new JLabel(
            DATE_FORMAT.format(LocalDate.now()),
            SwingConstants.RIGHT
        );
        Theme.styleHint(dateLabel);
        dateLabel.setFont(Theme.BODY_FONT);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(welcomeLabel, BorderLayout.SOUTH);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // ----- Calendar on the left, today's medications on the right -----
        JPanel center = new JPanel(new GridLayout(1, 2, 16, 0));
        center.setOpaque(false);
        center.setBorder(
            BorderFactory.createEmptyBorder(0, 24, 0, 24)
        );

        calendarPanel = new CalendarPanel(patient.getAppointmentManager());
        center.add(card("Appointments", calendarPanel));

        medicationListPanel = new JPanel();
        medicationListPanel.setLayout(
            new BoxLayout(medicationListPanel, BoxLayout.Y_AXIS));
        medicationListPanel.setBackground(Theme.SURFACE);

        JScrollPane medScroll = new JScrollPane(medicationListPanel);
        medScroll.setBorder(BorderFactory.createEmptyBorder());
        medScroll.getVerticalScrollBar().setUnitIncrement(12);
        center.add(card("Today's Medications", medScroll));

        add(center, BorderLayout.CENTER);

        // ----- Buttons -----
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(
            BorderFactory.createEmptyBorder(0, 24, 20, 24)
        );

        medicationButton = new JButton("Manage Medications");
        appointmentButton = new JButton("Manage Appointments");
        exportButton = new JButton("Export to Calendar");
        logoutButton = new JButton("Logout");

        Theme.stylePrimaryButton(medicationButton);
        Theme.stylePrimaryButton(appointmentButton);
        Theme.styleSecondaryButton(exportButton);
        Theme.styleSecondaryButton(logoutButton);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(medicationButton);
        left.add(appointmentButton);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(exportButton);
        right.add(logoutButton);

        bottomPanel.add(left, BorderLayout.WEST);
        bottomPanel.add(right, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        setupActions();
        refreshMedications();
    }

    /**
     * Wraps content in a white card with a heading.
     */
    private JPanel card(String heading, JComponent content) {
        JPanel card = new JPanel(new BorderLayout(0, Theme.GAP));
        Theme.styleCard(card);

        JLabel label = new JLabel(heading);
        Theme.styleHeading(label);

        card.add(label, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /**
     * Rebuilds the list of today's medications.
     */
    private void refreshMedications() {
        medicationListPanel.removeAll();

        List<Medication> medications = patient.getTracker().getMedications();

        if (medications.isEmpty()) {
            JLabel empty = new JLabel(
                "<html>No medications yet.<br>"
                + "Use Manage Medications to add one.</html>");
            Theme.styleHint(empty);
            empty.setFont(Theme.BODY_FONT);
            empty.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
            medicationListPanel.add(empty);
        }

        for (Medication m : medications) {
            medicationListPanel.add(medicationRow(m));
        }

        medicationListPanel.revalidate();
        medicationListPanel.repaint();
    }

    /**
     * Makes one medication row: name and dose, today's progress, the next
     * dose time, supply warnings and a Take button.
     */
    private JPanel medicationRow(Medication m) {
        LocalDate today = LocalDate.now();
        int taken = m.getDosesTakenOn(today);
        LocalTime next = NotificationManager.nextDoseTime(m, today);
        LocalDateTime last = m.getLastTaken();

        JLabel name = new JLabel(m.getName() + "  -  " + m.getDosageText());
        Theme.styleLabel(name);
        name.setFont(Theme.BUTTON_FONT);

        String progress = taken + " of " + m.getFrequency()
            + " taken today";
        if (next == null) {
            progress += "  -  all done for today";
        }
        else if (next.isBefore(LocalTime.now())) {
            progress += "  -  due since " + TIME_FORMAT.format(next);
        }
        else {
            progress += "  -  next at " + TIME_FORMAT.format(next);
        }

        JLabel progressLabel = new JLabel(progress);
        Theme.styleHint(progressLabel);

        String status = "Last taken: " + (last == null
            ? "never" : TIME_FORMAT.format(last)
                + (last.toLocalDate().equals(today) ? "" : " ("
                    + last.toLocalDate().getMonthValue() + "/"
                    + last.toLocalDate().getDayOfMonth() + ")"))
            + "  -  " + m.getQuantity() + " left";

        JLabel statusLabel = new JLabel(status);
        Theme.styleHint(statusLabel);

        if (m.getQuantity() == 0) {
            statusLabel.setText("Out of supply - refill needed");
            statusLabel.setForeground(Theme.DANGER);
        }
        else if (m.isRunningLow(m.getQuantity())) {
            statusLabel.setText(status + "  -  running low");
            statusLabel.setForeground(Theme.ACCENT.darker());
        }

        JPanel text = new JPanel(new GridLayout(3, 1, 0, 2));
        text.setOpaque(false);
        text.add(name);
        text.add(progressLabel);
        text.add(statusLabel);

        JButton take = new JButton("Take");
        Theme.stylePrimaryButton(take);
        take.setEnabled(m.getQuantity() > 0);
        take.addActionListener(e -> takeDose(m));

        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(Theme.SURFACE);
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
            BorderFactory.createEmptyBorder(8, 4, 8, 4)));
        row.add(text, BorderLayout.CENTER);

        JPanel buttonHolder = new JPanel(new GridBagLayout());
        buttonHolder.setOpaque(false);
        buttonHolder.add(take);
        row.add(buttonHolder, BorderLayout.EAST);

        row.setMaximumSize(new Dimension(
            Integer.MAX_VALUE, row.getPreferredSize().height));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    /**
     * Takes a dose straight from the dashboard.
     */
    private void takeDose(Medication m) {
        try {
            DoseRecord record =
                patient.getTracker().takeDose(m.getName());

            JOptionPane.showMessageDialog(
                this,
                record.getDescription() + " at "
                    + TIME_FORMAT.format(record.getTakenAt()) + ".\n"
                    + m.getQuantity() + " dose(s) left.",
                "Dose Recorded",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Medication Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Connects buttons to their actions.
     */
    private void setupActions() {

        medicationButton.addActionListener(e -> {

            MedicationView medicationView =
                new MedicationView(
                    patient.getTracker(),
                    this
                );

            medicationView.setVisible(true);

            setVisible(false);
        });

        appointmentButton.addActionListener(e -> {

            if (appointmentView == null) {
                appointmentView = new AppointmentView(
                    patient.getAppointmentManager(),
                    this
                );
            }

            appointmentView.setVisible(true);
            setVisible(false);
        });

        exportButton.addActionListener(
            e -> patientController.exportCalendar(this));

        logoutButton.addActionListener(e -> {
            dispose();

            patientController.logout();
        });
    }

    /**
     * Refreshes the medication list whenever the dashboard is shown
     * again, so "taken today" and "next at" stay current.
     */
    @Override
    public void setVisible(boolean visible) {
        if (visible && medicationListPanel != null) {
            refreshMedications();
            calendarPanel.refresh();
        }

        super.setVisible(visible);
    }

    /**
     * Returns the calendar on the left side.
     */
    public CalendarPanel getCalendarPanel() {
        return calendarPanel;
    }

    /**
     * Returns the reminder system.
     */
    public NotificationManager getNotifications() {
        return notifications;
    }

    /**
     * Receives updates from a model.
     */
    @Override
    public void update(List<String> list) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> update(list));
            return;
        }

        welcomeLabel.setText(
            "Welcome, " + patient.getName() + "!"
        );
        refreshMedications();
    }

    /**
     * Releases model subscriptions, reminders and the appointment window.
     */
    @Override
    public void dispose() {
        notifications.stop();
        calendarPanel.detach();
        patient.getTracker().removeObserver(this);
        patient.getAppointmentManager().removeObserver(this);
        if (appointmentView != null) {
            appointmentView.dispose();
        }
        super.dispose();
    }
}
