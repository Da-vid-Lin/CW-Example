import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * Setup screen. Lets the user configure the passage, number of typists,
 * difficulty modifiers, and per-typist options before starting.
 *
 * @author robel
 * @version 1.0
 */
public class SetupPanel extends JPanel
{
    private final TypingRaceGUI parent;

    // Passage selection
    private JRadioButton rbShort, rbMedium, rbLong, rbCustom;
    private JTextField   customPassageField;

    // Options
    private JSpinner  typistCountSpinner;
    private JCheckBox cbAutocorrect, cbCaffeine, cbNightShift;

    // Per-typist tabs
    private JTabbedPane            typistTabs;
    private List<TypistConfigPanel> configPanels;

    private static final String SHORT_PASSAGE  = "The quick brown fox jumps over the lazy dog.";
    private static final String MEDIUM_PASSAGE = "To be, or not to be, that is the question: whether tis nobler in the mind to suffer the slings and arrows of outrageous fortune.";
    private static final String LONG_PASSAGE   = "It was the best of times, it was the worst of times, it was the age of wisdom, it was the age of foolishness, it was the epoch of belief, it was the epoch of incredulity, it was the season of light, it was the season of darkness, it was the spring of hope, it was the winter of despair.";

    private static final Color[] TYPIST_COLORS = {
        new Color(52, 120, 190),
        new Color(210, 75, 55),
        new Color(55, 155, 75),
        new Color(155, 85, 195),
        new Color(205, 155, 35),
        new Color(35, 165, 165)
    };
    private static final char[]   DEFAULT_SYMBOLS = {'①','②','③','④','⑤','⑥'};
    private static final String[] DEFAULT_NAMES   = {
        "TURBOFINGERS","QWERTY_QUEEN","HUNT_N_PECK","SWIFT_KEYS","SLOW_POKE","ACE_TYPER"
    };

    public SetupPanel(TypingRaceGUI parent)
    {
        this.parent   = parent;
        configPanels  = new ArrayList<>();

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(15, 15, 10, 15));

        add(buildTitle(),        BorderLayout.NORTH);
        add(buildMiddle(),       BorderLayout.CENTER);
        add(buildStartButton(),  BorderLayout.SOUTH);

