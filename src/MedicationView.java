
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class MedicationView extends JFrame implements Observer {

    /** Units offered in the medication form. Others can be typed in. */
    public static final String[] UNITS = {
        "mg", "mcg", "g", "mL", "IU", "tablet", "capsule", "puff", "drop"
    };

    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private MedicationTracker tracker;
    private MedicationController controller;
    private DashboardView dashboard;

    private DefaultListModel<String> listModel;
    private JList<String> medicationList;

    private JButton addButton;
    private JButton updateButton;
    private JButton removeButton;
    private JButton takeDoseButton;
    private JButton historyButton;
    private JButton backButton;

    /**
     * Creates the medication management window.
     */
    public MedicationView(
        MedicationTracker tracker,
        DashboardView dashboard
    ) {
        if (tracker == null || dashboard == null) {
            throw new IllegalArgumentException(
                "Tracker and dashboard cannot be null."
            );
        }

        this.tracker = tracker;
        this.dashboard = dashboard;

        setTitle("CareSync - Medications");
        setSize(720, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        Theme.styleFrame(this);

        initializeComponents();

        controller = new MedicationController(tracker, this);

        setupActions();

        // Load the model's current medication information.
        tracker.notifyObservers();
    }

    /**
     * Creates the medication screen components.
     */
    private void initializeComponents() {
        setLayout(new BorderLayout(15, 15));

        JLabel title = new JLabel(
            "Medication Management",
            SwingConstants.CENTER
        );
        Theme.styleTitle(title);
        title.setBorder(
            BorderFactory.createEmptyBorder(20, 10, 0, 10)
        );

        JLabel hint = new JLabel(
            "Select a medication, then click Take Selected Dose.",
            SwingConstants.CENTER
        );
        Theme.styleHint(hint);

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(hint, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        listModel = new DefaultListModel<String>();
        medicationList = new JList<String>(listModel);
        Theme.styleList(medicationList);
        medicationList.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane =
            new JScrollPane(medicationList);

        scrollPane.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 0, 20),
                BorderFactory.createTitledBorder(
                    "Your Medications"
                )
            )
        );
        scrollPane.setOpaque(false);

        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
            new GridLayout(0, 3, 10, 10)
        );
        buttonPanel.setOpaque(false);

        buttonPanel.setBorder(
            BorderFactory.createEmptyBorder(5, 20, 20, 20)
        );

        addButton = new JButton("Add Medication");
        updateButton = new JButton("Update Medication");
        removeButton = new JButton("Remove Medication");
        takeDoseButton = new JButton("Take Selected Dose");
        historyButton = new JButton("Dose History");
        backButton = new JButton("Back to Dashboard");

        Theme.stylePrimaryButton(takeDoseButton);
        Theme.styleSecondaryButton(addButton);
        Theme.styleSecondaryButton(updateButton);
        Theme.styleDangerButton(removeButton);
        Theme.styleSecondaryButton(historyButton);
        Theme.styleSecondaryButton(backButton);

        buttonPanel.add(takeDoseButton);
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(backButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Connects GUI buttons to controller actions.
     */
    private void setupActions() {

        addButton.addActionListener(e -> addMedication());

        updateButton.addActionListener(e -> updateMedication());

        removeButton.addActionListener(e -> removeMedication());

        takeDoseButton.addActionListener(e -> takeDose());

        historyButton.addActionListener(e -> showHistory());

        backButton.addActionListener(e -> goBack());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                goBack();
            }
        });
    }

    /**
     * Opens a form for adding a medication.
     */
    private void addMedication() {
        showMedicationForm(null);
    }

    /**
     * Opens a form to edit the selected medication.
     */
    private void updateMedication() {
        Medication selected = getSelectedMedication();
        if (selected == null) {
            showError("Please select a medication to update.");
            return;
        }
        showMedicationForm(selected);
    }

    /**
     * Returns the medication selected in the list, or null.
     */
    public Medication getSelectedMedication() {
        int index = medicationList.getSelectedIndex();
        List<Medication> medications = tracker.getMedications();

        if (index < 0 || index >= medications.size()) {
            return null;
        }

        return medications.get(index);
    }

    /**
     * Selects a medication in the list by position.
     */
    public void selectMedication(int index) {
        medicationList.setSelectedIndex(index);
    }

    /**
     * Adds a medication or edits the selected medication's details.
     */
    private void showMedicationForm(Medication selected) {

        JTextField nameField = new JTextField();
        JTextField dosageField = new JTextField();
        JComboBox<String> unitBox = new JComboBox<String>(UNITS);
        unitBox.setEditable(true);
        JTextField frequencyField = new JTextField();
        JTextField quantityField = new JTextField();

        if (selected != null) {
            nameField.setText(selected.getName());
            nameField.setEditable(false);
            dosageField.setText(String.valueOf(selected.getDosage()));
            unitBox.setSelectedItem(selected.getUnit());
            frequencyField.setText(String.valueOf(selected.getFrequency()));
            quantityField.setText(String.valueOf(selected.getQuantity()));
        }

        JPanel panel = new JPanel(
            new GridLayout(5, 2, 10, 10)
        );

        panel.add(new JLabel("Medication Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Dosage (per dose):"));
        panel.add(dosageField);

        panel.add(new JLabel("Unit:"));
        panel.add(unitBox);

        panel.add(new JLabel("Doses Per Day:"));
        panel.add(frequencyField);

        panel.add(new JLabel("Quantity (doses left):"));
        panel.add(quantityField);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            selected == null ? "Add Medication" : "Update Medication",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String name = nameField.getText().trim();

            int dosage = Integer.parseInt(
                dosageField.getText().trim()
            );

            Object unitChoice = unitBox.getSelectedItem();
            String unit = unitChoice == null
                ? "" : unitChoice.toString().trim();

            int frequency = Integer.parseInt(
                frequencyField.getText().trim()
            );

            int quantity = Integer.parseInt(
                quantityField.getText().trim()
            );

            Medication medication = new Medication(
                name,
                dosage,
                unit,
                frequency,
                quantity
            );

            if (selected == null) {
                controller.addMedication(medication);
            }
            else {
                controller.updateMedication(medication);
            }

        }
        catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Dosage, frequency, and quantity "
                    + "must be valid whole numbers.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
        }
        catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Invalid Medication",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Removes the selected medication.
     */
    private void removeMedication() {

        Medication selected = getSelectedMedication();

        if (selected == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a medication to remove.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String name = selected.getName();

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Remove " + name + "?",
            "Confirm Removal",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            controller.removeMedication(name);
        }
    }

    /**
     * Takes a dose of the medication selected in the list and shows
     * exactly what was taken.
     */
    private void takeDose() {

        if (tracker.getMedications().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "No medications have been added.",
                "No Medications",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Medication selected = getSelectedMedication();

        if (selected == null) {
            showError("Please select the medication you are taking.");
            return;
        }

        int index = medicationList.getSelectedIndex();
        DoseRecord record = controller.takeDose(selected.getName());

        if (record == null) {
            return;
        }

        // Keep the same medication selected after the list refreshes
        medicationList.setSelectedIndex(index);

        String message = record.getDescription() + " at "
            + TIME_FORMAT.format(record.getTakenAt()) + ".\n"
            + selected.getQuantity() + " dose(s) left.";

        if (selected.getQuantity() == 0) {
            message += "\nYou are out of " + selected.getName()
                + ". Time to refill.";
        }
        else if (selected.isRunningLow(selected.getQuantity())) {
            message += "\nSupply is running low. Consider a refill.";
        }

        JOptionPane.showMessageDialog(
            this,
            message,
            "Dose Recorded",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Shows every dose taken, newest first.
     */
    private void showHistory() {
        List<DoseRecord> history = tracker.getDoseHistory();

        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "No doses have been taken yet.",
                "Dose History",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        DefaultListModel<String> model = new DefaultListModel<String>();
        for (int i = history.size() - 1; i >= 0; i--) {
            model.addElement(history.get(i).toString());
        }

        JList<String> list = new JList<String>(model);
        Theme.styleList(list);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(420, 260));

        JOptionPane.showMessageDialog(
            this,
            scroll,
            "Dose History",
            JOptionPane.PLAIN_MESSAGE
        );
    }

    /**
     * Returns to the patient dashboard.
     */
    private void goBack() {
        dispose();
        dashboard.setVisible(true);
    }

    /**
     * Releases the model subscription when the window is disposed.
     */
    @Override
    public void dispose() {
        tracker.removeObserver(this);
        super.dispose();
    }

    /**
     * Receives model updates and refreshes the list.
     */
    @Override
    public void update(List<String> medications) {

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(
                () -> update(medications)
            );
            return;
        }

        listModel.clear();

        for (String medication : medications) {
            listModel.addElement(medication);
        }
    }

    /**
     * Displays a medication error.
     */
    public void showError() {
        showError("Unable to complete the medication action.");
    }

    /**
     * Displays the reason a medication action failed.
     */
    public void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "Medication Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
