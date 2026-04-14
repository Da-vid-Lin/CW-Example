import java.util.concurrent.TimeUnit;
import java.lang.Math;

/**
 * A typing race simulation. Three typists race to complete a passage of text,
 * advancing character by character — or sliding backwards when they mistype.
 *
 * Originally written by Ty Posaurus, who left this project to "focus on his
 * two-finger technique". He assured us the code was "basically done".
 * We have found evidence to the contrary.
 *
 * @author TyPosaurus (bugs), robel (fixes)
 * @version 1.0
 */
public class TypingRace
{
    private int passageLength;   // Total characters in the passage to type
    private Typist seat1Typist;
    private Typist seat2Typist;
    private Typist seat3Typist;

    // Accuracy thresholds for mistype and burnout events
    private static final double MISTYPE_BASE_CHANCE = 0.3;
    private static final int    SLIDE_BACK_AMOUNT   = 2;
    private static final int    BURNOUT_DURATION    = 3;

    /**
     * Constructor for objects of class TypingRace.
     * Sets up the race with a passage of the given length.
     * Initially there are no typists seated.
     *
     * @param passageLength the number of characters in the passage to type
     */
    public TypingRace(int passageLength)
    {
        this.passageLength = passageLength;
        seat1Typist = null;
        seat2Typist = null;
        seat3Typist = null;
    }

    /**
     * Seats a typist at the given seat number (1, 2, or 3).
     *
     * @param theTypist  the typist to seat
     * @param seatNumber the seat to place them in (1-3)
     */
    public void addTypist(Typist theTypist, int seatNumber)
    {
        if (seatNumber == 1)
        {
            seat1Typist = theTypist;
        }
        else if (seatNumber == 2)
        {
            seat2Typist = theTypist;
        }
        else if (seatNumber == 3)
        {
            seat3Typist = theTypist;
        }
        else
        {
            System.out.println("Cannot seat typist at seat " + seatNumber + " -- there is no such seat.");
        }
    }

    /**
     * Starts the typing race.
     * All typists are reset to the beginning, then the simulation runs
     * turn by turn until one typist completes the full passage.
     * The winner's name is announced at the end.
     */
    public void startRace()
    {
        boolean finished = false;

        // Bug fix: seat3Typist.resetToStart() was missing entirely.
        // Also added null checks so the race works with fewer than 3 typists.
        if (seat1Typist != null) seat1Typist.resetToStart();
        if (seat2Typist != null) seat2Typist.resetToStart();
        if (seat3Typist != null) seat3Typist.resetToStart();

        while (!finished)
        {
            // Advance each typist; capture whether they mistyped this turn for display
            boolean s1Mistyped = advanceTypist(seat1Typist);
            boolean s2Mistyped = advanceTypist(seat2Typist);
            boolean s3Mistyped = advanceTypist(seat3Typist);

            printRace(s1Mistyped, s2Mistyped, s3Mistyped);

            if (raceFinishedBy(seat1Typist) || raceFinishedBy(seat2Typist) || raceFinishedBy(seat3Typist))
            {
                finished = true;
            }

            try {
                TimeUnit.MILLISECONDS.sleep(200);
            } catch (Exception e) {}
        }

        // Find and announce the winner, then boost their accuracy slightly
        Typist winner = null;
        if (raceFinishedBy(seat1Typist))      winner = seat1Typist;
        else if (raceFinishedBy(seat2Typist)) winner = seat2Typist;
        else if (raceFinishedBy(seat3Typist)) winner = seat3Typist;

        if (winner != null)
        {
            double oldAccuracy = winner.getAccuracy();
            winner.setAccuracy(oldAccuracy + 0.02);
            System.out.println();
            System.out.println("  And the winner is... " + winner.getName() + "!");
            System.out.printf("  Final accuracy: %.2f (improved from %.2f)%n",
                winner.getAccuracy(), oldAccuracy);
        }
    }

