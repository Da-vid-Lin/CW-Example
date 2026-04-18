import java.util.List;

/**
 * Holds all configuration for a single race: passage text, modifiers, and typist setups.
 *
 * @author robel
 * @version 1.0
 */
public class RaceConfig
{
    public String            passage;
    public boolean           autocorrect;  // slideBack halved
    public boolean           caffeineMode; // turns 1-10 acc +0.15, then burnout risk x2
    public boolean           nightShift;   // all typists acc -0.10
    public List<TypistConfig> typistConfigs;
}
