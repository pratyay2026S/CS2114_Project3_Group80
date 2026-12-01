
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Shared look for every CareSync window: colors, fonts and the styling of
 * buttons, labels, fields and panels. Each view calls these static methods
 * on its own components, so nobody has to edit someone else's layout.
 *
 * Example:
 * <pre>
 *     Theme.styleFrame(this);
 *     Theme.styleTitle(titleLabel);
 *     Theme.stylePrimaryButton(saveButton);
 *     Theme.styleSecondaryButton(backButton);
 * </pre>
 */
public final class Theme {

    // ----- Colors -----

    /** Main brand color (teal), used for primary buttons and titles. */
    public static final Color PRIMARY = new Color(0x2A9D8F);

    /** Darker teal for hover and pressed states. */
    public static final Color PRIMARY_DARK = new Color(0x1F7A6F);

    /** Light teal for highlights and selected list rows. */
    public static final Color PRIMARY_LIGHT = new Color(0xD8F0EC);

    /** Warm accent for things that need attention (low supply, due doses). */
    public static final Color ACCENT = new Color(0xF4A261);

    /** Red for errors and destructive actions such as Cancel or Delete. */
    public static final Color DANGER = new Color(0xD64545);

    /** Window background. */
    public static final Color BACKGROUND = new Color(0xF5F8F8);

    /** Background of cards, lists and text fields. */
    public static final Color SURFACE = Color.WHITE;

    /** Main text color. */
    public static final Color TEXT = new Color(0x1F2D3D);

    /** Secondary text color for hints and captions. */
    public static final Color TEXT_MUTED = new Color(0x6B7C8F);

    /** Border color for fields, lists and secondary buttons. */
    public static final Color BORDER = new Color(0xCBD5DC);

    // ----- Fonts -----

    private static final String FAMILY = "SansSerif";

    /** Window titles, such as "CareSync Dashboard". */
    public static final Font TITLE_FONT = new Font(FAMILY, Font.BOLD, 24);

    /** Section headings. */
    public static final Font HEADING_FONT = new Font(FAMILY, Font.BOLD, 18);

    /** Normal text, labels and list rows. */
    public static final Font BODY_FONT = new Font(FAMILY, Font.PLAIN, 14);

    /** Small hint text under fields. */
    public static final Font SMALL_FONT = new Font(FAMILY, Font.PLAIN, 12);

    /** Text on buttons. */
    public static final Font BUTTON_FONT = new Font(FAMILY, Font.BOLD, 14);

    // ----- Spacing -----

    /** Standard gap between components, in pixels. */
    public static final int GAP = 10;

    /** Standard padding around the edge of a window, in pixels. */
    public static final int PADDING = 20;

    private Theme() {
        // Static helpers only
    }

    // ----- Windows and panels -----

    /**
     * Sets the background of a window's content area.
     */
    public static void styleFrame(JFrame frame) {
        frame.getContentPane().setBackground(BACKGROUND);
    }

    /**
     * Gives a panel the window background and standard padding.
     */
    public static void stylePanel(JPanel panel) {
        panel.setOpaque(true);
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(
            PADDING, PADDING, PADDING, PADDING));
    }

    /**
     * Makes a white card with a thin border, for grouping content
     * (for example the dashboard's calendar and medication panels).
     */
    public static void styleCard(JPanel panel) {
        panel.setOpaque(true);
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP)));
    }

    // ----- Text -----

    /**
     * Styles a window title.
     */
    public static void styleTitle(JLabel label) {
        label.setFont(TITLE_FONT);
        label.setForeground(PRIMARY_DARK);
    }

    /**
     * Styles a section heading.
     */
    public static void styleHeading(JLabel label) {
        label.setFont(HEADING_FONT);
        label.setForeground(TEXT);
    }

    /**
     * Styles a normal label.
     */
    public static void styleLabel(JLabel label) {
        label.setFont(BODY_FONT);
        label.setForeground(TEXT);
    }

    /**
     * Styles small grey hint text, such as "MM/DD/YYYY".
     */
    public static void styleHint(JLabel label) {
        label.setFont(SMALL_FONT);
        label.setForeground(TEXT_MUTED);
    }

    // ----- Inputs -----

    /**
     * Styles a text field or password field.
     */
    public static void styleTextField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setCaretColor(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    /**
     * Styles a list, including the color of the selected row.
     */
    public static void styleList(JList<?> list) {
        list.setFont(BODY_FONT);
        list.setForeground(TEXT);
        list.setBackground(SURFACE);
        list.setSelectionBackground(PRIMARY_LIGHT);
        list.setSelectionForeground(TEXT);
        list.setFixedCellHeight(28);
    }

    // ----- Buttons -----

    /**
     * Filled teal button for the main action on a screen
     * (Login, Save, Take Next Dose).
     */
    public static void stylePrimaryButton(JButton button) {
        styleButton(button, PRIMARY, PRIMARY_DARK, Color.WHITE, null);
    }

    /**
     * White button with a border for secondary actions (Back, Register).
     */
    public static void styleSecondaryButton(JButton button) {
        styleButton(button, SURFACE, PRIMARY_LIGHT, PRIMARY_DARK,
            BorderFactory.createLineBorder(PRIMARY, 1, true));
    }

    /**
     * Red button for destructive actions (Cancel Appointment, Delete).
     */
    public static void styleDangerButton(JButton button) {
        styleButton(button, DANGER, DANGER.darker(), Color.WHITE, null);
    }

    /**
     * Shared button setup. Making the button opaque and turning off the
     * default border is what lets the color show on macOS.
     */
    private static void styleButton(JButton button, Color normal,
        Color hover, Color text, Border outline) {

        button.setFont(BUTTON_FONT);
        button.setForeground(text);
        button.setBackground(normal);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Border padding = BorderFactory.createEmptyBorder(8, 16, 8, 16);
        if (outline == null) {
            button.setBorderPainted(false);
            button.setBorder(padding);
        }
        else {
            button.setBorderPainted(true);
            button.setBorder(
                BorderFactory.createCompoundBorder(outline, padding));
        }

        // Swap any hover listener from an earlier call so styling
        // the same button twice does not stack listeners.
        for (java.awt.event.MouseListener l : button.getMouseListeners()) {
            if (l instanceof HoverListener) {
                button.removeMouseListener(l);
            }
        }
        button.addMouseListener(new HoverListener(button, normal, hover));
    }

    /**
     * Changes a button's color while the mouse is over it.
     */
    private static class HoverListener extends MouseAdapter {
        private final JButton button;
        private final Color normal;
        private final Color hover;

        HoverListener(JButton button, Color normal, Color hover) {
            this.button = button;
            this.normal = normal;
            this.hover = hover;
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            if (button.isEnabled()) {
                button.setBackground(hover);
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            button.setBackground(normal);
        }
    }
}
