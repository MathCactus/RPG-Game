<div align="center">

<img src="Resources/rpg_dungeonselectionbg.png" alt="Midnight Knights Logo" width="300"/>

# Midnight Knights

**A Java action-RPG inspired by Diablo III — built from scratch**

![Java](https://img.shields.io/badge/Java-15%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Swing-4A90D9?style=flat-square)
![JUnit](https://img.shields.io/badge/Tests-JUnit%204-25A162?style=flat-square)
![Log4j](https://img.shields.io/badge/Logging-Log4j-CC0000?style=flat-square)

</div>

---

## Overview

Midnight Knights is a 2D action-RPG developed entirely in Java. The player controls a hero across multiple dungeons, levels up their character, manages equipment, and faces increasingly difficult enemies including a final boss.

The project was built with a focus on **software engineering best practices**: clean architecture, separation of concerns (data / processing / UI), unit testing, and structured logging.

<div align="center">
<img src="doc/images/DARK_KNIGHTS.png" alt="Midnight Knights Title Screen" width="600"/>
</div>

---

## Gameplay Features

- **3 Playable Classes** — each with unique stats, animations and abilities
  - **Tank** — high HP, passive armor, roll ability
  - **Fighter** — growing attack power, evasion roll
  - **Assassin** — burst damage, self-heal on kill

- **Multiple Dungeons** — 2 hand-crafted dungeons + a Boss Arena

- **Enemy Variety** — melee enemies, ranged enemies, wizards, and a boss with unique attack patterns

- **Inventory & Equipment** — Helmet, ChestPlate, Gauntlets, Greaves, Weapon — with quality tiers (Common → Legendary)

- **Shop System** — spend gold between dungeons to upgrade gear

- **Save System** — progression saved via Java serialization (class, attributes, dungeon state)

- **Fog of War** — tile-based vision system on dungeon maps

<div align="center">
<img src="Resources/rpg_dungeonselection.png" alt="Character Selection" width="500"/>
</div>

---

## Architecture

The project is structured around a custom **Ability System Component (ASC)** heavily inspired by Unreal Engine's Gameplay Ability System (GAS), adapted to Java.

<div align="center">
<img src="doc/images/classgrp.JPG" alt="Global Architecture Diagram" width="700"/>
</div>

| Module | Role |
|---|---|
| **Game Manager** | Controls game flow and transitions between game instances (worlds) |
| **Ability System** | Manages attributes, gameplay effects, abilities and gameplay tags |
| **Entities Logic** | Actor base class, animation sequences, movement component |
| **Map** | Tile-based map loaded from XML (built with Tiled editor) |
| **UI** | Per-world HUD, health/mana bars, ability widgets, menus |
| **Save System** | Serializes and reloads player progression |

### Key Design Patterns

- **Component pattern** — `AbilitySystemComponent` attached to any actor
- **Builder pattern** — `UArmorBuilder`, `UEnemyBuilder` for object construction
- **Observer / Callback** — `IGameplayAbilityListener`, `IAnimationNotifyCallback`, `IAbilityCallback`
- **State machine** — `EGameState` drives the game loop
- **Data-driven effects** — `GameplayEffect` + `GameplayAbility` decouple logic from stats

---

## Tech Stack

| Technology | Usage |
|---|---|
| **Java 15+** | Core language |
| **Swing / Java2D** | Rendering engine & GUI |
| **Tiled** | Map editor (XML tile maps) |
| **JUnit 4** | Unit tests (Ability System Component) |
| **Log4j** | Structured logging |
| **JFreeChart** | Stats visualization |
| **MigLayout** | UI layout manager |

---

## Getting Started

**Prerequisites:** Java 15 or higher, Eclipse IDE

1. Open the project folder in Eclipse via `File > Open Project From Filesystem`
2. Go to `Project > Properties > Java Compiler` — set compliance level to **15+**
3. Go to `Java Build Path > Libraries` — add all `.jar` files from the `libs/` folder to the classpath
4. Go to `Java Build Path > Source` — add the `Resources/` folder as a source folder
5. Apply changes and run `src/Core/RPGCore.java`

> **Troubleshooting:** `ClassDefNotFoundError` → in `Run > Run Configuration > Dependencies`, click "Restore Default Entries".

---

## Project Structure

```
RPG/
├── src/
│   ├── Core/                    # Entry point, main frame & panel
│   ├── CoreSystems/
│   │   ├── AbilitySystem/       # GAS-inspired: abilities, effects, attributes, tags
│   │   ├── InventorySystem/     # Equipment, items, quality tiers
│   │   ├── SaveSystem/          # Java serialization save/load
│   │   └── ShopSystem/          # In-game shop
│   ├── GameBase/                # Actor, GameInstance, GameManager, Items
│   ├── Heroes/
│   │   ├── Player/Classes/      # Tank, Fighter, Assassin
│   │   └── Enemy/               # Normal, Ranged, Wizard, Boss
│   ├── GraFX/                   # SpriteSheet, animations, all UI widgets
│   ├── PhysiX/                  # Collision, movement, projectiles
│   ├── World/                   # Tile map layers, fog of war
│   └── Tests/                   # JUnit test suite
├── Resources/                   # Sprites, maps, fonts, sounds
├── libs/                        # External dependencies
└── doc/                         # Technical report (LaTeX)
```

---

## Author

**Mathias Barrois** — [GitHub](https://github.com/MathCactus)
