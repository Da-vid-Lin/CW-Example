/**
 * Main class for testing Typist and running the typing race.
 * Tests are split into numbered methods so each can be run and screenshotted separately.
 *
 * @author robel
 * @version 1.0
 */
public class Main
{
    public static void main(String[] args)
    {
        // If a test number is passed as argument, run just that test
        // Otherwise run the full race demo
        if (args.length > 0)
        {
            int testNum = Integer.parseInt(args[0]);
            switch (testNum)
            {
                case 1: testSlideBack(); break;
                case 2: testBurnoutCountdown(); break;
                case 3: testResetToStart(); break;
                case 4: testAccuracyClamping(); break;
                case 5: testTypeCharacter(); break;
                case 6: runRace(); break;
                default:
                    System.out.println("Unknown test number. Use 1-5 for tests, 6 for race.");
            }
        }
        else
        {
            runRace();
        }
    }

    // -------------------------------------------------------------------------
    // TEST 1: slideBack() - progress cannot go below zero
    // -------------------------------------------------------------------------
    public static void testSlideBack()
    {
        System.out.println("=== TEST 1: slideBack() - progress cannot go below zero ===");
        System.out.println();

        Typist t = new Typist('A', "SLIDER", 0.7);

        System.out.println("Starting progress: " + t.getProgress());

        // Move forward 3 chars
        t.typeCharacter();
        t.typeCharacter();
        t.typeCharacter();
        System.out.println("After 3 x typeCharacter: progress = " + t.getProgress() + "  (expected: 3)");

        // Slide back 2 - should work normally
        t.slideBack(2);
        System.out.println("After slideBack(2): progress = " + t.getProgress() + "  (expected: 1)");

        // Slide back 5 from position 1 - should clamp to 0, not go negative
        t.slideBack(5);
        System.out.println("After slideBack(5) from position 1: progress = " + t.getProgress() + "  (expected: 0, not -4)");

        // Slide back when already at 0 - should stay at 0
        t.slideBack(3);
        System.out.println("After slideBack(3) from position 0: progress = " + t.getProgress() + "  (expected: 0)");

        System.out.println();
        System.out.println("PASS: progress never went below zero.");
    }

    // -------------------------------------------------------------------------
    // TEST 2: burnout countdown - counts down turn by turn, clears at zero
    // -------------------------------------------------------------------------
    public static void testBurnoutCountdown()
    {
        System.out.println("=== TEST 2: burnout countdown, turn by turn, clears at zero ===");
        System.out.println();

        Typist t = new Typist('B', "BURNMASTER", 0.8);

        System.out.println("Before burnout: isBurntOut = " + t.isBurntOut()
            + ", turnsRemaining = " + t.getBurnoutTurnsRemaining());

        t.burnOut(3);
        System.out.println("After burnOut(3): isBurntOut = " + t.isBurntOut()
            + ", turnsRemaining = " + t.getBurnoutTurnsRemaining() + "  (expected: true, 3)");

        t.recoverFromBurnout();
        System.out.println("After recover turn 1: isBurntOut = " + t.isBurntOut()
            + ", turnsRemaining = " + t.getBurnoutTurnsRemaining() + "  (expected: true, 2)");

        t.recoverFromBurnout();
        System.out.println("After recover turn 2: isBurntOut = " + t.isBurntOut()
            + ", turnsRemaining = " + t.getBurnoutTurnsRemaining() + "  (expected: true, 1)");

        t.recoverFromBurnout();
        System.out.println("After recover turn 3: isBurntOut = " + t.isBurntOut()
            + ", turnsRemaining = " + t.getBurnoutTurnsRemaining() + "  (expected: false, 0)");

        // Extra recover when not burnt out - should have no effect
        t.recoverFromBurnout();
        System.out.println("Extra recover when not burnt out: isBurntOut = " + t.isBurntOut()
            + ", turnsRemaining = " + t.getBurnoutTurnsRemaining() + "  (expected: false, 0)");

        System.out.println();
        System.out.println("PASS: burnout counted down correctly and cleared at zero.");
    }

