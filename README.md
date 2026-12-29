# The Ledger of Veyr

A zero-dependency Java HD-2D medieval turn-based RPG built on Java Swing / Java2D.

> Five years after abandoning his past as a siege tactician, a quiet lowland ferryman climbs a frozen mountain pass to bring back the valley's doctor—only to find the alpine town of Veyr sealed shut by a seventeen-year-old enforcing his own abandoned war journal word for word.

---

## Key Features

- **HD-2D Layered Exploration:** 9 interconnected hand-built locations—Lowland Pier, 3 enterable interiors (*The Driftwood Tavern*, *Hana's Clinic*, *Bram's Cottage*), *Frozen Gorge Bridge*, *Veyr Granary Yard*, *Veyr Old Barracks*, *Veyr Keep*, and *The Sluice Bridge*—with Y-sorted painter's depth, volumetric hearth/lantern lighting, snowfall, animated ferry boat & wildlife, and solid Save Ledger pedestals.
- **Force vs. Open Hands Combat:**
  - **Blade Stance (Force):** Fast, decisive strikes and class skills exploiting enemy elemental/weapon weaknesses to crack guard (`-30% DEF`, breaks counter stances)—at the cost of Bram's Calm and the world's warmth.
  - **Open Hands (Read & Speak):** Zero-damage tactical reading. Study live enemy posture tells, pick understated dialogue responses with hidden butterfly consequences, and earn enough Trust to lay arms down without killing.
  - **Adaptive Enemy AI & Difficulties (`Easy` / `Normal` / `Hard`):** Enemies counter attack-spam and guard-spam, react in real time with non-blocking speech bubbles and audio cues, and scale `+2–3` levels above the player on `Hard`.
- **3 Starting Vocations & Tier Promotions:** Choose *Ferryman*, *Lockwright*, or *Lantern-Keeper* with 3-tier class progression unlocked as checkpoints resolve.
- **3 Distinct Endings:** *Spring Melt* (Mercy), *Rule Four* (Relapse), and *The Debt* (Limbo)—driven by kills, blade reliance, Calm, and honesty.
- **Zero-Stall Synthesized Chamber Audio:** Lock-free 44.1 kHz stereo software-mixed acoustic SFX & procedural medieval chamber OST (zero external audio blobs or `Clip` deadlocks).

---

## Controls

| Input | Action |
| :--- | :--- |
| `W / A / S / D` or Arrow Keys | Move / Navigate menus |
| `Z` / `Enter` / `Space` | Interact / Confirm / Speak / Save at Ledger |
| `X` / `Escape` | Open Menu (`Status`, `Journal`, `World Map`, `Skills`, `Save`, `Settings`) / Back |
| `M` | Toggle Valley World Map |
| `F11` | Toggle Fullscreen |
| `V` | Mute / Unmute Audio |

---

## Quick Start

**Requirements:** JDK 21+ (`java` and `javac` on `PATH`). No Maven, Gradle, or external libraries required.

### Windows
```bat
run.bat
```
To compile and package a standalone release JAR (`dist\TheLedgerOfVeyr.jar`):
```bat
build.bat
java -jar dist\TheLedgerOfVeyr.jar
```

### macOS / Linux
```bash
chmod +x run.sh
./run.sh
```

---

## Project Structure

```text
├── build.bat                 # Compiles sources & packages dist/TheLedgerOfVeyr.jar
├── run.bat                   # Windows one-click compile & launch
├── run.sh                    # macOS / Linux compile & launch
├── resources/                # Self-contained, lossless-compacted pixel art, PVFX & fonts (~1.5 MB)
│   ├── crawler/              # Actors, player animation strips & exterior/dungeon tiles
│   ├── fonts/                # BoldPixels.ttf & Cinzel-Bold.ttf
│   ├── interiors/            # Pixel-art interior walls, oak floors, rugs & furnishings
│   ├── maps/                 # Valley world map backdrop
│   ├── nature/               # Trees, winter conifers, bushes, rocks, clouds & wildlife
│   └── vfx/                  # 21 pixel VFX sprite sheets & compacted frame manifests
└── src/main/java/
    ├── audio/                # Lock-free 44.1 kHz stereo mixer & acoustic chamber synth
    ├── combat/               # Turn-based Force/Trust combat engine, skills & enemy AI
    ├── entity/               # Player, NPCs, classes & stat progression
    ├── main/                 # Entrypoint, 60fps loop, input handler & collision
    ├── render/               # HD-2D renderer, sprite atlas, PVFX player & particles
    ├── story/                # Act I–IV script, cutscenes, world clues, save manager & endings
    ├── ui/                   # Battle, dialogue, menu, title, cutscene & world map UIs
    ├── util/                 # Spring physics & helper math
    └── world/                # 9 interconnected maps, props, waypoints & world map nodes
```

---

## Notes

- Player progress saves locally to `ledger_save.properties` (excluded from Git via `.gitignore`).
- All runtime assets in `resources/` are curated, lossless-recompressed, and stripped of ancillary tool metadata so clones stay under 2 MB with zero external downloads needed.
