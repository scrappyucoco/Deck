<div align="center">

# Decked Out

[![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21-blue?style=for-the-badge&logo=java&logoColor=white)](https://openjfx.io/)
[![Status](https://img.shields.io/badge/Status-Released-brightgreen?style=for-the-badge)]()

A single-player poker roguelike built with Java 21 and JavaFX 21.

</div>

---

## Release

Decked Out is marked as released. This repository contains the application source and
assets; use the setup instructions below to build and run it.

## About

Build poker hands, score them with cards and equipment, and progress through
eight antes of increasing score targets. Between rounds, use the shop and
pre-round events to prepare for the next hand.

### Gameplay

- **Hand scoring:** Score is calculated as `Chips × Mult`. The scoring pipeline
  evaluates hand effects, played cards, held-card effects, and Jokers with
  socketed Items.
- **Equipment:** Own up to three Jokers. Each Joker can hold up to two Items;
  the run also supports Tarot cards and additional Items in the inventory.
- **Card effects:** Enchantments can change chip values, multipliers, cash, or
  how a card participates in scoring.
- **Occurrences:** Choose one of two event offers before a round. Some resolve
  immediately; others present an interactive choice with rewards or penalties.
  Persistent run effects and temporary round buffs or debuffs appear in the
  Status Effects panel. The King of Junk trades cash or a discard for run
  multiplier or a consumable item; the Gilded Mirror offers penalties to hand
  size or base chips.
- **Run progression:** Meet each ante's score target to advance through the run.
  Ante targets scale exponentially after Ante 8, and a failed blind ends the run
  with a summary of your run records.

## Code Structure

- `model` contains cards, the run deck, poker hands, enchantments, and
  `GameState`.
- `engine` evaluates poker hands and runs the scoring pipeline. `ScoringEngine`
  handles live scoring; `BasePokerEngine` provides score previews.
- `equipment` contains Jokers, socketable Items, Tarot cards, and shop actions.
- `occurrences` contains the pre-round event contract and its implementations.
- `views` contains the JavaFX game screen, dialogs, and card/equipment nodes.
- `AppLauncher` starts JavaFX and creates the game view.

## Project Layout

```text
src/
├── module-info.java
└── com/game/deck/
    ├── AppLauncher.java
    ├── engine/
    ├── equipment/
    ├── exception/
    ├── model/
    ├── occurrences/
    └── views/
resources/assets/
├── cards/
├── chips/
├── items/
├── jokers/
├── tarotCards/
├── ui/
├── cards.css
└── theme.css
```

## Requirements

- JDK 21
- JavaFX 21 modules: `javafx.controls` and `javafx.graphics`

JavaFX is not part of every JDK distribution. Use a JavaFX-enabled JDK or
download the JavaFX 21 SDK and configure its `lib` directory on the module path.

## Run from Eclipse

1. Import the repository as an existing Eclipse project.
2. Set the project JRE to Java 21.
3. Make the JavaFX 21 modules available to the project. If JavaFX is not bundled
   with the selected JDK, add the JavaFX SDK libraries to the module path.
4. Run `src/com/game/deck/AppLauncher.java` as a Java application.

The Eclipse project already includes `resources` as a source folder and outputs
its assets to `bin/assets`.

## Compile and Run from a Terminal

Set `PATH_TO_FX` to the `lib` directory of the JavaFX 21 SDK.

### Linux or macOS

```bash
export PATH_TO_FX="/path/to/javafx-sdk-21/lib"
mkdir -p bin/assets
javac --module-path "$PATH_TO_FX" -d bin $(find src -name '*.java')
cp -R resources/assets/. bin/assets/
java --module-path "bin:$PATH_TO_FX" \
  --module com.game.deck/com.game.deck.AppLauncher
```

### Windows PowerShell

```powershell
$env:PATH_TO_FX = 'C:\javafx-sdk-21\lib'
New-Item -ItemType Directory -Force bin\assets | Out-Null
$javaFiles = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --module-path $env:PATH_TO_FX -d bin $javaFiles
Copy-Item resources\assets\* bin\assets -Recurse -Force
java --module-path "bin;$env:PATH_TO_FX" `
  --module com.game.deck/com.game.deck.AppLauncher
```

Copying `resources/assets` to `bin/assets` makes the runtime resources available
at their classpath paths, such as `assets/cards/spade_A.png`.

## Asset Names

- **Playing cards:** `{suit}_{rank}.png`, for example `spade_A.png` or
  `club_10.png`. Suits are `club`, `diamond`, `heart`, and `spade`.
- **Jokers, Items, and Tarot cards:** use the asset filename stem configured by
  the corresponding equipment class. Assets live under `jokers/`, `items/`, and
  `tarotCards/`.
- **Stylesheets:** `theme.css` contains general UI styles; `cards.css` contains
  card styles.