        updateTabs(3);
    }

    // -------------------------------------------------------------------------

    private JPanel buildTitle()
    {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setBackground(Color.WHITE);
        JLabel lbl = new JLabel("TYPING RACE SIMULATOR");
        lbl.setFont(new Font("Monospaced", Font.BOLD, 22));
        lbl.setForeground(new Color(30, 80, 160));
        p.add(lbl);
        return p;
    }

    private JPanel buildMiddle()
    {
        JPanel p = new JPanel(new GridLayout(1, 2, 12, 0));
        p.setBackground(Color.WHITE);

        // Left column: passage + options
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(Color.WHITE);
        left.add(buildPassagePanel());
        left.add(Box.createVerticalStrut(10));
        left.add(buildOptionsPanel());

        // Right column: typist tabs
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(titledBorder("TYPIST CONFIGURATION"));
        typistTabs = new JTabbedPane();
        right.add(typistTabs, BorderLayout.CENTER);

        p.add(left);
        p.add(right);
        return p;
    }

    private JPanel buildPassagePanel()
    {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(titledBorder("PASSAGE SELECTION"));

        ButtonGroup bg = new ButtonGroup();
        rbShort  = radio("Short (" + SHORT_PASSAGE.length()  + " chars): \"The quick brown fox...\"",  bg);
        rbMedium = radio("Medium (" + MEDIUM_PASSAGE.length() + " chars): \"To be, or not to be...\"", bg);
        rbLong   = radio("Long (" + LONG_PASSAGE.length()   + " chars): \"It was the best of times...\"", bg);
        rbCustom = radio("Custom:", bg);
        rbMedium.setSelected(true);

        for (JRadioButton rb : new JRadioButton[]{rbShort, rbMedium, rbLong, rbCustom})
            p.add(rb);

        customPassageField = new JTextField("Type your passage here...");
        customPassageField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        customPassageField.setEnabled(false);

        rbCustom.addActionListener(e -> customPassageField.setEnabled(true));
        rbShort.addActionListener(e  -> customPassageField.setEnabled(false));
        rbMedium.addActionListener(e -> customPassageField.setEnabled(false));
        rbLong.addActionListener(e   -> customPassageField.setEnabled(false));

        p.add(customPassageField);
        return p;
    }

    private JPanel buildOptionsPanel()
    {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(titledBorder("OPTIONS"));

        // Typist count
        JPanel countRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        countRow.setBackground(Color.WHITE);
        countRow.add(new JLabel("Number of typists:"));
        typistCountSpinner = new JSpinner(new SpinnerNumberModel(3, 2, 6, 1));
        typistCountSpinner.addChangeListener(e -> updateTabs((int) typistCountSpinner.getValue()));
        countRow.add(typistCountSpinner);
        p.add(countRow);
        p.add(Box.createVerticalStrut(8));

        // Modifiers
        JLabel modLbl = new JLabel("Difficulty modifiers:");
        modLbl.setFont(modLbl.getFont().deriveFont(Font.BOLD));
        p.add(modLbl);

        cbAutocorrect = check("Autocorrect  (slideBack halved — easier)");
        cbCaffeine    = check("Caffeine Mode  (speed boost turns 1-10, then burnout risk x2)");
        cbNightShift  = check("Night Shift  (all typists -0.10 accuracy — everyone is tired)");

        p.add(cbAutocorrect);
        p.add(cbCaffeine);
        p.add(cbNightShift);
        return p;
    }

    private JPanel buildStartButton()
    {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.setBackground(Color.WHITE);

        JButton btn = new JButton("START RACE");
        btn.setFont(new Font("Monospaced", Font.BOLD, 16));
        btn.setBackground(new Color(30, 80, 160));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(200, 44));
        btn.addActionListener(e -> onStart());
        p.add(btn);
        return p;
    }

    // -------------------------------------------------------------------------

    private void updateTabs(int count)
    {
        typistTabs.removeAll();
        configPanels.clear();
        for (int i = 0; i < count; i++)
        {
            TypistConfigPanel tcp = new TypistConfigPanel(
                DEFAULT_NAMES[i], DEFAULT_SYMBOLS[i], TYPIST_COLORS[i]);
            configPanels.add(tcp);
            typistTabs.addTab("Typist " + (i + 1), tcp);
        }
        revalidate();
        repaint();
    }

    private void onStart()
    {
        RaceConfig cfg = new RaceConfig();

        if      (rbShort.isSelected())  cfg.passage = SHORT_PASSAGE;
        else if (rbMedium.isSelected()) cfg.passage = MEDIUM_PASSAGE;
        else if (rbLong.isSelected())   cfg.passage = LONG_PASSAGE;
        else
        {
            cfg.passage = customPassageField.getText().trim();
            if (cfg.passage.isEmpty() || cfg.passage.equals("Type your passage here..."))
            {
                JOptionPane.showMessageDialog(this, "Please enter a custom passage.");
                return;
            }
        }

        cfg.autocorrect  = cbAutocorrect.isSelected();
        cfg.caffeineMode = cbCaffeine.isSelected();
        cfg.nightShift   = cbNightShift.isSelected();
        cfg.typistConfigs = new ArrayList<>();
        for (TypistConfigPanel tcp : configPanels)
            cfg.typistConfigs.add(tcp.getConfig());

        parent.startRace(cfg);
    }

    // -------------------------------------------------------------------------
    // Helpers

    private JRadioButton radio(String text, ButtonGroup bg)
    {
        JRadioButton rb = new JRadioButton(text);
        rb.setBackground(Color.WHITE);
        bg.add(rb);
        return rb;
    }

    private JCheckBox check(String text)
    {
        JCheckBox cb = new JCheckBox(text);
        cb.setBackground(Color.WHITE);
        return cb;
    }

    private TitledBorder titledBorder(String title)
    {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), title,
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Monospaced", Font.BOLD, 11), new Color(80, 80, 80));
    }

    // =========================================================================
    // Inner panel — configuration for one typist
    // =========================================================================
    class TypistConfigPanel extends JPanel
    {
        private JTextField        nameField;
        private JTextField        symbolField;
        private JSlider           accuracySlider;
        private JLabel            accuracyLabel;
        private JComboBox<String> styleCombo;
        private JComboBox<String> keyboardCombo;
        private JCheckBox         cbWrist, cbDrink, cbPhones;
        private JLabel            effectLabel;
        private Color             color;

        TypistConfigPanel(String defaultName, char defaultSymbol, Color defaultColor)
        {
            this.color = defaultColor;
            setBackground(Color.WHITE);
            setLayout(new GridBagLayout());
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(3, 5, 3, 5);
            g.anchor = GridBagConstraints.WEST;
            g.fill   = GridBagConstraints.HORIZONTAL;

            int row = 0;

            // Name
            row = addRow(g, row, "Name:", nameField = new JTextField(defaultName, 15));

            // Symbol
            row = addRow(g, row, "Symbol:", symbolField = new JTextField(String.valueOf(defaultSymbol), 4));

            // Accuracy slider
            g.gridx = 0; g.gridy = row; g.weightx = 0;
            add(new JLabel("Base accuracy:"), g);
            g.gridx = 1; g.weightx = 1;
            JPanel accRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            accRow.setBackground(Color.WHITE);
            accuracySlider = new JSlider(10, 100, 70);
            accuracySlider.setBackground(Color.WHITE);
            accuracySlider.setPreferredSize(new Dimension(120, 25));
            accuracyLabel  = new JLabel("0.70");
            accuracySlider.addChangeListener(e -> {
                accuracyLabel.setText(String.format("%.2f", accuracySlider.getValue() / 100.0));
                refreshEffect();
            });
            accRow.add(accuracySlider); accRow.add(accuracyLabel);
            add(accRow, g); row++;

            // Typing style
            String[] styles = {"Touch Typist", "Hunt & Peck", "Phone Thumbs", "Voice-to-Text"};
            styleCombo = new JComboBox<>(styles);
            styleCombo.addActionListener(e -> refreshEffect());
            row = addRow(g, row, "Typing style:", styleCombo);

            // Keyboard
            String[] keyboards = {"Mechanical", "Membrane", "Touchscreen", "Stenography"};
            keyboardCombo = new JComboBox<>(keyboards);
            keyboardCombo.addActionListener(e -> refreshEffect());
            row = addRow(g, row, "Keyboard:", keyboardCombo);

            // Accessories header
            g.gridx = 0; g.gridy = row; g.gridwidth = 2;
            JLabel accHead = new JLabel("Accessories:");
            accHead.setFont(accHead.getFont().deriveFont(Font.BOLD));
            add(accHead, g); row++;

            // Checkboxes
            cbWrist  = checkBox("Wrist Support  (burnout duration -1 turn)");
            cbDrink  = checkBox("Energy Drink  (first half +0.10 acc, second half -0.10)");
            cbPhones = checkBox("Noise-Cancelling Headphones  (mistype chance -15%)");
            for (JCheckBox cb : new JCheckBox[]{cbWrist, cbDrink, cbPhones})
            {
                g.gridy = row++;
                add(cb, g);
            }

            // Effect summary
            g.gridy = row;
            effectLabel = new JLabel();
            effectLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
            effectLabel.setForeground(new Color(60, 120, 60));
            add(effectLabel, g);
            g.gridwidth = 1;

            refreshEffect();
        }

        private int addRow(GridBagConstraints g, int row, String label, JComponent field)
        {
            g.gridx = 0; g.gridy = row; g.weightx = 0;
            add(new JLabel(label), g);
            g.gridx = 1; g.weightx = 1;
            add(field, g);
            return row + 1;
        }

        private JCheckBox checkBox(String text)
        {
            JCheckBox cb = new JCheckBox(text);
            cb.setBackground(Color.WHITE);
            cb.addActionListener(e -> refreshEffect());
            return cb;
        }

        private void refreshEffect()
        {
            TypistConfig cfg = getConfig();
            double eff = cfg.computeAccuracy(false);
            StringBuilder sb = new StringBuilder("<html>Effective accuracy: ");
            sb.append(String.format("%.2f", eff));
            if (cfg.keyboard.equals("Stenography")) sb.append("  |  burnout risk x2");
            if (cfg.wristSupport) sb.append("  |  burnout -1 turn");
            if (cfg.headphones)   sb.append("  |  mistype -15%");
            sb.append("</html>");
            effectLabel.setText(sb.toString());
        }

        TypistConfig getConfig()
        {
            TypistConfig cfg = new TypistConfig(
                nameField.getText().trim().isEmpty() ? "TYPIST" : nameField.getText().trim(),
                symbolField.getText().isEmpty() ? '?' : symbolField.getText().charAt(0),
                color
            );
            cfg.baseAccuracy = accuracySlider.getValue() / 100.0;
            cfg.typingStyle  = (String) styleCombo.getSelectedItem();
            cfg.keyboard     = (String) keyboardCombo.getSelectedItem();
            cfg.wristSupport = cbWrist.isSelected();
            cfg.energyDrink  = cbDrink.isSelected();
            cfg.headphones   = cbPhones.isSelected();
            return cfg;
        }
    }
}
