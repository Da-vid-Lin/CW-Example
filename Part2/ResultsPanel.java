import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Results screen. Shows per-typist stats (WPM, time, burnouts, accuracy) and the
 * cumulative leaderboard. Winner gets a +0.02 accuracy boost for the next race.
 *
 * @author robel
 * @version 1.0
 */
public class ResultsPanel extends JPanel
{
    private final TypingRaceGUI parent;

    public ResultsPanel(TypingRaceGUI parent)
    {
        this.parent = parent;
        setBackground(Color.WHITE);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 10, 15));
    }

    // -------------------------------------------------------------------------

    public void showResults(RaceConfig config, Typist[] typists,
                            long[] finishTimes, long startTime, Leaderboard leaderboard)
    {
        removeAll();

        // Sort typists by finish time (DNF goes to the end)
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < typists.length; i++) order.add(i);
        order.sort((a, b) -> {
            if (finishTimes[a] < 0 && finishTimes[b] < 0) return 0;
            if (finishTimes[a] < 0) return 1;
            if (finishTimes[b] < 0) return -1;
            return Long.compare(finishTimes[a], finishTimes[b]);
        });

        // Award leaderboard points (finishers only)
        List<String> finishOrder = new ArrayList<>();
        for (int idx : order)
            if (finishTimes[idx] >= 0) finishOrder.add(typists[idx].getName());
        leaderboard.recordResult(finishOrder);

        // Winner accuracy boost
        int winnerId = order.get(0);
        if (finishTimes[winnerId] >= 0)
            typists[winnerId].setAccuracy(typists[winnerId].getAccuracy() + 0.02);

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        header.setBackground(Color.WHITE);
        JLabel title = new JLabel("RACE RESULTS");
        title.setFont(new Font("Monospaced", Font.BOLD, 20));
        title.setForeground(new Color(30, 80, 160));
        header.add(title);

        if (finishTimes[winnerId] >= 0)
        {
            JLabel winner = new JLabel("   Winner: " + typists[winnerId].getName() + "!");
            winner.setFont(new Font("Monospaced", Font.BOLD, 16));
            winner.setForeground(typists[winnerId].getColor().darker());
            header.add(winner);
        }
        add(header, BorderLayout.NORTH);

        // Middle: stats + leaderboard side by side
        JPanel middle = new JPanel(new GridLayout(1, 2, 15, 0));
        middle.setBackground(Color.WHITE);
        middle.add(buildStatsPanel(config, typists, finishTimes, startTime, order));
        middle.add(buildLeaderboardPanel(leaderboard, typists));
        add(middle, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        btnRow.setBackground(Color.WHITE);
        btnRow.add(makeButton("RACE AGAIN",  new Color(30, 80, 160),  e -> parent.startRace(config)));
        btnRow.add(makeButton("NEW SETUP",   new Color(90, 90, 90),   e -> parent.showSetup()));
        add(btnRow, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    // -------------------------------------------------------------------------

    private JPanel buildStatsPanel(RaceConfig config, Typist[] typists,
                                   long[] finishTimes, long startTime, List<Integer> order)
    {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(titledBorder("PER-TYPIST STATS"));

        String[] positions = {"1st","2nd","3rd","4th","5th","6th"};

        for (int rank = 0; rank < order.size(); rank++)
        {
            int    idx = order.get(rank);
            Typist t   = typists[idx];
            String pos = rank < positions.length ? positions[rank] : (rank + 1) + "th";

            JPanel row = new JPanel(new BorderLayout(5, 2));
            row.setBackground(Color.WHITE);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, t.getColor()),
                new EmptyBorder(5, 10, 5, 5)));

            JLabel nameLbl = new JLabel(pos + "   " + t.getSymbol() + " " + t.getName());
            nameLbl.setFont(new Font("Monospaced", Font.BOLD, 13));
            nameLbl.setForeground(t.getColor().darker());
            row.add(nameLbl, BorderLayout.NORTH);

            String stats;
            if (finishTimes[idx] >= 0)
            {
                double secs = (finishTimes[idx] - startTime) / 1000.0;
                int    wpm  = (int)((config.passage.length() / 5.0) / (secs / 60.0));
                stats = String.format("WPM: %d  |  Time: %.1fs  |  Burnouts: %d  |  Final acc: %.2f",
                    wpm, secs, t.getBurnoutCount(), t.getAccuracy());
            }
            else
            {
                stats = String.format("DNF  |  Progress: %d/%d  |  Burnouts: %d  |  Acc: %.2f",
                    t.getProgress(), config.passage.length(), t.getBurnoutCount(), t.getAccuracy());
            }

            JLabel statsLbl = new JLabel(stats);
            statsLbl.setFont(new Font("Monospaced", Font.PLAIN, 11));
            row.add(statsLbl, BorderLayout.CENTER);

            panel.add(row);
            panel.add(Box.createVerticalStrut(5));
        }

        return panel;
    }

    private JPanel buildLeaderboardPanel(Leaderboard leaderboard, Typist[] typists)
    {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(titledBorder("LEADERBOARD  (cumulative points)"));

        // Color lookup by name
        Map<String, Color> colorMap = new HashMap<>();
        for (Typist t : typists) colorMap.put(t.getName(), t.getColor());

        List<Map.Entry<String, Integer>> ranking = leaderboard.getRanking();

        String[] medals = {"1st","2nd","3rd","4th","5th","6th"};

        for (int i = 0; i < ranking.size(); i++)
        {
            Map.Entry<String, Integer> entry = ranking.get(i);
            String medal = i < medals.length ? medals[i] : (i + 1) + "th";

            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
            row.setBackground(i == 0 ? new Color(255, 248, 215) : Color.WHITE);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

            JLabel nameLbl = new JLabel(medal + "  " + entry.getKey());
            nameLbl.setFont(new Font("Monospaced", Font.BOLD, 13));
            nameLbl.setForeground(colorMap.getOrDefault(entry.getKey(), Color.DARK_GRAY).darker());

            JLabel ptsLbl = new JLabel(
                entry.getValue() + " pts  |  Wins: " + leaderboard.getWins(entry.getKey()));
            ptsLbl.setFont(new Font("Monospaced", Font.PLAIN, 11));

            row.add(nameLbl);
            row.add(ptsLbl);
            panel.add(row);
        }

        return panel;
    }

    // -------------------------------------------------------------------------

    private JButton makeButton(String text, Color bg, java.awt.event.ActionListener listener)
    {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(160, 40));
        btn.addActionListener(listener);
        return btn;
    }

    private TitledBorder titledBorder(String title)
    {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), title,
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Monospaced", Font.BOLD, 11), new Color(80, 80, 80));
    }
}
