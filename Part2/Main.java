import javax.swing.SwingUtilities;

/**
 * Entry point for the GUI typing race simulator.
 *
 * @author robel
 * @version 1.0
 */
public class Main
{
    public static void main(String[] args)
    {
        startRaceGUI();
    }

    public static void startRaceGUI()
    {
        SwingUtilities.invokeLater(() -> new TypingRaceGUI().setVisible(true));
    }
}
