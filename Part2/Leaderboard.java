import java.util.*;

/**
 * Tracks cumulative points and wins across multiple races.
 * Points awarded: 1st gets N points, 2nd gets N-1, etc. (N = number of finishers).
 *
 * @author robel
 * @version 1.0
 */
public class Leaderboard
{
    private Map<String, Integer> points = new LinkedHashMap<>();
    private Map<String, Integer> wins   = new LinkedHashMap<>();

    /**
     * Records the finishing order of a race and awards points.
     * finishOrder should be sorted by finish time, earliest first.
     * Typists who did not finish (DNF) should not be in the list.
     */
    public void recordResult(List<String> finishOrder)
    {
        int pts = finishOrder.size();
        for (String name : finishOrder)
        {
            points.merge(name, pts, Integer::sum);
            pts--;
        }
        if (!finishOrder.isEmpty())
        {
            wins.merge(finishOrder.get(0), 1, Integer::sum);
        }
    }

    public int getPoints(String name) { return points.getOrDefault(name, 0); }
    public int getWins(String name)   { return wins.getOrDefault(name, 0); }

    /** Returns all entries sorted by cumulative points, highest first. */
    public List<Map.Entry<String, Integer>> getRanking()
    {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(points.entrySet());
        entries.sort((a, b) -> b.getValue() - a.getValue());
        return entries;
    }
}
