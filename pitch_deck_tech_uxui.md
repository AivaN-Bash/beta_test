# The Ledger of Veyr — Product, Tech & UX/UI Pitch Deck

> **Logline:** Five years after abandoning his past as a ruthless siege tactician, a quiet lowland ferryman climbs a frozen mountain pass to bring back the valley's doctor—only to find the alpine town of Veyr sealed shut by a seventeen-year-old enforcing his own abandoned war journal word for word.

> [!IMPORTANT]
> **Core Design Thesis:** Violence is fast, efficient, and familiar. Empathy is slow, painful, and requires letting people hurt you first. Every system—combat math, enemy AI, lighting temperature, NPC dialogue, class evolution, and endings—serves this single theme.

---

## 01 / Executive Product Pitch (All Stakeholders)

### Creative Reference DNA (Separated by Layer)
| Layer | Reference Anchor | Adopted | Deliberately Excluded |
| :--- | :--- | :--- | :--- |
| **Character & Weight** | *Vinland Saga* (S2 Farmland Arc) | Quiet labor, ugly/heavy violence, fighting old muscle memory | Sprawling war epics, huge ensemble casts |
| **Plot Architecture** | *Dark* (Netflix) | Zero coincidences; Hour-1 clues lock into Hour-4 payoff; protagonist built his own cage | Time travel, convoluted family trees |
| **Confrontation Pacing** | *The Queen's Gambit* | High-stakes silence, reading tiny physical tells like chess | Stylized glamour |
| **Choice Structure** | *Undertale* (Structural Only) | Every foe defeatable via Force or Observation/Trust; 3 endings | Meta-jokes, cartoonish tone, quirky humor |
| **Visual Presentation** | *Octopath Traveler I & II* | HD-2D pixel art, layered depth, warm hearth vs. alpine snow lighting, clean medieval chrome | Overloaded boost/sub-menu clutter |
| **Audio & Localization** | *Frieren* OST / *Waltz* + *HoYoverse* TH/EN | Warm felt-piano/harp chamber stillness, haunting 3/4 boss waltz, character-voiced EN/TH dialogue | Piercing chiptune beeps, robotic literal translations |

### Production Snapshot (Verified Build Metrics)
| Metric | Verified Value |
| :--- | :--- |
| **Platform & Runtime** | Pure **Java 21+** (Swing / Java2D / `javax.sound.sampled`), **0 external libraries**, **0 Maven/Gradle** |
| **Codebase Size** | **48** `.java` files across **9** flat packages · **14,296 LOC** |
| **Curated Asset Footprint** | **146** lossless-compacted files in `resources/` (**1.58 MB** total) |
| **Release Deliverable** | Single portable standalone **`dist/TheLedgerOfVeyr.jar`** (**1.60 MB**, runs from any folder) |
| **Playable World** | **9** interconnected maps (6 exterior/pass regions + 3 enterable interiors), **5** Save Ledger pedestals |
| **Combat Roster & Depth** | **4** major human bosses + **6** regional/wild foes · **3** classes × **3** tiers (branching Mercy/Force Tier 3) |
| **Visual Effects & Fonts** | **21** animated pixel VFX sheets (`.png` + `.json`) · **4** embedded TrueType fonts (EN + TH) |
| **Audio Engine** | **6** procedural chamber OST tracks + **15+** synthesized acoustic foley cues (44.1 kHz Stereo) |

---

## 02 / Core Gameplay & Narrative Mechanics

### Dual-Path Combat Engine: Blade Stance vs. Open Hands
Violence is never locked away—it is intentionally fast and tempting, making restraint feel earned.

1. **Blade Stance (Force Route):**
   - Fast physical & elemental strikes (`SLASH`, `PIERCE`, `BLUNT`, `EMBER`, `CHIME`).
   - **No Cheap Infinite Stun-Lock:** Hitting a `WEAK` type deals **`1.48×` damage**, **cracks Guard for 2 turns** (`-30%` effective DEF, clears `Iron Guard` / `Counter Stance`, and neutralizes resistances), and **disrupts** enemy telegraphed windups (`Heavy Cleave`, `SP Chill`, `Self-Heal`, `Blind Strike`) into a weak stumble (`0.45×`).
   - **The Catch:** Every story-fight Force move increases `forceCount` and shrinks Bram's `calm` (`0–100`), cooling the game's lighting, shifting NPC trust, and locking out peaceful options in Act IV.
