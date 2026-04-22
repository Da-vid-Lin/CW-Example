import java.awt.Color;

/**
 * Holds the setup choices for a single typist: style, keyboard, accessories.
 * computeAccuracy() combines all modifiers to produce the effective starting accuracy.
 *
 * Attribute impacts:
 *   Typing styles  — Touch Typist +0.10 | Hunt & Peck -0.15 | Phone Thumbs -0.05 | Voice-to-Text +0.05
 *   Keyboards      — Mechanical +0.05   | Membrane 0         | Touchscreen -0.10  | Stenography +0.15 (burnout x2)
 *   Night Shift    — all typists -0.10
 *   Wrist Support  — burnout duration -1 turn (min 1)
 *   Energy Drink   — first half of passage +0.10 acc, second half -0.10
 *   Headphones     — mistype chance x0.85
 *
 * @author robel
 * @version 1.0
 */
public class TypistConfig
{
    public String  name;
    public char    symbol;
    public Color   color;
    public double  baseAccuracy;
    public String  typingStyle;  // "Touch Typist" | "Hunt & Peck" | "Phone Thumbs" | "Voice-to-Text"
    public String  keyboard;     // "Mechanical" | "Membrane" | "Touchscreen" | "Stenography"
    public boolean wristSupport;
    public boolean energyDrink;
    public boolean headphones;

    public TypistConfig(String name, char symbol, Color color)
    {
        this.name = name;
        this.symbol = symbol;
        this.color = color;
        this.baseAccuracy = 0.70;
        this.typingStyle = "Touch Typist";
        this.keyboard = "Mechanical";
        this.wristSupport = false;
        this.energyDrink = false;
        this.headphones = false;
    }

    /**
     * Computes the effective starting accuracy by applying style, keyboard, and Night Shift modifiers.
     * Energy Drink and Caffeine are applied turn-by-turn in the race loop, not here.
     */
    public double computeAccuracy(boolean nightShift)
    {
        double acc = baseAccuracy;

        switch (typingStyle)
        {
            case "Touch Typist":   acc += 0.10; break;
            case "Hunt & Peck":    acc -= 0.15; break;
            case "Phone Thumbs":   acc -= 0.05; break;
            case "Voice-to-Text":  acc += 0.05; break;
        }

        switch (keyboard)
        {
            case "Mechanical":   acc += 0.05; break;
            case "Touchscreen":  acc -= 0.10; break;
            case "Stenography":  acc += 0.15; break;
            // Membrane: no change
        }

        if (nightShift) acc -= 0.10;

        return Math.max(0.0, Math.min(1.0, acc));
    }
}
