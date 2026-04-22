import javax.swing.*;
import java.awt.*;

/**
 * Main application window. Uses CardLayout to switch between the three screens:
 * setup -> race -> results. A single Leaderboard instance persists across races.
 *
 * @author robel
 * @version 1.0
 */
public class TypingRaceGUI extends JFrame
{
    private CardLayout   cardLayout;
    private JPanel       mainPanel;
    private SetupPanel   setupPanel;
    private RacePanel    racePanel;
    private ResultsPanel resultsPanel;
    private Leaderboard  leaderboard;

    public TypingRaceGUI()
    {
        super("Typing Race Simulator");
        leaderboard = new Leaderboard();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 680);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout  = new CardLayout();
        mainPanel   = new JPanel(cardLayout);

        setupPanel   = new SetupPanel(this);
        racePanel    = new RacePanel(this);
        resultsPanel = new ResultsPanel(this);

        mainPanel.add(setupPanel,   "setup");
        mainPanel.add(racePanel,    "race");
        mainPanel.add(resultsPanel, "results");

        add(mainPanel);
        showSetup();
    }

    public void showSetup()
    {
        cardLayout.show(mainPanel, "setup");
    }

    /** Called by SetupPanel when the user clicks START RACE. */
    public void startRace(RaceConfig config)
    {
        racePanel.initRace(config);
        cardLayout.show(mainPanel, "race");
        racePanel.startRace();
    }

    /** Called by RacePanel when a typist crosses the finish line. */
    public void showResults(RaceConfig config, Typist[] typists, long[] finishTimes, long startTime)
    {
        resultsPanel.showResults(config, typists, finishTimes, startTime, leaderboard);
        cardLayout.show(mainPanel, "results");
    }

    public Leaderboard getLeaderboard() { return leaderboard; }
}