    /**
     * Simulates one turn for a typist.
     * Returns true if the typist mistyped this turn (used to show [<] in the display).
     *
     * @param theTypist the typist to advance
     * @return true if the typist slid back due to a mistype
     */
    private boolean advanceTypist(Typist theTypist)
    {
        if (theTypist == null) return false;

        if (theTypist.isBurntOut())
        {
            theTypist.recoverFromBurnout();
            return false;
        }

        boolean mistyped = false;

        if (Math.random() < theTypist.getAccuracy())
        {
            theTypist.typeCharacter();
        }

        // Bug fix: was accuracy * MISTYPE_BASE_CHANCE, meaning better typists mistyped MORE.
        // Fixed to (1 - accuracy) so lower accuracy = higher mistype chance.
        if (Math.random() < (1.0 - theTypist.getAccuracy()) * MISTYPE_BASE_CHANCE)
        {
            theTypist.slideBack(SLIDE_BACK_AMOUNT);
            mistyped = true;
        }

        // Burnout check - pushing too hard increases risk (scales with accuracy squared)
        if (Math.random() < 0.05 * theTypist.getAccuracy() * theTypist.getAccuracy())
        {
            theTypist.burnOut(BURNOUT_DURATION);
            theTypist.setAccuracy(theTypist.getAccuracy() - 0.02); // burnout takes a toll
        }

        return mistyped;
    }

    /**
     * Returns true if the given typist has completed the full passage.
     *
     * @param theTypist the typist to check
     * @return true if their progress has reached or passed the passage length
     */
    private boolean raceFinishedBy(Typist theTypist)
    {
        if (theTypist == null) return false;
        // Bug fix: was == passageLength. Progress can overshoot, so == could
        // miss the finish entirely and loop forever. Changed to >=.
        return theTypist.getProgress() >= passageLength;
    }

    /**
     * Prints the current state of the race to the terminal.
     *
     * @param s1Mistyped true if seat1 typist mistyped this turn
     * @param s2Mistyped true if seat2 typist mistyped this turn
     * @param s3Mistyped true if seat3 typist mistyped this turn
     */
    private void printRace(boolean s1Mistyped, boolean s2Mistyped, boolean s3Mistyped)
    {
        System.out.print(''); // Clear terminal

        System.out.println("  TYPING RACE -- passage length: " + passageLength + " chars");
        multiplePrint('=', passageLength + 3);
        System.out.println();

        printSeat(seat1Typist, s1Mistyped);
        System.out.println();

        printSeat(seat2Typist, s2Mistyped);
        System.out.println();

        printSeat(seat3Typist, s3Mistyped);
        System.out.println();

        multiplePrint('=', passageLength + 3);
        System.out.println();
        System.out.println("  [~] = burnt out    [<] = just mistyped");
    }

    /**
     * Prints a single typist's lane.
     * Shows [~] after the symbol when burnt out, [<] when they just mistyped.
     *
     * @param theTypist   the typist whose lane to print
     * @param justMistyped true if this typist mistyped on the current turn
     */
    private void printSeat(Typist theTypist, boolean justMistyped)
    {
        if (theTypist == null) return;

        // Cap spacesBefore so a finishing typist doesn't overflow the lane
        int spacesBefore = Math.min(theTypist.getProgress(), passageLength);
        int spacesAfter  = passageLength - spacesBefore;

        System.out.print('|');
        multiplePrint(' ', spacesBefore);

        System.out.print(theTypist.getSymbol());

        if (theTypist.isBurntOut())
        {
            System.out.print('[');
            System.out.print('~');
            System.out.print(']');
            spacesAfter -= 3;
        }
        else if (justMistyped)
        {
            System.out.print('[');
            System.out.print('<');
            System.out.print(']');
            spacesAfter -= 3;
        }

        multiplePrint(' ', Math.max(0, spacesAfter));
        System.out.print('|');
        System.out.print(' ');

        if (theTypist.isBurntOut())
        {
            System.out.print(theTypist.getName()
                + " (Accuracy: " + theTypist.getAccuracy() + ")"
                + " BURNT OUT (" + theTypist.getBurnoutTurnsRemaining() + " turns)");
        }
        else if (justMistyped)
        {
            System.out.print(theTypist.getName()
                + " (Accuracy: " + theTypist.getAccuracy() + ")"
                + " <- just mistyped");
        }
        else
        {
            System.out.print(theTypist.getName()
                + " (Accuracy: " + theTypist.getAccuracy() + ")");
        }
    }

    /**
     * Prints a character a given number of times.
     *
     * @param aChar the character to print
     * @param times how many times to print it
     */
    private void multiplePrint(char aChar, int times)
    {
        int i = 0;
        while (i < times)
        {
            System.out.print(aChar);
            i = i + 1;
        }
    }
}
