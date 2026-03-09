# ⌨️ TYPEX — Typing Speed Tester

A desktop typing speed tester built with Java Swing. Practice solo or compete with friends — all in a dark neon UI.

![Java](https://img.shields.io/badge/Java-Swing-orange) ![Version](https://img.shields.io/badge/version-4.0-green) ![License](https://img.shields.io/badge/license-MIT-blue)

---

## Features

### 🧑 Solo Mode
- 3 difficulty levels — Easy, Medium, Hard
- 60 unique sentences to type
- Live WPM, accuracy %, and mistake counter
- Personal best WPM tracker
- Animated progress bar
- Press **Enter** to submit when done

### ⚔️ Competition Mode
- 2 to 4 players on the same device
- Everyone types the **same sentence** — fair for all
- Turn-based: each player gets their own timed turn
- "Pass the device" handoff screen between players
- Final podium with 🥇 🥈 🥉 medals and winner announcement

### 🎨 UI
- Dark neon theme with glowing borders
- Animated splash screen on launch
- Character-by-character color feedback while typing (green = correct, red = wrong)
- No backspace allowed — every mistake counts!

---

## How to Run

**Requirements:** Java JDK 8 or higher

```bash
# 1. Navigate to the src folder
cd src

# 2. Compile
javac -encoding UTF-8 typingspeedtester/*.java

# 3. Run
java typingspeedtester.Main
```

---

## Project Structure

```
src/
└── typingspeedtester/
    ├── Main.java                 — Entry point
    ├── Theme.java                — Colors and fonts
    ├── Sentences.java            — 60 sentences across 3 difficulties
    ├── SplashScreen.java         — Animated loading screen
    ├── HomeScreen.java           — Solo vs Competition mode select
    ├── TypingSpeedTester.java    — Solo typing screen
    ├── CompetitionSetup.java     — Player names and settings
    ├── CompetitionRound.java     — Turn-based typing round
    ├── CompetitionResults.java   — Winner announcement and podium
    └── NeonBorder.java           — Custom UI components
```

---

## Built With

- Java Swing — UI framework
- Java AWT Graphics2D — Custom painting and animations
- No external libraries

---

*Built as a Java learning project — practicing Swing layouts, custom rendering, and multi-class architecture.*
