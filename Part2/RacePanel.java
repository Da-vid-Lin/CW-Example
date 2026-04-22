import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.Timer;

/**
 * Race screen. Shows each typist's progress through the actual passage text,
 * with completed characters highlighted in their colour. Uses a Swing Timer
 * (200ms ticks) so the EDT stays responsive.
 *
 * Race mechanics applied here:
 *   - Autocorrect halves slide-back amount
 *   - Caffeine Mode: turns 1-10 accuracy +0.15, turns 11+ burnout risk x2
 *   - Energy Drink: first half of passage +0.10 acc, second half -0.10
 *   - Stenography keyboard: burnout risk x2
 *   - Touchscreen keyboard: mistype chance x1.20
 *   - Headphones: mistype chance x0.85
 *   - Wrist Support: burnout duration -1 (min 1)
 *
 * @author robel
 * @version 1.0
 */
public class RacePanel extends JPanel
{
    private final TypingRaceGUI parent;

    private RaceConfig config;
    private Typist[]   typists;
    private Timer      raceTimer;
    private long       startTime;
    private long[]     finishTimes;
    private int        finishCount;
    private int        turnCount;

    // Per-typist UI rows
    private JLabel[] passageLabels;
    private JLabel[] statsLabels;
    private JPanel[] laneBoxes;

    private static final double MISTYPE_BASE_CHANCE  = 0.3;
    private static final int    BASE_SLIDE_BACK      = 2;
    private static final int    BASE_BURNOUT_DURATION = 3;

    public RacePanel(TypingRaceGUI parent)
    {
        this.parent = parent;
        setBackground(new Color(240, 242, 248));
        setLayout(new BorderLayout(0, 0));
    }

    // -------------------------------------------------------------------------

    public void initRace(RaceConfig config)
    {
        this.config     = config;
        int n           = config.typistConfigs.size();
        typists         = new Typist[n];
        finishTimes     = new long[n];
        finishCount     = 0;
        turnCount       = 0;

        for (int i = 0; i < n; i++)
        {
            TypistConfig tc = config.typistConfigs.get(i);
            double acc      = tc.computeAccuracy(config.nightShift);
            typists[i]      = new Typist(tc.symbol, tc.name, acc, tc.color);
            finishTimes[i]  = -1;
        }

        buildUI();
    }

    public void startRace()
    {
        startTime  = System.currentTimeMillis();
        raceTimer  = new Timer(200, e -> tick());
        raceTimer.start();
    }

    // -------------------------------------------------------------------------

