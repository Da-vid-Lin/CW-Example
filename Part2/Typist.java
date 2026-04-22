import java.awt.Color;

/**
 * Represents a single competitor in the typing race.
 * Extended from Part1 to include colour for GUI display and per-race burnout tracking.
 *
 * @author robel
 * @version 2.0
 */
public class Typist
{
    private String name;
    private char symbol;
    private int progress;
    private boolean burntOut;
    private int burnoutTurnsRemaining;
    private double accuracy;
    private Color color;
    private int burnoutCount; // how many times burnt out this race

    public Typist(char typistSymbol, String typistName, double typistAccuracy, Color typistColor)
    {
        symbol = typistSymbol;
        name = typistName;
        color = typistColor;
        progress = 0;
        burntOut = false;
        burnoutTurnsRemaining = 0;
        burnoutCount = 0;
        setAccuracy(typistAccuracy);
    }

    public void burnOut(int turns)
    {
        burntOut = true;
        burnoutTurnsRemaining = turns;
        burnoutCount++;
    }

    public void recoverFromBurnout()
    {
        if (burntOut)
        {
            burnoutTurnsRemaining--;
            if (burnoutTurnsRemaining == 0)
            {
                burntOut = false;
            }
        }
    }

    public void typeCharacter()   { progress++; }

    public void slideBack(int amount)
    {
        progress -= amount;
        if (progress < 0) progress = 0;
    }

    public void setAccuracy(double newAccuracy)
    {
        if (newAccuracy < 0.0)      accuracy = 0.0;
        else if (newAccuracy > 1.0) accuracy = 1.0;
        else                        accuracy = newAccuracy;
    }

    public void setSymbol(char newSymbol) { symbol = newSymbol; }

    public void resetToStart()
    {
        progress = 0;
        burntOut = false;
        burnoutTurnsRemaining = 0;
        burnoutCount = 0;
    }

    public double getAccuracy()            { return accuracy; }
    public int    getProgress()            { return progress; }
    public String getName()                { return name; }
    public char   getSymbol()              { return symbol; }
    public int    getBurnoutTurnsRemaining() { return burnoutTurnsRemaining; }
    public boolean isBurntOut()            { return burntOut; }
    public Color  getColor()               { return color; }
    public int    getBurnoutCount()        { return burnoutCount; }
}