2. **Open Hands (Read, Endure & Speak — Mercy Route):**
   - **Zero Gamified Trust Numbers:** Players never see `+2 Trust` bars. Trust is completely hidden and guided through enemy body-language tells, mood tags (`Shivering` → `Hesitant` → `Listening` → `Guard Lowered`), emotional speech reactions, and dialogue VFX (`talk_warm`, `talk_hesitate`, `talk_bristle`).
   - **Tactical Chess Loop:** Read the enemy's live `NEXT MOVE` intent and physical tell (`SHAKING_GRIP`, `WIDE_STANCE`, `GUARD_FLINCH`, etc.). Choosing an incisive empathetic truth (`+2/+3` hidden Trust) softens the enemy's incoming swing (`deepSoftenedThisTurn` cuts lethal windups to `0.58×`!), restores HP/SP/Calm, and plants **butterfly-effect memory tags** (`voss_coal`, `marta_tonic`, `dain_kalt`, `soren_blank_page`) referenced later in the story.
   - **Guard / Endure:** Reduces normal hits by **65%** (`35%` taken) and restores **`+12 HP` & `+12 SP`**, enabling sustainable unarmed endurance. Once an enemy's guard drops (`canLayArms()`), **Offer Mercy** ends the fight with zero bloodshed.
   - **Non-Blocking Enemy Talk-Back:** Enemies answer mid-combat inside a pulsing quote banner with dedicated acoustic cue (`talk_reply` / `talk_sharp`) and smooth OST ducking—zero modal pause interruptions.

### Starting Vocations & 3-Tier Branching Progression
| Starting Class | Playstyle Identity | Tier 2 Promotion | Tier 3 (Mercy Path) | Tier 3 (Force Relapse) |
| :--- | :--- | :--- | :--- | :--- |
| **`01` Ferryman** (`LOCKWRIGHT`) | High HP/DEF, `BLUNT` guard breaks, steady nerve | Pass Warden (`Rope Brace` heal) | **Open Hand** (`Unbolted Hand`: CHIME + heal) | **Iron Siegebreaker** (`Rule Four: Break`: 2.05× BLUNT) |
| **`02` Ex-Tactician** (`DRIFTBLADE`) | High ATK/SPD, `SLASH`/`PIERCE`, low starting Calm (`68`) | Kalt Veteran (`Flat of Hilt`: non-lethal BLUNT break) | **Sheathed Blade** (`Quiet Scabbard`: disarm + heal) | **The Ledger** (`Ledger Finisher`: 2.25× SLASH) |
| **`03` Healer's Hand** (`LANTERN_KEEPER`) | High SP/EMP, `EMBER`/`CHIME` skills & willow healing | Pass Apothecary (`Sluice Resonance`: pacify CHIME) | **Winter Mender** (`Clear Wick`: CHIME + 28 HP) | **Frost Cinder** (`Pitch Pyre`: 2.15× EMBER) |

### Difficulty Tiers & Adaptive Enemy AI
- **`EASY` (`-1 Lv`, `0.82×` dmg):** Forgiving numbers, clear tells, disables harsh counter-punishes.
- **`NORMAL` (`+0 Lv`, `1.00×` dmg):** Matched levels; full tactical counterplay enabled.
- **`HARD` (`+2 Lv` mobs / `+3 Lv` bosses, `1.18×` dmg, `1.14×` HP, `+1.5×/Lv` DEF):** Tense 3–9 turn duels where reading telegraphs, disrupting windups, and cracking Soren's parry stance are mandatory to survive.
- **Anti-Spam & Anti-Loop Intelligence (`EnemyAI.java`):**
  - Punishes 2× basic Attack spam with **`Counter Stance`** and 2× Guard turtling with **`Guard Breaker`** (`piercesGuard`).
  - Tracks a 4-turn sliding `recentBladeMask` to detect alternating `Blade ↔ Talk` / `Blade ↔ Guard` patterns.
  - Enforces a strict `lastExecutedKind` anti-repeat guard so no boss can ever loop a special skill back-to-back.
  - **Archetype Signature Kits:** Voss (*Brazier Embers* SP burn, *Halberd Sweep*), Marta (*Flour Cloud* blind, *Catch Breath* heal), Capt. Dain (*Broken Opening* intentional rib bait, *Kalt Shield Wall*), Soren (*Ledger Parry* negates uncracked Slash/Pierce, *Frost-Weir Surge*, *Kalt Execution*).