    private void buildUI()
    {
        removeAll();

        // Header bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 80, 160));
        header.setBorder(new EmptyBorder(9, 15, 9, 15));

        JLabel title = new JLabel("TYPING RACE");
        title.setFont(new Font("Monospaced", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        String mods = activeMods();
        if (!mods.isEmpty())
        {
            JLabel modLbl = new JLabel(mods);
            modLbl.setFont(new Font("Monospaced", Font.PLAIN, 11));
            modLbl.setForeground(new Color(180, 210, 255));
            header.add(modLbl, BorderLayout.EAST);
        }
        add(header, BorderLayout.NORTH);

        // Lane area
        int n = typists.length;
        passageLabels = new JLabel[n];
        statsLabels   = new JLabel[n];
        laneBoxes     = new JPanel[n];

        JPanel lanes = new JPanel(new GridLayout(n, 1, 0, 5));
        lanes.setBackground(new Color(240, 242, 248));
        lanes.setBorder(new EmptyBorder(10, 10, 10, 10));

        for (int i = 0; i < n; i++)
        {
            Typist t    = typists[i];
            JPanel lane = new JPanel(new BorderLayout(5, 3));
            lane.setBackground(Color.WHITE);
            lane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(t.getColor(), 2),
                new EmptyBorder(7, 12, 7, 12)));

            JLabel nameLbl = new JLabel(t.getSymbol() + "  " + t.getName());
            nameLbl.setFont(new Font("Monospaced", Font.BOLD, 13));
            nameLbl.setForeground(t.getColor().darker());
            lane.add(nameLbl, BorderLayout.NORTH);

            passageLabels[i] = new JLabel();
            passageLabels[i].setFont(new Font("Monospaced", Font.PLAIN, 13));
            lane.add(passageLabels[i], BorderLayout.CENTER);

            statsLabels[i] = new JLabel("0 WPM");
            statsLabels[i].setFont(new Font("Monospaced", Font.PLAIN, 11));
            statsLabels[i].setForeground(Color.GRAY);
            lane.add(statsLabels[i], BorderLayout.SOUTH);

            laneBoxes[i] = lane;
            lanes.add(lane);
        }
        add(lanes, BorderLayout.CENTER);

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER));
        legend.setBackground(new Color(225, 228, 238));
        JLabel legLbl = new JLabel("  Coloured text = completed   |   cursor = current position   |   [<] = just mistyped   |   [~] = burnt out  ");
        legLbl.setFont(new Font("Monospaced", Font.PLAIN, 11));
        legend.add(legLbl);
        add(legend, BorderLayout.SOUTH);

        updateDisplay(new boolean[typists.length]);
        revalidate();
        repaint();
    }

    // -------------------------------------------------------------------------

    private void tick()
    {
        turnCount++;
        boolean[] mistyped = new boolean[typists.length];

        for (int i = 0; i < typists.length; i++)
        {
            if (finishTimes[i] >= 0) continue; // already done
            mistyped[i] = advance(typists[i], config.typistConfigs.get(i));

            if (typists[i].getProgress() >= config.passage.length())
            {
                finishTimes[i] = System.currentTimeMillis();
                finishCount++;
            }
        }

        updateDisplay(mistyped);

        if (finishCount > 0)
        {
            raceTimer.stop();
            // Short pause so the user can see the final state before results screen
            new Timer(900, e -> parent.showResults(config, typists, finishTimes, startTime))
            {{setRepeats(false);}}.start();
        }
    }

    private boolean advance(Typist t, TypistConfig tc)
    {
        if (t.isBurntOut())
        {
            t.recoverFromBurnout();
            return false;
        }

        boolean mistyped = false;

        // Build effective accuracy for this turn
        double acc = t.getAccuracy();
        if (config.caffeineMode && turnCount <= 10) acc = Math.min(1.0, acc + 0.15);

        // Energy drink is position-based
        if (tc.energyDrink)
        {
            int half = config.passage.length() / 2;
            acc = t.getProgress() < half
                ? Math.min(1.0, acc + 0.10)
                : Math.max(0.0, acc - 0.10);
        }

        // Attempt to type
        if (Math.random() < acc) t.typeCharacter();

        // Mistype check
        double mistypeChance = (1.0 - acc) * MISTYPE_BASE_CHANCE;
        if (tc.headphones)                        mistypeChance *= 0.85;
        if (tc.keyboard.equals("Touchscreen"))    mistypeChance *= 1.20;
        if (tc.typingStyle.equals("Phone Thumbs")) mistypeChance *= 1.10;

        if (Math.random() < mistypeChance)
        {
            int slide = config.autocorrect ? Math.max(1, BASE_SLIDE_BACK / 2) : BASE_SLIDE_BACK;
            t.slideBack(slide);
            mistyped = true;
        }

        // Burnout check
        double burnoutRisk = 0.05 * acc * acc;
        if (tc.keyboard.equals("Stenography"))         burnoutRisk *= 2.0;
        if (config.caffeineMode && turnCount > 10)     burnoutRisk *= 2.0;

        if (Math.random() < burnoutRisk)
        {
            int duration = BASE_BURNOUT_DURATION;
            if (tc.wristSupport) duration = Math.max(1, duration - 1);
            t.burnOut(duration);
            t.setAccuracy(Math.max(0.0, t.getAccuracy() - 0.02));
        }

        return mistyped;
    }

    // -------------------------------------------------------------------------

    private void updateDisplay(boolean[] mistyped)
    {
        long   now     = System.currentTimeMillis();
        double elapsed = (now - startTime) / 1000.0;

        for (int i = 0; i < typists.length; i++)
        {
            Typist t        = typists[i];
            int    progress = Math.min(t.getProgress(), config.passage.length());
            String hexColor = toHex(t.getColor());

            String done = esc(config.passage.substring(0, progress));
            String rest = esc(config.passage.substring(progress));

            String html;
            if (t.isBurntOut())
            {
                html = String.format(
                    "<html><font color='%s'>%s</font>" +
                    "<b><font color='#cc5500'>[~]</font></b>" +
                    "<font color='#aaaaaa'>%s</font></html>",
                    hexColor, done, rest);
            }
            else if (mistyped[i])
            {
                html = String.format(
                    "<html><font color='%s'>%s</font>" +
                    "<b><font color='#cc2222'>[&lt;]</font></b>" +
                    "<font color='#aaaaaa'>%s</font></html>",
                    hexColor, done, rest);
            }
            else
            {
                html = String.format(
                    "<html><font color='%s'>%s</font>" +
                    "<b>|</b>" +
                    "<font color='#888888'>%s</font></html>",
                    hexColor, done, rest);
            }
            passageLabels[i].setText(html);

            // Status line
            if (finishTimes[i] >= 0)
            {
                double secs = (finishTimes[i] - startTime) / 1000.0;
                int wpm = secs > 0 ? (int)((progress / 5.0) / (secs / 60.0)) : 0;
                statsLabels[i].setText(String.format(
                    "FINISHED  —  %d WPM  |  Time: %.1fs  |  Burnouts: %d  |  Acc: %.2f",
                    wpm, secs, t.getBurnoutCount(), t.getAccuracy()));
                statsLabels[i].setForeground(t.getColor().darker());
            }
            else if (t.isBurntOut())
            {
                int wpm = elapsed > 0 ? (int)((progress / 5.0) / (elapsed / 60.0)) : 0;
                statsLabels[i].setText(String.format(
                    "BURNT OUT (%d turns remaining)  |  %d WPM  |  Acc: %.2f",
                    t.getBurnoutTurnsRemaining(), wpm, t.getAccuracy()));
                statsLabels[i].setForeground(new Color(180, 80, 30));
            }
            else
            {
                int wpm = elapsed > 0 ? (int)((progress / 5.0) / (elapsed / 60.0)) : 0;
                statsLabels[i].setText(String.format(
                    "%d WPM  |  %d / %d chars  |  Acc: %.2f",
                    wpm, progress, config.passage.length(), t.getAccuracy()));
                statsLabels[i].setForeground(Color.GRAY);
            }
        }
    }

    // -------------------------------------------------------------------------

    private String activeMods()
    {
        List<String> list = new ArrayList<>();
        if (config.autocorrect)  list.add("AUTOCORRECT");
        if (config.caffeineMode) list.add("CAFFEINE");
        if (config.nightShift)   list.add("NIGHT SHIFT");
        return String.join("   ", list);
    }

    private String esc(String s)
    {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String toHex(Color c)
    {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}
