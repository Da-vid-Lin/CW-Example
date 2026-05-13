# Typing Race Simulator
ECS414U — Object Oriented Programming Project

A typing race simulation in two parts: a terminal-based version (Part 1) and a
graphical GUI version (Part 2). Typists race to complete a passage of text,
advancing character by character — or sliding backwards when they mistype.

---

## Project Structure

```
TypingRaceSimulator/
├── Part1/          Terminal (textual) version
│   ├── Typist.java
│   ├── TypingRace.java
│   └── Main.java
└── Part2/          GUI version
    ├── Main.java
    ├── Typist.java
    ├── TypistConfig.java
    ├── RaceConfig.java
    ├── Leaderboard.java
    ├── TypingRaceGUI.java
    ├── SetupPanel.java
    ├── RacePanel.java
    └── ResultsPanel.java
```

---

## Requirements

- Java 11 or later (standard library only — no external dependencies)
- Compile and run with standard `javac` / `java` command-line tools

---

## Part 1 — Textual Version

### Compile

```bash
cd Part1
javac Typist.java TypingRace.java Main.java
```

### Run the race

```bash
java Main 6
```
__
### Run individual tests

```bash
java Main 1    # slideBack() - progress cannot go below zero
java Main 2    # burnout countdown, turn by turn, clears at zero
java Main 3    # resetToStart() clears both progress and burnout
java Main 4    # setAccuracy() clamping to [0.0, 1.0]
java Main 5    # typeCharacter() normal forward movement
```

---

## Part 2 — GUI Version

### Compile

```bash
cd Part2
javac *.java
```

### Run

```bash
java Main
```

This calls `startRaceGUI()` and opens the application window.

### Usage

1. **Setup screen** — choose a passage (short/medium/long/custom), set the
   number of typists (2-6), configure each typist's name, symbol, typing style,
   keyboard and accessories, and enable difficulty modifiers.
2. **Race screen** — watch the race live. Each typist's progress is shown as
   highlighted text advancing through the passage character by character.
3. **Results screen** — WPM, finish time, burnout count and accuracy per typist,
   plus the cumulative leaderboard updated after each race.

---

## Difficulty Modifiers

| Modifier | Effect |
|---|---|
| Autocorrect | slideBack amount halved |
| Caffeine Mode | Accuracy +0.15 for first 10 turns, then burnout risk x2 |
| Night Shift | All typists -0.10 accuracy |

## Typing Styles

| Style | Accuracy modifier |
|---|---|
| Touch Typist | +0.10 |
| Hunt & Peck | -0.15 |
| Phone Thumbs | -0.05 |
| Voice-to-Text | +0.05 |

## Keyboards

| Keyboard | Effect |
|---|---|
| Mechanical | +0.05 accuracy |
| Membrane | no change |
| Touchscreen | -0.10 accuracy, mistype chance x1.20 |
| Stenography | +0.15 accuracy, burnout risk x2 |

## Accessories

| Accessory | Effect |
|---|---|
| Wrist Support | Burnout duration -1 turn (minimum 1) |
| Energy Drink | First half of passage +0.10 accuracy, second half -0.10 |
| Noise-Cancelling Headphones | Mistype chance x0.85 |