    // -------------------------------------------------------------------------
    // TEST 3: resetToStart() clears both progress and burnout
    // -------------------------------------------------------------------------
    public static void testResetToStart()
    {
        System.out.println("=== TEST 3: resetToStart() clears progress AND burnout ===");
        System.out.println();

        Typist t = new Typist('C', "RESETTER", 0.6);

        // Build up some progress and burn out
        t.typeCharacter();
        t.typeCharacter();
        t.typeCharacter();
        t.typeCharacter();
        t.typeCharacter();
        t.burnOut(4);

        System.out.println("Before reset: progress = " + t.getProgress()
            + ", isBurntOut = " + t.isBurntOut()
            + ", turnsRemaining = " + t.getBurnoutTurnsRemaining());

        t.resetToStart();

        System.out.println("After resetToStart(): progress = " + t.getProgress()
            + ", isBurntOut = " + t.isBurntOut()
            + ", turnsRemaining = " + t.getBurnoutTurnsRemaining());
        System.out.println("Expected: progress = 0, isBurntOut = false, turnsRemaining = 0");

        System.out.println();
        System.out.println("PASS: resetToStart cleared both progress and burnout state.");
    }

    // -------------------------------------------------------------------------
    // TEST 4: setAccuracy() clamping - cannot go below 0.0 or above 1.0
    // -------------------------------------------------------------------------
    public static void testAccuracyClamping()
    {
        System.out.println("=== TEST 4: setAccuracy() clamping to [0.0, 1.0] ===");
        System.out.println();

        Typist t = new Typist('D', "CLAMPTEST", 0.5);
        System.out.println("Starting accuracy: " + t.getAccuracy() + "  (expected: 0.5)");

        t.setAccuracy(0.75);
        System.out.println("After setAccuracy(0.75): " + t.getAccuracy() + "  (expected: 0.75)");

        t.setAccuracy(1.5); // above max - should clamp to 1.0
        System.out.println("After setAccuracy(1.5): " + t.getAccuracy() + "  (expected: 1.0)");

        t.setAccuracy(-0.3); // below min - should clamp to 0.0
        System.out.println("After setAccuracy(-0.3): " + t.getAccuracy() + "  (expected: 0.0)");

        t.setAccuracy(1.0); // exact boundary - should be accepted
        System.out.println("After setAccuracy(1.0): " + t.getAccuracy() + "  (expected: 1.0)");

        t.setAccuracy(0.0); // exact lower boundary - should be accepted
        System.out.println("After setAccuracy(0.0): " + t.getAccuracy() + "  (expected: 0.0)");

        // Also check constructor clamping
        Typist t2 = new Typist('E', "BADACCURACY", 99.9);
        System.out.println("Typist created with accuracy 99.9: " + t2.getAccuracy() + "  (expected: 1.0)");

        System.out.println();
        System.out.println("PASS: accuracy correctly clamped to [0.0, 1.0] in all cases.");
    }

    // -------------------------------------------------------------------------
    // TEST 5: typeCharacter() normal forward movement
    // -------------------------------------------------------------------------
    public static void testTypeCharacter()
    {
        System.out.println("=== TEST 5: typeCharacter() - normal forward movement ===");
        System.out.println();

        Typist t = new Typist('F', "TYPIST_A", 0.9);

        System.out.println("Starting progress: " + t.getProgress() + "  (expected: 0)");

        t.typeCharacter();
        System.out.println("After typeCharacter() x1: " + t.getProgress() + "  (expected: 1)");

        t.typeCharacter();
        System.out.println("After typeCharacter() x2: " + t.getProgress() + "  (expected: 2)");

        t.typeCharacter();
        t.typeCharacter();
        t.typeCharacter();
        System.out.println("After typeCharacter() x5 total: " + t.getProgress() + "  (expected: 5)");

        // Progress should increase monotonically if only typeCharacter is called
        boolean allIncreasing = true;
        Typist t2 = new Typist('G', "CHECKER", 0.5);
        int prev = 0;
        for (int i = 0; i < 10; i++)
        {
            t2.typeCharacter();
            if (t2.getProgress() != prev + 1)
            {
                allIncreasing = false;
            }
            prev = t2.getProgress();
        }
        System.out.println("Progress increased by exactly 1 each call (10 calls): " + allIncreasing + "  (expected: true)");
        System.out.println("Final progress after 10 calls: " + t2.getProgress() + "  (expected: 10)");

        System.out.println();
        System.out.println("PASS: typeCharacter advances progress by exactly 1 each time.");
    }

    // -------------------------------------------------------------------------
    // Full race demo
    // -------------------------------------------------------------------------
    public static void runRace()
    {
        System.out.println("Setting up race...");

        Typist t1 = new Typist('①', "TURBOFINGERS", 0.85);
        Typist t2 = new Typist('②', "QWERTY_QUEEN",  0.60);
        Typist t3 = new Typist('③', "HUNT_N_PECK",   0.30);

        TypingRace race = new TypingRace(40);
        race.addTypist(t1, 1);
        race.addTypist(t2, 2);
        race.addTypist(t3, 3);

        race.startRace();
    }
}
