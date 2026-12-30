---
summary: ZZZ decentralized game design doctrine, art/animation craft, and pure-Java production rules for The Ledger of Veyr.
---

# The Ledger of Veyr — Project Design & Engineering Rules

## 1. ZZZ-Inspired Decentralized Design Doctrine (Mandatory)
- **Movement-First Ideation:** Prototype character actions, combat stances, hit-stop weight, and dynamic camera/framing beats first; never treat animation as an afterthought pasted onto static art.
- **Cross-Department Sync (Story × Art × Animation × Combat):** Keep writing, facial expressions, posture shifts, UI portraits, and combat tells coupled as one unit. Any psychological crack, Trust breakthrough, or Force shift must echo immediately in sprite posture, facial expression, lighting, and signage.
- **Silhouette & Faction Keyword Anchors:** Every faction must read visually without exposition:
  - *Lowland Pier:* Warm cedar planks, coiled hemp rope, amber brass lanterns, warm autumn tones.
  - *Veyr Wardens:* Quilted winter coats, knit scarves, crimson kerchiefs, snow-dusted slate, ration chalkboards.
  - *Kalt Iron Company:* Battered steel pauldrons, high-collared slate-black greatcoats, three-dot (`• • •`) ledger stamps.
- **Diegetic World Graphic Design:** Build grounded immersion through everyday medieval signage and markings (tavern crests, apothecary boards, ration tally boards, three-dot Kalt siege notices, Force-route barred shutters) rather than floating HUD clutter.
- **Resource-Smart UI Packaging:** Pair crisp high-craft static/enamel graphic plates (CGs, sticker-rimmed portraits, angled cut-in strips) with snappy spring/clip transitions and minimal asset weight.

## 2. Visual, Pixel-Art & Animation Craft
- **Character Art:** Cute TFT-proportion Japanese chibi pixel art (`96×96` horizontal PNG strips in `resources/sprites/chibi/`, `FOOT_Y = 86`, `0px` foot jitter between Hostile and `IDLE_CALMED` postures).
- **Integer Scaling Only:** `1×` (`96×96`) in Overworld, `2×` (`192×192`) in Combat, Dialogue Portraits, and Class Select — zero blurry scaling or mixels.
- **Boot-Cached Effects:** All biome color grading (`PIER`, `VEYR_SNOW`, `INTERIOR_WARM`, `KEEP_COLD`), outline softening (`#251F1C` / `#1E2630`), snow brightness cap (`<= #E6EEF5`), diegetic signage stamps, and `1px` enamel sticker rims MUST be pre-cached at boot (zero per-frame `BufferedImage` allocation).
- **Frame-by-Frame Facial Expressions:** Maintain lifelike blink cadence (`~2.6–3.0 FPS` on 6-beat cycles) and action-synced expressions (battle shouts on strike peak, `> <` brace/hit winces, warm smiles on Open Hands, softened eyes on `IDLE_CALMED`).

## 3. Engineering, Localization & QA Non-Negotiables
- **Zero External Dependencies:** Pure Java 21+ (Swing / Java2D / `javax.sound.sampled`) only.
- **Standalone JAR Parity:** Load every resource classpath-first via `ResourceLoader` (`getResourceAsStream()` first, filesystem fallback second); keep `dist/TheLedgerOfVeyr.jar < 3.5 MB` and verify isolated `%TEMP%` launch.
- **Bilingual EN/TH Integrity:** Live `[L]` toggle with `Cinzel`/`BoldPixels` (EN) and `Sarabun` (TH, `+6px` vertical banner padding, zero tone-mark clipping). Follow HoYoverse Thai localization rules (zero translationese, strict character pronoun/glossary lock, 1-line boss barks).
- **Accessibility & Performance:** Respect `[R]` Reduced Motion on every camera zoom, flash, shake, cut-in slide, and Timed Brace cue (`0.42s` static window). Maintain `>= 60 FPS` across all 9 maps and zero regression across Ending Matrix (`10/10`), AI anti-loop (`0`), Hard Force (`12/12`), and Mercy Solvability (`84/84`).
