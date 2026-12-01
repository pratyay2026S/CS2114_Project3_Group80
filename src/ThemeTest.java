
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import student.TestCase;

public class ThemeTest extends TestCase {

    /**
     * Tests the primary button style.
     */
    public void testPrimaryButton() {
        JButton button = new JButton("Save");
        Theme.stylePrimaryButton(button);

        assertEquals(Theme.PRIMARY, button.getBackground());
        assertEquals(Theme.BUTTON_FONT, button.getFont());
        assertTrue(button.isOpaque());
        assertFalse(button.isFocusPainted());
    }

    /**
     * Tests the secondary and danger button styles.
     */
    public void testOtherButtons() {
        JButton back = new JButton("Back");
        Theme.styleSecondaryButton(back);
        assertEquals(Theme.SURFACE, back.getBackground());
        assertEquals(Theme.PRIMARY_DARK, back.getForeground());

        JButton cancel = new JButton("Cancel");
        Theme.styleDangerButton(cancel);
        assertEquals(Theme.DANGER, cancel.getBackground());
    }

    /**
     * Tests that styling a button twice does not add a second
     * hover listener.
     */
    public void testStylingTwiceKeepsOneHoverListener() {
        JButton button = new JButton("Save");
        int before = button.getMouseListeners().length;

        Theme.stylePrimaryButton(button);
        Theme.stylePrimaryButton(button);

        assertEquals(before + 1, button.getMouseListeners().length);
    }

    /**
     * Tests the label styles.
     */
    public void testLabels() {
        JLabel title = new JLabel("CareSync");
        Theme.styleTitle(title);
        assertEquals(Theme.TITLE_FONT, title.getFont());
        assertEquals(Theme.PRIMARY_DARK, title.getForeground());

        JLabel hint = new JLabel("MM/DD/YYYY");
        Theme.styleHint(hint);
        assertEquals(Theme.SMALL_FONT, hint.getFont());
        assertEquals(Theme.TEXT_MUTED, hint.getForeground());
    }

    /**
     * Tests the field, list and panel styles.
     */
    public void testFieldListAndPanel() {
        JTextField field = new JTextField();
        Theme.styleTextField(field);
        assertEquals(Theme.BODY_FONT, field.getFont());
        assertEquals(Theme.SURFACE, field.getBackground());

        JList<String> list = new JList<String>();
        Theme.styleList(list);
        assertEquals(Theme.PRIMARY_LIGHT, list.getSelectionBackground());

        JPanel panel = new JPanel();
        Theme.stylePanel(panel);
        assertEquals(Theme.BACKGROUND, panel.getBackground());

        JPanel card = new JPanel();
        Theme.styleCard(card);
        assertEquals(Theme.SURFACE, card.getBackground());
    }
}