### 4-Act Story Arc & 3-Ending Matrix
| Act | Playable Maps | Narrative Turn & Butterfly Payoffs |
| :--- | :--- | :--- |
| **Act I: The Tally Coin** | `Lowland Pier` + 3 Enterable Interiors (`Driftwood Tavern`, `Hana's Clinic`, `Bram's Cottage`) → `Frozen Gorge Bridge` | Frostbitten courier drops Bram's 3-dot Kalt coin. Hana's satchel misses fever-bark (no bandages). Meet **Voss** guarding dry coal for his family (Ward Key #1). |
| **Act II: The Book of Kalt** | `Veyr Granary Yard` → `Veyr Old Barracks` | Killing Voss spreads "butcher" rumors and bars shutters. Face **Marta** (hiding feverish daughter, Key #2) and ex-sergeant **Capt. Dain** (Key #3) who reveals the commander is the dead Kalt captain's 17-year-old son. |
| **Act III: The Missing Page** | `Veyr Keep` *(Zero Combat)* | Find **Hana** safe behind infirmary bars; confront **Soren** across the stone map table as royal vanguard troops march up the valley. |
| **Act IV: The Sluice Bridge** | `The Sluice Bridge` | Final duel above the Frost-Weir. Mercy calls out Soren's father's stairwell shoulder-drop; spared townsfolk turn the frozen winches voluntarily. |

```mermaid
flowchart LR
    END["Resolve Soren on Sluice Bridge"] --> P1{"Priority 1: Soren KILLED OR kills >= 2 OR (force >= 8 AND calm < 45)?"}
    P1 -->|Yes| E2["RULE FOUR (Relapse) - Picks up bloodied ledger, walks north"]
    P1 -->|No| P2{"Priority 2: kills == 0 AND Soren SPARED AND sparedWardens >= 2 AND force < 8 AND calm >= 58 AND Honest?"}
    P2 -->|Yes| E1["SPRING MELT (Mercy) - Soren drops ledger, Bram stays with Hana"]
    P2 -->|No| E3["THE DEBT (Limbo) - Weir opens, Bram stays alone in penance"]
```

---

## 03 / Technical Architecture (For Engineering Team)

### High-Level System Architecture
```mermaid
flowchart TD
    MAIN["Main.java (Swing JFrame + F11 Fullscreen)"] --> PANEL["GamePanel.java (60fps Fixed-Timestep Loop + State Router)"]
    KEY["KeyHandler.java (Volatile EDT -> Loop Input)"] --> PANEL
    PANEL --> WORLD["world/ (9 GameMaps, Props, Waypoints, SavePoints)"]
    PANEL --> COLL["CollisionChecker.java (Tile + Prop AABB + NPC Hitboxes)"]
    PANEL --> COMBAT["combat/ (CombatEngine, EnemyAI, Skills, Tells)"]
    PANEL --> STORY["story/ (StoryState, StoryScript, SaveManager, Loc EN/TH)"]
    PANEL --> RENDER["render/ (HD2DRenderer, SpriteAtlas, VfxPlayer, Particles)"]
    PANEL --> UI["ui/ (Title, Battle, Dialogue, Status, WorldMap, Cutscene, Theme)"]
    PANEL --> AUDIO["audio/ (SoundManager 44.1kHz Mixer + AudioSynthEngine OST)"]
    RES["util/ResourceLoader.java (Classpath-First JAR Stream + Local Fallback)"] --> RENDER
    RES --> UI
    RES --> STORY
```

### Package & Module Breakdown (Flat, Zero-Bloat Layout)
| Package | Files | LOC | Core Responsibility |
| :--- | :---: | :---: | :--- |
| `main` | 6 | 1,313 | Entrypoint, `GamePanel` 60 Hz fixed-dt loop (capped at 80ms / 3 ticks to prevent drag-freeze), thread-safe `KeyHandler`, `CollisionChecker`, `TransitionManager` |
| `render` | 4 | 3,439 | `HD2DRenderer` multi-pass pipeline, `SpriteAtlas` asset harmonization & procedural Bram/Soren dressing, `VfxPlayer` JSON frame-grid player, `ParticleSystem` |
| `ui` | 7 | 2,895 | `Theme` design system & dual-language fonts, `TitleUI`, `BattleUI`, `DialogueUI`, `StatusUI` (2-step menu + HUD), `WorldMapUI`, `CutsceneUI` |
| `story` | 7 | 2,315 | `StoryScript` (Act I–IV dialogue + enemy definitions), `StoryState` (flags, clues, butterfly memories, endings), `Loc` (runtime EN/TH), `SaveManager` |
| `combat` | 7 | 1,554 | `CombatEngine` turn state machine & impact timing, `EnemyAI` archetype/anti-loop brain, `EnemyUnit`, `Skill`, `CombatTell`, `DamageType`, `Difficulty` |
| `world` | 5 | 1,318 | `MapFactory` (9 handcrafted maps with Tall-Grass/Frost-Brush encounter fields), `GameMap` (solid boxes, directional doorway triggers, decal blocking), `MapId`, `Waypoint`, `WorldMapData` |
| `audio` | 3 | 1,032 | `SoundManager` lock-free software mixer, `AudioSynthEngine` procedural felt-piano/harp/cello OST synthesizer, `UiAudioSynth` acoustic foley generator |
| `entity` | 6 | 239 | `Player` (`coldness()`, Calm, class promotion), `NPC`, `Stats` (XP/level scaling), `PlayerClass`, `Entity`, `Direction` |
| `util` | 3 | 191 | `ResourceLoader` (JAR classpath streaming + `~/.ledger_of_veyr/` user data isolation), `SpringValue` (critically damped springs + reduced motion), `UtilityTool` |

### Key Engineering Highlights
1. **100% Standalone Portable JAR (`1.60 MB`):**
   - `build.bat` compiles UTF-8 sources and packages `resources/` directly inside `dist/TheLedgerOfVeyr.jar`.
   - `ResourceLoader` loads every PNG sprite sheet, 21 PVFX JSON manifests, and all 4 TTF fonts via `getResourceAsStream()` first with filesystem fallback.
   - User persistence (`ledger_save.properties`, `ledger_settings.properties`) detects repo context vs. standalone execution and cleanly isolates external saves into `~/.ledger_of_veyr/`.
2. **Zero-Stall 44.1 kHz Software Audio Pipeline:**
   - **Problem Solved:** Standard Java `AudioSystem.getClip()` open/close during combat causes 30–120ms frame hitches and Windows mixer deadlocks; calling `Clip.stop()` on mute causes speaker clicks/pops.
   - **Solution:** `SoundManager` opens **one persistent 44.1 kHz Stereo `SourceDataLine`** (`4096`-byte buffer ≈ 23ms latency) on daemon thread `SFX-Mixer-44k` mixing lock-free `CopyOnWriteArrayList<Voice>` channels. Mute (`[V]`) slews `muteGain` per-sample at `1/352` (`8.0ms` linear fade) while `AudioSynthEngine` keeps the active OST `Clip` looping continuously and ramps `MASTER_GAIN` down to `-80 dB` over `~10ms`.
3. **Pixel-Exact HD-2D Rendering & Collision/Y-Sort Coupling:**
   - **6-Pass Render Order:** (1) Tiled ground + animated water/shoreline foam → (2) Flat ground decals, shadows & interior rugs → (3) Unified Y-sorted painter's queue (props, NPCs, Bram, Save Pedestals, signposts) → (4) Diegetic clue glints → (5) Volumetric radial hearth/frost light maps + `player.coldness()` ambient shift → (6) Snow/ember particles + tilt-shift DoF edge bands.
   - **Zero Clipping Guarantee:** `SavePoint.solidBox` bottom (`row*48 + 42`) equals `SavePoint.sortY` (`row*48 + 42`) with `0px` dead-zone mismatch; doorway welcome mats draw at `row*48` (always under feet); directional doorway triggers + `0.40s` `warpCooldown` + `Direction.UP` interior entry eliminate warp bounce-loops across all 3 buildings.
4. **Synchronized 2D Action & PVFX Combat Choreography:**
   - All 32×32, 48×32, 64×64, and 96×80 monster sprite sheets lock to a unified foot anchor (`idleFootY` / `runFootY` / `deathFootY`) and constant `4.55×` world pixel scale so sprites never jump or shrink between idle, dash, and death frames.
   - Melee VFX, ranged projectiles (`spawnProjectile`), hit-flash (`hitFlashTimer`), screen shake, and impact SFX trigger at exact animation-progress fractions (`vfxFrac` / `impFrac`).

---

## 04 / UX/UI, Visual Craft & Localization (For UX/UI & Art Team)

### Design Language & Visual Architecture
- **Aesthetic Anchor:** *Octopath Traveler* HD-2D medieval minimalism—warm aged-vellum parchment world map (`Theme.drawParchmentBackdrop`), translucent smoky charcoal panels (`GLASS_DARK`, `#100E0D` @ 85%), antique-brass L-corner brackets, diamond-capped champagne dividers, and deep royal sapphire / crimson selection sheens.
- **Diegetic Emotional UI (`player.coldness()`):** Zero preachy "Morality Meter -5!" pop-ups. As Bram leans back into Force (`0.0` warm → `1.0` cold), volumetric hearth glows shift cooler, subtle glacier-slate washes settle over battle and overworld scenes, NPCs lock doors or change tone, and Bram's Tier-3 promotion title diverges (*Open Hand* vs. *Iron Siegebreaker*).
- **Responsive Viewport & Accessibility:**
  - Scales crisp nearest-neighbor pixel art cleanly from `960×540` up to native **`F11` Fullscreen** with letterbox preservation.
  - Critically damped `SpringValue` motion physics with one-key **Reduced Motion toggle (`[R]`)** disabling camera shake, break flashes, and spring bounce.
  - One-key **Audio Mute (`[V]`)** and instant **Live Language Toggle (`[L]`)**.

### Usability ("Anyone Can Play Immediately" UX Flow)
- **Zero-Friction Overworld Controls:** Move (`WASD` / Arrows), universal interact (`Z` / `Space` / `Enter`), 2-step JRPG Menu (`X` / `Esc`), World Map (`M`). Bottom-center contextual prompt always explains *what* pressing `Space` will do (Talk, Enter Building, Rest & Save at Ledger, Inspect Clue, Fast-Travel).
- **Clear 4-Command Battle HUD:**
  - Root commands stay strictly 4 items (`Attack`, `Talk` / `Offer Mercy`, `Skills`, `Guard & Items`)—zero boost/meter clutter.
  - A high-contrast **`NEXT MOVE`** intent ribbon directly under the enemy name states both the incoming telegraph and tactical counterplay in plain language (e.g., *"Heavy sweep — Guard or hit WEAK to disrupt!"*).
- **2-Step Menu Hierarchy (`StatusUI`):** Left navigation rail (`World Map`, `Journal`, `Status`, `Skills`, `Promotion`, `Save / Load`, `Settings`) → press `Z`/`Enter` to enter the sub-panel → `X`/`Esc` returns one level.

### Character Visual Hierarchy & Biome Contrast
Bram's protagonist palette was intentionally engineered as a high-contrast *Vinland Saga S2* × *Octopath II* foil to Soren and the supporting cast—reading crisply against both warm autumn Lowland Pier cobbles and bright alpine Veyr snow:

- **Bram (Protagonist):** Sun-bleached ash-wheat blonde hair (`#E6CA8E` / `#B89254`), calm steel-blue eyes (`#4A84A6`), Alpine Prussian-blue winter cowl & continuous draped cloak (`#3B5B7D` / `#253B54`), crisp ivory-linen tunic (`#EFE7D4`), chestnut saddle-leather cross-strap (`#9E6736`), and antique-gold buckle (`#F2CF76`).
- **Soren (Antagonist Rival):** Ghostly pale winter skin, sharp raven-black brow bangs, cold steel eyes, and dark obsidian-navy Kalt officer greatcoat with silver trim—creating immediate Yin-Yang visual tension on the Sluice Bridge.

![Bram & Cast Sprite Comparison Sheet (Down, Side, Up, Walk, Slice, Pierce, Cast, Guard vs. Soren, Aldric, Marta, Voss)](docs/assets/v12_hero_cast_sheet.png)

![Overworld Biome Contrast — Warm Golden-Hour Lowland Pier (Left) vs. Snowy Veyr Granary Square (Right)](docs/assets/v12_bram_biome_contrast.png)

### Bilingual Localization Craft (`EN` ↔ `TH`)
- **Typography Pairing (`Theme.java`):**
  - **English (`EN`):** `Cinzel-Bold.ttf` (medieval display titles) + `BoldPixels.ttf` (crisp retro RPG HUD/dialogue).
  - **Thai (`TH`):** `Sarabun-Bold.ttf` + `Sarabun-Medium.ttf` with kerning & ligatures enabled, preventing tone-mark clipping and `☐` tofu boxes (including forced `Locale.ENGLISH` save timestamps converted dynamically when switching languages).
- **Character-Voiced Localization (`Loc.java` & `StoryScript.java`):** Modeled after *HoYoverse* (*Genshin Impact* / *Honkai: Star Rail* Belobog) translation standards—distinct spoken cadence per NPC (dry/unsentimental Hana, exhausted working-class Voss, bitter blunt ex-sergeant Dain, warm playful market vendor Nora, icy controlled Soren).

---

## 05 / Automated QA Scorecard & Live Demo Playbook

### Verified Production Quality Gates (Commit `327d5a9`)
| QA Gate | Scope Tested | Result |
| :--- | :--- | :---: |
| **Standalone JAR Portability** | Isolated `%TEMP%` run (zero `resources/` dir): 4/4 TTFs, 21/21 PVFX, all sprites, headless renders, `~/.ledger_of_veyr/` save path | **PASS** |
| **3-Ending Priority Matrix** | 10 boundary & ambiguous cases (incl. 0-kill/low-Calm, 0-kill/high-Force/preserved-Calm, wild-grass leak check); all 3 endings reachable | **10 / 10 PASS** |
| **Adaptive AI Anti-Loop** | 14-turn alternating `Blade ↔ Talk` & `Blade ↔ Guard` stress test across all 4 bosses (Normal & Hard) | **0 Loops PASS** |
| **Hard Mode Force Balance** | All 3 classes × all 4 bosses at expected Act levels (`+3 Lv` bosses); crisp 3–9 turn duels, zero bullet-sponges | **12 / 12 PASS** |
| **Mercy Route Solvability** | `Easy` / `Normal` / `Hard` × all 3 classes × Smart & Partial (`+1`-only) Talk reads across all bosses & mobs | **84 / 84 PASS** |
| **Audio Mute (`V`) Stability** | `8ms` SFX linear ramp (`1.0 → 0.0 → 1.0`), continuous OST loop fade, 6× rapid mute stress toggle | **PASS** |
| **Warps & Map Integrity** | 3 building enter/exit bounce tests, 5 Save Pedestal `solidBox`/`sortY` checks (`0px` delta), all 9 maps overlap & terrain-seam audits | **0 Issues PASS** |

### Recommended 5-Minute Team Pitch Demo Flow
1. **0:00 — Opening & Tech Portability (30s):** Launch standalone `1.60 MB` `dist/TheLedgerOfVeyr.jar` (`F11` Fullscreen), show live animated HD-2D Lowland Pier title screen, press `[L]` to toggle `EN ↔ TH` fonts instantaneously, and press `[V]` to demonstrate click-free audio fade.
2. **0:30 — Diegetic World & Interiors (1m):** Walk through sunlit Lowland Pier (animated river ducks, moored ferry coracle, sawmill, Save Ledger Y-sort), step inside **Hana's Clinic** & **Driftwood Tavern** to highlight layered pixel interiors, zero bounce warps, and inspect Hana's fever-bark satchel clue.
3. **1:30 — Dual-Path Combat & Adaptive AI (2m):** Walk north to **Frozen Gorge Bridge** against **Voss**. Show: (a) clear `NEXT MOVE` intent bar, (b) hitting `WEAK` to crack guard & disrupt `Halberd Sweep` with synchronized PVFX, and (c) switching to **Talk** to read the coal-dust tell and trigger non-blocking voice-ducked enemy talk-back leading to **Offer Mercy**.
4. **3:30 — Architecture & UX/UI Q&A (1m 30s):** Walk Tech Team through the 9-package zero-dependency diagram & lock-free 44.1 kHz audio mixer; walk UX/UI Team through the `coldness()` diegetic lighting shift, hidden-Trust psychology, and QA verification matrix.
