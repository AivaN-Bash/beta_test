package main;

import audio.SoundManager;
import combat.CombatEngine;
import combat.Difficulty;
import combat.EnemyUnit;
import combat.Skill;
import entity.Direction;
import entity.NPC;
import entity.Player;
import entity.PlayerClass;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.JPanel;
import render.HD2DRenderer;
import render.ParticleSystem;
import render.SpriteAtlas;
import story.CutsceneData;
import story.DialogueLog;
import story.DialogueNode;
import story.EndingType;
import story.Loc;
import story.SaveManager;
import story.StoryDataLoader;
import story.StoryScript;
import story.StoryState;
import ui.*;
import util.SpringValue;
import world.*;

/**
 * Core 60fps RPG panel structured on tiduswr/2D-RPG-GAME_JAVA conventions:
 *  - Seamless F11 Fullscreen, Save/Load Ledger pedestals, 2-step Z/Enter JRPG Menu
 *  - Pokemon-style Tall Grass / Frost-Brush XP farming encounters
 *  - Sharp tactical combat with non-blocking enemy talk-back audio cues
 */
public final class GamePanel extends JPanel implements Runnable {
    public static final int SCREEN_W = 1280;
    public static final int SCREEN_H = 720;
    private static final int FPS = 60;

    private Thread gameThread;
    private final KeyHandler keyH = new KeyHandler();
    private final CollisionChecker cChecker = new CollisionChecker(MapFactory.TILE);
    private final TransitionManager transition = new TransitionManager();
    private final SoundManager sound = new SoundManager();
    private final Random rng = new Random();

    private final SpriteAtlas atlas = new SpriteAtlas();
    private final HD2DRenderer hd2d = new HD2DRenderer(atlas);
    private final ParticleSystem particles = new ParticleSystem(SCREEN_W, SCREEN_H);
    // Dedicated native 1280x720 pixel buffer + lazy 2x integer stage for crisp 1080p/1440p HiDPI scaling (zero mixels!)
    private final java.awt.image.BufferedImage frameBuffer =
        new java.awt.image.BufferedImage(SCREEN_W, SCREEN_H, java.awt.image.BufferedImage.TYPE_INT_RGB);
    private java.awt.image.BufferedImage integerStageBuffer = null;

    private final TitleUI titleUI = new TitleUI();
    private final WorldMapUI worldMapUI = new WorldMapUI();
    private final DialogueUI dialogueUI = new DialogueUI();
    private final CutsceneUI cutsceneUI = new CutsceneUI();
    private final BattleUI battleUI = new BattleUI();
    private final StatusUI statusUI = new StatusUI();

    private Map<MapId, GameMap> maps;
    private volatile MapId currentMapId = MapId.LOWLAND_PIER;
    private Player player = new Player();
    private StoryState story = new StoryState();
    private final DialogueLog dialogueLog = new DialogueLog();
    private Difficulty difficulty = Difficulty.NORMAL;
    private volatile GameState state = GameState.TITLE;
    private int activeSaveSlot = 1;
    private float playtimeAccum = 0f;
    private boolean historyOverlayOpen = false;
    private int historyScroll = 0;
    private String lastLoggedBark = "";

    private volatile CombatEngine combat;
    private Runnable afterCutsceneAction;
    private Runnable fullscreenHandler;
    private volatile boolean fullscreen = false;
    private String activeNpcId;
    private float timeSec = 0f;
    private float stepSfxTimer = 0f;
    private float arrivalTimer = 0f;
    private String toastText = "";
    private float toastTimer = 0f;
    private String menuToast = "";

    // Wild Tall-Grass / Frost-Brush XP encounter pacing & doorway anti-bounce guard
    private int wildStepPixels = 0;
    private float wildGraceTimer = 0f;
    private float warpCooldown = 0f;

    public GamePanel() {
        setPreferredSize(new Dimension(SCREEN_W, SCREEN_H));
        setBackground(Theme.INK_BG);
        setDoubleBuffered(true);
        setFocusable(true);
        addKeyListener(keyH);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                keyH.clearAll();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
            }
        });
        initWorld();
    }

    public void setFullscreenHandler(Runnable handler) { this.fullscreenHandler = handler; }
    public void setFullscreenState(boolean fs) { this.fullscreen = fs; }
    private void toggleFullscreen() { if (fullscreenHandler != null) fullscreenHandler.run(); }

    private void initWorld() {
        maps = MapFactory.createAllMaps();
        player = new Player();
        story = new StoryState();
        dialogueLog.clear();
        int loadedSlot = SaveManager.hasAnySave() ? SaveManager.mostRecentSlot() : 1;
        activeSaveSlot = (loadedSlot == SaveManager.AUTOSAVE_SLOT) ? 1 : loadedSlot;
        playtimeAccum = 0f;
        historyOverlayOpen = false;
        historyScroll = 0;
        currentMapId = MapId.LOWLAND_PIER;
        placePlayerAt(MapId.LOWLAND_PIER, maps.get(MapId.LOWLAND_PIER).spawnCol, maps.get(MapId.LOWLAND_PIER).spawnRow);
        titleUI.titleCursor = 0;
        titleUI.resetAnim();
        state = GameState.TITLE;
        sound.setBattleTension(0f);
        sound.playMusic("pastoral");
        syncAmbienceForMap(MapId.LOWLAND_PIER);
    }

    private void syncAmbienceForMap(MapId mapId) {
        if (mapId == null) { sound.playAmbience(""); return; }
        String amb = switch (mapId) {
            case RIVERSIDE_TAVERN, HANA_CLINIC, BRAM_HOME -> "hearth";
            case LOWLAND_PIER -> "river";
            case VEYR_KEEP -> "";
            default -> "wind";
        };
        sound.playAmbience(amb);
    }

    private boolean loadSavedJourney(int slot) {
        maps = MapFactory.createAllMaps();
        story = new StoryState();
        player = new Player();
        dialogueLog.clear();
        SaveManager.SaveSnapshot snap = SaveManager.load(slot, player, story, dialogueLog);
        if (snap == null) return false;
        activeSaveSlot = (snap.slot == SaveManager.AUTOSAVE_SLOT) ? 1 : snap.slot;
        difficulty = snap.difficulty;
        currentMapId = snap.mapId;
        player.setPosition(snap.worldX, snap.worldY);
        player.walkPhase = 0f;
        player.direction = Direction.DOWN;
        syncDefeatedActorsOnMaps();
        wildStepPixels = 0;
        wildGraceTimer = 2.0f;
        sound.playSfx("save_chime");
        String slotTag = (snap.slot == SaveManager.AUTOSAVE_SLOT) ? "AUTO" : String.format("%02d", snap.slot);
        transition.start(Loc.mapTitle(currentMapId), () -> {
            state = GameState.PLAY;
            showToast(Loc.t("Ledger Slot " + slotTag + " Restored — ", "โหลดสมุดช่อง " + slotTag + " แล้ว — ") + Loc.mapTitle(currentMapId));
            sound.setBattleTension(0f);
            sound.playMusic(currentMapId.bgmTrack);
            syncAmbienceForMap(currentMapId);
        });
        return true;
    }

    private void syncDefeatedActorsOnMaps() {
        for (GameMap m : maps.values()) {
            for (NPC n : m.npcs) {
                if (n.combatEnemyId == null) continue;
                if (story.defeatedRoaming.contains(n.combatEnemyId)) n.removed = true;
                if (story.bossOutcomes.get(n.combatEnemyId) == StoryState.BossOutcome.KILLED) n.removed = true;
            }
        }
    }

    private void showToast(String text) {
        this.toastText = text;
        this.toastTimer = 2.6f;
    }

    public void startGameThread() {
        if (gameThread != null) return;
        gameThread = new Thread(this, "LedgerOfVeyr-Loop");
        gameThread.start();
    }

    public void shutdown() {
        gameThread = null;
        sound.shutdown();
    }

    @Override
    public void run() {
        double drawInterval = 1_000_000_000.0 / FPS;
        long lastTime = System.nanoTime();
        double accumulator = 0;

        while (gameThread != null) {
            long now = System.nanoTime();
            // Cap frame delta at 80ms & accumulator at 3 ticks so OS focus/drag hiccups NEVER stall or fast-forward!
            double elapsed = Math.min(now - lastTime, 80_000_000.0);
            lastTime = now;
            accumulator = Math.min(accumulator + elapsed / drawInterval, 3.0);

            while (accumulator >= 1.0) {
                update(1f / FPS);
                accumulator -= 1.0;
            }
            repaint();

            try {
                Thread.sleep(4);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void update(float dt) {
        timeSec += dt;
        if (state != GameState.TITLE && state != GameState.CLASS_SELECT && state != GameState.ENDING && story != null) {
            playtimeAccum += dt;
            if (playtimeAccum >= 1.0f) {
                long secs = (long) playtimeAccum;
                story.playtimeSec += secs;
                playtimeAccum -= secs;
            }
        }
        if (arrivalTimer > 0f) arrivalTimer = Math.max(0f, arrivalTimer - dt);
        if (toastTimer > 0f) toastTimer = Math.max(0f, toastTimer - dt);
        if (wildGraceTimer > 0f) wildGraceTimer = Math.max(0f, wildGraceTimer - dt);
        if (warpCooldown > 0f) warpCooldown = Math.max(0f, warpCooldown - dt);
        particles.update(dt, SCREEN_W, SCREEN_H);

        if (keyH.consumeFullscreen()) toggleFullscreen();
        if (keyH.consumeMute()) sound.toggleMute();
        if (keyH.consumeReducedMotion()) SpringValue.reducedMotion = !SpringValue.reducedMotion;
        if (keyH.consumeLang()) {
            Loc.toggle();
            sound.playSfx("confirm");
            if (state == GameState.PLAY) {
                showToast(Loc.isThai() ? "เปลี่ยนภาษาเป็น: ไทย (TH)" : "Language: English (EN)");
            }
        }

        if (transition.isActive()) {
            transition.update(dt);
            keyH.clearEdgeTriggers();
            return;
        }

        // Global [H] Dialogue History Overlay during PLAY or DIALOGUE
        if (historyOverlayOpen) {
            int maxIdx = Math.max(0, dialogueLog.size() - 1);
            if (keyH.consumeUp()) {
                historyScroll = Math.max(0, historyScroll - 1);
                sound.playSfx("click");
            } else if (keyH.consumeDown()) {
                historyScroll = Math.min(maxIdx, historyScroll + 1);
                sound.playSfx("click");
            } else if (keyH.consumeHistory() || keyH.consumeEsc()) {
                historyOverlayOpen = false;
                keyH.clearEdgeTriggers();
                sound.playSfx("cancel");
            }
            return;
        }
        if ((state == GameState.PLAY || state == GameState.DIALOGUE) && keyH.consumeHistory()) {
            historyOverlayOpen = true;
            historyScroll = 0;
            sound.playSfx("page");
            return;
        }

        switch (state) {
            case TITLE -> updateTitle(dt);
            case CLASS_SELECT -> updateClassSelect();
            case CUTSCENE -> updateCutscene(dt);
            case PLAY -> updatePlay(dt);
            case DIALOGUE -> updateDialogue(dt);
            case WORLD_MAP -> updateWorldMap();
            case BATTLE -> updateBattle(dt);
            case STATUS -> updateStatus();
            case ENDING -> updateEnding();
        }
    }

    private void updateTitle(float dt) {
        titleUI.update(dt);
        boolean hasSave = SaveManager.hasSave();
        int count = hasSave ? 5 : 4;
        if (titleUI.titleCursor >= count) titleUI.titleCursor = 0;

        if (keyH.consumeUp()) {
            titleUI.titleCursor = (titleUI.titleCursor + count - 1) % count;
            sound.playSfx("click");
        } else if (keyH.consumeDown()) {
            titleUI.titleCursor = (titleUI.titleCursor + 1) % count;
            sound.playSfx("click");
        } else if (hasSave && titleUI.titleCursor == 0 && keyH.consumeLeft()) {
            titleUI.continueSlot = titleUI.continueSlot <= SaveManager.AUTOSAVE_SLOT ? SaveManager.SLOT_COUNT : (titleUI.continueSlot - 1);
            sound.playSfx("click");
        } else if (hasSave && titleUI.titleCursor == 0 && keyH.consumeRight()) {
            titleUI.continueSlot = titleUI.continueSlot >= SaveManager.SLOT_COUNT ? SaveManager.AUTOSAVE_SLOT : (titleUI.continueSlot + 1);
            sound.playSfx("click");
        }
        if (keyH.consumeConfirm()) {
            sound.playSfx("confirm");
            int idx = hasSave ? titleUI.titleCursor : (titleUI.titleCursor + 1);
            switch (idx) {
                case 0 -> {
                    if (!loadSavedJourney(titleUI.continueSlot)) sound.playSfx("denied");
                }
                case 1 -> {
                    titleUI.pickingDifficulty = false;
                    state = GameState.CLASS_SELECT;
                }
                case 2 -> toggleFullscreen();
                case 3 -> Loc.toggle();
                default -> {
                    shutdown();
                    System.exit(0);
                }
            }
        }
    }

    private void updateClassSelect() {
        if (!titleUI.pickingDifficulty) {
            if (keyH.consumeUp()) {
                titleUI.classCursor = (titleUI.classCursor + 2) % 3;
                sound.playSfx("click");
            } else if (keyH.consumeDown()) {
                titleUI.classCursor = (titleUI.classCursor + 1) % 3;
                sound.playSfx("click");
            } else if (keyH.consumeConfirm()) {
                titleUI.pickingDifficulty = true;
                sound.playSfx("confirm");
            } else if (keyH.consumeEsc()) {
                state = GameState.TITLE;
                sound.playSfx("click");
            }
        } else {
            if (keyH.consumeUp()) {
                titleUI.diffCursor = (titleUI.diffCursor + 2) % 3;
                sound.playSfx("click");
            } else if (keyH.consumeDown()) {
                titleUI.diffCursor = (titleUI.diffCursor + 1) % 3;
                sound.playSfx("click");
            } else if (keyH.consumeEsc()) {
                titleUI.pickingDifficulty = false;
                sound.playSfx("click");
            } else if (keyH.consumeConfirm()) {
                sound.playSfx("confirm");
                maps = MapFactory.createAllMaps();
                story = new StoryState();
                dialogueLog.clear();
                player = new Player();
                player.applyClass(PlayerClass.values()[titleUI.classCursor]);
                difficulty = Difficulty.values()[titleUI.diffCursor];
                placePlayerAt(MapId.LOWLAND_PIER, maps.get(MapId.LOWLAND_PIER).spawnCol, maps.get(MapId.LOWLAND_PIER).spawnRow);
                transition.start(Loc.cutsceneTitle("cutscene_01", "Act I — The Tally Coin"), () -> playCutscene(CutsceneData.act1TallyCoin(), () -> {
                    state = GameState.PLAY;
                    arrivalTimer = 3.8f;
                    sound.playMusic(currentMapId.bgmTrack);
                }));
            }
        }
    }

    private void playCutscene(CutsceneData data, Runnable onDone) {
        story.seenCutscenes.add(data.id);
        cutsceneUI.start(data);
        afterCutsceneAction = onDone;
        state = GameState.CUTSCENE;
        sound.playMusic(data.bgmTrack);
        if (data != null && !data.captions.isEmpty()) {
            dialogueLog.record(Loc.cutsceneTitle(data.id, data.title),
                Loc.cutsceneCaption(data.id, 0, data.captions.get(0)), currentMapId);
        }
    }

    private void updateCutscene(float dt) {
        cutsceneUI.update(dt);
        if (keyH.consumeEsc()) {
            finishCutscene();
        } else if (keyH.consumeConfirm()) {
            sound.playSfx("click");
            if (!cutsceneUI.advance()) finishCutscene();
            else if (cutsceneUI.data != null && cutsceneUI.captionIndex < cutsceneUI.data.captions.size()) {
                dialogueLog.record(Loc.cutsceneTitle(cutsceneUI.data.id, cutsceneUI.data.title),
                    Loc.cutsceneCaption(cutsceneUI.data.id, cutsceneUI.captionIndex, cutsceneUI.data.captions.get(cutsceneUI.captionIndex)),
                    currentMapId);
            }
        }
    }

    private void finishCutscene() {
        keyH.clearEdgeTriggers();
        Runnable r = afterCutsceneAction;
        afterCutsceneAction = null;
        if (r != null) r.run();
        else state = GameState.PLAY;
    }

    private void updatePlay(float dt) {
        GameMap map = maps.get(currentMapId);

        if (keyH.consumeMap()) {
            worldMapUI.syncToCurrent(currentMapId);
            state = GameState.WORLD_MAP;
            sound.playSfx("click");
            return;
        }
        if (keyH.consumeStatus() || keyH.consumeEsc()) {
            statusUI.openDefault();
            menuToast = "";
            state = GameState.STATUS;
            sound.playSfx("confirm");
            return;
        }

        // Smooth dt-normalized 8-direction sub-pixel movement with axis-separated wall sliding & distance-locked gait!
        float inX = (keyH.right ? 1f : 0f) - (keyH.left ? 1f : 0f);
        float inY = (keyH.down ? 1f : 0f) - (keyH.up ? 1f : 0f);
        player.moving = false;
        if (inX != 0f || inY != 0f) {
            if (inX != 0f && inY != 0f) {
                inX *= 0.70710678f;
                inY *= 0.70710678f;
            }
            if (Math.abs(inX) >= Math.abs(inY)) {
                player.direction = (inX < 0f) ? Direction.LEFT : Direction.RIGHT;
            } else {
                player.direction = (inY < 0f) ? Direction.UP : Direction.DOWN;
            }

            float clampedDt = Math.min(0.05f, Math.max(0f, dt));
            float moveStep = 212f * clampedDt; // smooth 212 px/s regardless of framerate jitter!
            float oldFx = player.fx, oldFy = player.fy;

            if (inX != 0f) {
                float candFx = player.fx + inX * moveStep;
                if (cChecker.canOccupy(player, Math.round(candFx), player.worldY, map)) {
                    player.fx = candFx;
                    player.worldX = Math.round(player.fx);
                } else {
                    player.fx = player.worldX;
                }
            }
            if (inY != 0f) {
                float candFy = player.fy + inY * moveStep;
                if (cChecker.canOccupy(player, player.worldX, Math.round(candFy), map)) {
                    player.fy = candFy;
                    player.worldY = Math.round(player.fy);
                } else {
                    player.fy = player.worldY;
                }
            }

            float movedDist = (float) Math.hypot(player.fx - oldFx, player.fy - oldFy);
            if (movedDist > 0.05f) {
                player.moving = true;
                int prevBeat = ((int) player.walkPhase) & 7;
                // Natural JRPG stride cadence: 1 full 2-step cycle every ~92px (~1.9 tiles)
                player.walkPhase += movedDist / 11.5f;
                player.walkRad += movedDist * 0.145f;
                int curBeat = ((int) player.walkPhase) & 7;
                // Sync footstep audio right to boot-plant contact frames (0 and 4)!
                if (curBeat != prevBeat && (curBeat == 0 || curBeat == 4) && stepSfxTimer <= 0f) {
                    sound.playSfx("step");
                    stepSfxTimer = 0.24f;
                }
            }
        }
        // Continuous 60 FPS kinematic blending for Bram (smooth Idle<->Walk ramp & smooth Left<->Right turn-flip!)
        float pDt = Math.min(0.05f, Math.max(0f, dt));
        float pTargetBlend = player.moving ? 1f : 0f;
        if (player.moveBlend < pTargetBlend) player.moveBlend = Math.min(pTargetBlend, player.moveBlend + 8.5f * pDt);
        else if (player.moveBlend > pTargetBlend) player.moveBlend = Math.max(pTargetBlend, player.moveBlend - 8.0f * pDt);
        float pTargetFace = (player.direction == Direction.LEFT) ? -1f : 1f;
        if (player.facingScaleX < pTargetFace) player.facingScaleX = Math.min(pTargetFace, player.facingScaleX + 24.0f * pDt);
        else if (player.facingScaleX > pTargetFace) player.facingScaleX = Math.max(pTargetFace, player.facingScaleX - 24.0f * pDt);
        if (stepSfxTimer > 0f) stepSfxTimer = Math.max(0f, stepSfxTimer - dt);

        // Living world: townsfolk gently stroll work zones & regional foes patrol choke points!
        for (NPC n : map.npcs) {
            n.updateWander(dt, map, player, MapFactory.TILE);
        }

        if (keyH.consumeConfirm()) {
            NPC nearNpc = cChecker.findFacingOrNearbyNpc(player, map);
            if (nearNpc != null) {
                startDialogue(nearNpc);
                return;
            }
            int col = player.tileCol(MapFactory.TILE);
            int row = player.tileRow(MapFactory.TILE);
            GameMap.SavePoint nearSave = map.findNearbySavePoint(col, row);
            if (nearSave != null) {
                player.stats.fullRestore();
                boolean ok = SaveManager.save(activeSaveSlot, currentMapId, player, story, difficulty, dialogueLog);
                sound.playSfx(ok ? "save_chime" : "denied");
                String slotTag = String.format("%02d", activeSaveSlot);
                showToast(ok ? Loc.t("Saved Ledger Slot " + slotTag + " & Wounds Rested", "บันทึกสมุดช่อง " + slotTag + " และพักฟื้นเต็มแล้ว")
                             : Loc.t("Could not write journal file.", "ไม่สามารถเขียนไฟล์บันทึกได้"));
                return;
            }
            GameMap.WorldClue nearClue = map.findNearbyClue(col, row);
            if (nearClue != null) {
                story.discoverClue(nearClue.id, nearClue.journalSummary);
                activeNpcId = null;
                List<DialogueNode> clueNodes = new java.util.ArrayList<>();
                DialogueNode clueNode = new DialogueNode(
                    Loc.clueTitle(nearClue.id, nearClue.title),
                    Loc.clueInspect(nearClue.id, nearClue.inspectText), null);
                clueNodes.add(clueNode);
                String clsNote = StoryDataLoader.clueClassVoice(nearClue.id, player.playerClass);
                if (clsNote != null && !clsNote.isBlank()) {
                    clueNodes.add(new DialogueNode(Loc.t("Bram", "บราม"), clsNote, null));
                }
                dialogueUI.start(clueNodes);
                dialogueLog.record(clueNode.speaker, clueNode.text, currentMapId);
                state = GameState.DIALOGUE;
                sound.playSfx("confirm");
                return;
            }
            if (warpCooldown <= 0f) {
                Waypoint wp = map.findNearbyWaypoint(col, row, player.direction);
                if (wp != null) handleWaypoint(wp);
            }
        }
    }

    private void handleWaypoint(Waypoint wp) {
        if (wp.targetMap == null) {
            worldMapUI.syncToCurrent(currentMapId);
            state = GameState.WORLD_MAP;
            sound.playSfx("confirm");
            return;
        }
        if (wp.requiresUnlock && !story.unlockedMaps.contains(wp.targetMap)) {
            sound.playSfx("denied");
            dialogueUI.start(List.of(new DialogueNode(Loc.t("Frost-Weir Seal", "ผนึกประตูน้ำเหมันต์"),
                Loc.t("Frozen mist and iron ward bars seal the pass toward " + wp.label + ". Settle what holds this checkpoint first.",
                      "ไอหมอกเยือกแข็งและลูกกรงเหล็กปิดทางสู่ " + Loc.waypointName(wp.label) + " ไว้ ต้องสะสางผู้คุมด่านนี้ให้เรียบร้อยก่อน"), null)));
            activeNpcId = null;
            state = GameState.DIALOGUE;
            return;
        }
        travelToMap(wp.targetMap, wp.targetCol, wp.targetRow);
    }

    private void travelToMap(MapId target, int col, int row) {
        sound.playSfx("confirm");
        wildStepPixels = 0;
        wildGraceTimer = 1.6f;
        transition.start(Loc.mapTitle(target), () -> {
            placePlayerAt(target, col, row);
            SaveManager.saveAutosave(target, player, story, difficulty, dialogueLog);
            if (target == MapId.GORGE_BRIDGE && !story.seenCutscenes.contains("cutscene_02")) {
                playCutscene(CutsceneData.act1GorgeBridge(), () -> {
                    state = GameState.PLAY;
                    arrivalTimer = 3.8f;
                    sound.playMusic(target.bgmTrack);
                });
            } else if (target == MapId.VEYR_KEEP && !story.seenCutscenes.contains("cutscene_03")) {
                playCutscene(CutsceneData.act3MissingPage(), () -> {
                    state = GameState.PLAY;
                    arrivalTimer = 3.8f;
                    sound.playMusic(target.bgmTrack);
                });
            } else if (target == MapId.SLUICE_BRIDGE && !story.seenCutscenes.contains("cutscene_04")) {
                playCutscene(CutsceneData.act4SluiceBridge(), () -> {
                    state = GameState.PLAY;
                    arrivalTimer = 3.8f;
                    sound.playMusic(target.bgmTrack);
                });
            } else {
                state = GameState.PLAY;
                arrivalTimer = 3.8f;
                sound.playMusic(target.bgmTrack);
            }
        });
    }

    private void placePlayerAt(MapId target, int col, int row) {
        currentMapId = target;
        player.setPosition(col * MapFactory.TILE, row * MapFactory.TILE);
        player.walkPhase = 0f;
        player.direction = target.interiorRoom ? Direction.UP : Direction.DOWN;
        warpCooldown = 0.40f;
        keyH.clearEdgeTriggers();
        syncAmbienceForMap(target);
    }

    private void startDialogue(NPC npc) {
        npc.haltForDialogue(player.worldX, player.worldY);
        activeNpcId = npc.id;
        List<DialogueNode> lines = StoryScript.buildNpcDialogue(npc.id, player, story);
        dialogueUI.start(lines);
        state = GameState.DIALOGUE;
        DialogueNode first = dialogueUI.current();
        if (first != null) {
            dialogueLog.record(first.speaker, first.text, currentMapId);
            if (first.voiceKey != null) sound.playVoice(first.voiceKey);
        }
    }

    private void updateDialogue(float dt) {
        dialogueUI.update(dt);
        keyH.consumeMap();
        keyH.consumeStatus();
        keyH.consumeEsc();
        DialogueNode cur = dialogueUI.current();
        if (cur == null) {
            sound.stopVoice();
            keyH.clearEdgeTriggers();
            state = GameState.PLAY;
            return;
        }

        if (cur.choices != null && dialogueUI.isFullyRevealed()) {
            if (keyH.consumeUp() || keyH.consumeDown()) {
                dialogueUI.choiceCursor = (dialogueUI.choiceCursor + 1) % cur.choices.length;
                sound.playSfx("click");
            }
        }

        if (keyH.consumeConfirm()) {
            if (!dialogueUI.isFullyRevealed()) {
                dialogueUI.finishReveal();
                return;
            }
            if (cur.choices != null && "soren_final".equals(activeNpcId)) {
                if (dialogueUI.choiceCursor == 0) {
                    story.confessedBlankPage = true;
                    player.honestyScore += 3;
                    player.adjustCalm(+8);
                }
            }
            if (cur.healsPlayer) player.stats.fullRestore();
            if (cur.grantsSalve) player.salves++;
            if (cur.triggersPromotion) {
                int targetTier = story.resolvedBossCount() >= 3 ? 3 : 2;
                player.promoteIfEligible(targetTier);
                sound.playSfx("chime");
            }
            if (cur.unlocksClearing) story.unlockSluiceBridge();

            String launchEnemy = cur.combatEnemyId;
            boolean launchEnding = cur.triggersEnding;

            if (dialogueUI.advance()) {
                DialogueNode next = dialogueUI.current();
                if (next != null) dialogueLog.record(next.speaker, next.text, currentMapId);
                if (next != null && next.voiceKey != null) sound.playVoice(next.voiceKey);
                else {
                    sound.stopVoice();
                    sound.playSfx("click");
                }
            } else if (launchEnemy != null) {
                sound.stopVoice();
                startBattle(launchEnemy, false);
            } else if (launchEnding) {
                sound.stopVoice();
                triggerEnding();
            } else {
                sound.stopVoice();
                keyH.clearEdgeTriggers();
                state = GameState.PLAY;
            }
        }
    }

    private void updateWorldMap() {
        if (keyH.consumeUp()) {
            worldMapUI.cursor = (worldMapUI.cursor + WorldMapData.ORDERED_NODES.size() - 1) % WorldMapData.ORDERED_NODES.size();
            sound.playSfx("click");
        } else if (keyH.consumeDown()) {
            worldMapUI.cursor = (worldMapUI.cursor + 1) % WorldMapData.ORDERED_NODES.size();
            sound.playSfx("click");
        } else if (keyH.consumeEsc() || keyH.consumeMap()) {
            state = GameState.PLAY;
            sound.playSfx("click");
        } else if (keyH.consumeConfirm()) {
            MapId dest = worldMapUI.selectedMap();
            if (!story.unlockedMaps.contains(dest)) {
                sound.playSfx("denied");
                return;
            }
            if (dest == currentMapId) {
                state = GameState.PLAY;
                sound.playSfx("click");
                return;
            }
            GameMap m = maps.get(dest);
            travelToMap(dest, m.spawnCol, m.spawnRow);
        }
    }

    private void startBattle(String enemyId, boolean wildBrush) {
        EnemyUnit enemy = StoryScript.createEnemy(enemyId);
        combat = new CombatEngine(player, enemy, difficulty, !enemy.humanBoss, wildBrush, story.journalClues.keySet());
        atlas.vfx.clearActive();
        battleUI.resetForBattle();
        String track = ("soren".equals(enemyId) || "marta".equals(enemyId) || "dain".equals(enemyId))
            ? "waltz" : "battle";
        transition.start(Loc.enemyName(enemy.id, enemy.name) + " — " + Loc.enemyTitle(enemy.id, enemy.title), () -> {
            state = GameState.BATTLE;
            sound.playMusic(track);
            sound.setBattleTension(combat.tensionLevel());
            sound.playSfx("whoosh");
        });
    }

    private void updateBattle(float dt) {
        battleUI.update(dt);
        combat.update(dt);
        atlas.vfx.update(dt);
        sound.setBattleTension(combat.tensionLevel());

        for (CombatEngine.VfxTrigger vt : combat.consumePendingVfx()) {
            int cx = vt.shieldFront ? (vt.onSelf ? 726 : 390) : (vt.onSelf ? 780 : 316);
            int cy = vt.headEmote ? 330 : (vt.shieldFront ? 418 : (vt.groundAnchored ? 454 : (vt.onSelf ? 398 : 394)));
            if (vt.projectile) {
                int startX = vt.onSelf ? 364 : 716;
                int startY = 396;
                atlas.vfx.spawnProjectile(vt.clipId, startX, startY, cx, cy, 0.36f, vt.scale, vt.flipX);
            } else {
                atlas.vfx.spawn(vt.clipId, cx, cy, vt.scale, vt.flipX);
            }
        }

        String sfx = combat.consumeSfx();
        if (sfx != null) sound.playSfx(sfx);
        String talkAudio = combat.consumeTalkAudio();
        if (talkAudio != null) sound.playSfx(talkAudio);
        if (combat.enemy.humanBoss && combat.enemyBark != null && !combat.enemyBark.isBlank()
            && !combat.enemyBark.equals(lastLoggedBark)) {
            lastLoggedBark = combat.enemyBark;
            dialogueLog.record(Loc.enemyName(combat.enemy.id, combat.enemy.name), combat.enemyBark, currentMapId);
        }

        if (combat.phase == CombatEngine.Phase.VICTORY_KILL || combat.phase == CombatEngine.Phase.VICTORY_MERCY) {
            if (keyH.consumeConfirm()) concludeBattleVictory(combat.phase == CombatEngine.Phase.VICTORY_MERCY);
            return;
        }
        if (combat.phase == CombatEngine.Phase.FLED) {
            if (keyH.consumeConfirm()) {
                wildGraceTimer = 2.6f;
                wildStepPixels = 0;
                sound.setBattleTension(0f);
                transition.start(Loc.mapTitle(currentMapId), () -> {
                    state = GameState.PLAY;
                    sound.playMusic(currentMapId.bgmTrack);
                });
            }
            return;
        }
        if (combat.phase == CombatEngine.Phase.DEFEAT) {
            if (keyH.consumeConfirm()) {
                player.stats.fullRestore();
                sound.setBattleTension(0f);
                GameMap pier = maps.get(MapId.LOWLAND_PIER);
                travelToMap(MapId.LOWLAND_PIER, pier.spawnCol, pier.spawnRow);
            }
            return;
        }

        if (combat.phase == CombatEngine.Phase.SPEAK_CHOICE) {
            if (keyH.consumeUp()) {
                battleUI.speakCursor = (battleUI.speakCursor + 2) % 3;
                sound.playSfx("click");
            } else if (keyH.consumeDown()) {
                battleUI.speakCursor = (battleUI.speakCursor + 1) % 3;
                sound.playSfx("click");
            } else if (keyH.consumeEsc()) {
                combat.cancelTalkChoices();
                battleUI.speakCursor = 0;
            } else if (keyH.consumeConfirm()) {
                combat.doSpeakChoice(battleUI.speakCursor);
                battleUI.speakCursor = 0;
                battleUI.subMenu = BattleUI.SubMenu.ROOT;
            }
            return;
        }

        if (combat.phase != CombatEngine.Phase.PLAYER_MENU) {
            // Allow manual Perfect Brace timing input during Guard when enemy closes in!
            if (combat.phase == CombatEngine.Phase.ENEMY_ANIM && combat.playerEnduring && keyH.consumeConfirm()) {
                if (combat.attemptManualBrace()) sound.playSfx("brace_deflect");
            } else {
                keyH.clearEdgeTriggers();
            }
            return;
        }

        switch (battleUI.subMenu) {
            case ROOT -> {
                if (keyH.consumeUp()) {
                    battleUI.rootCursor = (battleUI.rootCursor + 3) % 4;
                    sound.playSfx("click");
                } else if (keyH.consumeDown()) {
                    battleUI.rootCursor = (battleUI.rootCursor + 1) % 4;
                    sound.playSfx("click");
                } else if (keyH.consumeConfirm()) {
                    switch (battleUI.rootCursor) {
                        case 0 -> combat.doBladeStrike();
                        case 1 -> {
                            if (combat.enemy.canLayArms()) combat.doLayArms();
                            else {
                                battleUI.speakCursor = 0;
                                combat.openTalkChoices();
                            }
                        }
                        case 2 -> {
                            battleUI.subMenu = BattleUI.SubMenu.SKILLS;
                            battleUI.subCursor = 0;
                            sound.playSfx("confirm");
                        }
                        case 3 -> {
                            battleUI.subMenu = BattleUI.SubMenu.GUARD_HEAL;
                            battleUI.subCursor = 0;
                            sound.playSfx("confirm");
                        }
                    }
                }
            }
            case GUARD_HEAL -> {
                int optCount = combat.canFlee ? 3 : 2;
                if (keyH.consumeUp()) {
                    battleUI.subCursor = (battleUI.subCursor + optCount - 1) % optCount;
                    sound.playSfx("click");
                } else if (keyH.consumeDown()) {
                    battleUI.subCursor = (battleUI.subCursor + 1) % optCount;
                    sound.playSfx("click");
                } else if (keyH.consumeEsc()) {
                    battleUI.subMenu = BattleUI.SubMenu.ROOT;
                    sound.playSfx("cancel");
                } else if (keyH.consumeConfirm()) {
                    if (battleUI.subCursor == 0) {
                        combat.doEndure();
                        battleUI.subMenu = BattleUI.SubMenu.ROOT;
                    } else if (battleUI.subCursor == 1) {
                        if (combat.useSalve()) battleUI.subMenu = BattleUI.SubMenu.ROOT;
                    } else if (battleUI.subCursor == 2 && combat.canFlee) {
                        combat.doFlee();
                        battleUI.subMenu = BattleUI.SubMenu.ROOT;
                    }
                }
            }
            case SKILLS -> {
                List<Skill> skills = combat.getPlayerSkills();
                int count = skills.size();
                if (keyH.consumeUp()) {
                    battleUI.subCursor = (battleUI.subCursor + count - 1) % count;
                    sound.playSfx("click");
                } else if (keyH.consumeDown()) {
                    battleUI.subCursor = (battleUI.subCursor + 1) % count;
                    sound.playSfx("click");
                } else if (keyH.consumeEsc()) {
                    battleUI.subMenu = BattleUI.SubMenu.ROOT;
                    sound.playSfx("cancel");
                } else if (keyH.consumeConfirm() && count > 0) {
                    if (combat.executeSkill(skills.get(battleUI.subCursor))) {
                        battleUI.subMenu = BattleUI.SubMenu.ROOT;
                    }
                }
            }
        }
    }

    private void concludeBattleVictory(boolean mercy) {
        sound.stopVoice();
        sound.setBattleTension(0f);
        story.spokenMemories.addAll(combat.triggeredButterflyTags);
        EnemyUnit e = combat.enemy;
        boolean leveled = player.stats.addXp(e.xpReward);

        // Snappy return from Tall Grass / Frost-Brush XP farming encounters!
        if (combat.wildEncounter) {
            wildGraceTimer = 2.6f;
            wildStepPixels = 0;
            boolean foundTonic = rng.nextInt(100) < 42;
            if (foundTonic) player.salves++;
            String eName = Loc.enemyName(e.id, e.name);
            String reward = (mercy ? Loc.t("Calmed ", "เกลี้ยกล่อม ") : Loc.t("Cleared ", "กำราบ ")) + eName
                + "  (+" + e.xpReward + " EXP"
                + (leveled ? Loc.t(" - LEVEL UP Lv.", " · เลเวลอัป Lv.") + player.stats.level + "!" : "")
                + (foundTonic ? Loc.t(" - +1 Tonic", " · +1 ยาแก้ไข้") : "") + ")";
            transition.start(Loc.mapTitle(currentMapId), () -> {
                state = GameState.PLAY;
                showToast(reward);
                sound.playMusic(currentMapId.bgmTrack);
            });
            return;
        }

        if (e.humanBoss) {
            story.resolveBoss(e.id, mercy);
            if (!mercy) removeNpcByEnemyId(e.id);
        } else {
            story.defeatedRoaming.add(e.id);
            removeNpcByEnemyId(e.id);
            if (mercy && ("gorge_prowler".equals(e.id) || "snow_marauder".equals(e.id))) {
                player.salves++;
            }
        }

        final List<DialogueNode> postLines = StoryScript.buildPostBattleDialogue(
            e.id, mercy, e.xpReward, leveled, player, story);
        SaveManager.saveAutosave(currentMapId, player, story, difficulty, dialogueLog);
        transition.start(Loc.mapTitle(currentMapId), () -> {
            sound.playMusic("soren".equals(e.id) ? "kalt" : currentMapId.bgmTrack);
            dialogueUI.start(postLines);
            activeNpcId = null;
            state = GameState.DIALOGUE;
            DialogueNode first = dialogueUI.current();
            if (first != null) {
                dialogueLog.record(first.speaker, first.text, currentMapId);
                if (first.voiceKey != null) sound.playVoice(first.voiceKey);
            }
        });
    }

    private void removeNpcByEnemyId(String enemyId) {
        GameMap map = maps.get(currentMapId);
        for (NPC n : map.npcs) {
            if (enemyId.equals(n.combatEnemyId)) n.removed = true;
        }
    }

    private void triggerEnding() {
        story.evaluateEnding(player.killCount, player.forceCount, player.calm, player.honestyScore);
        transition.start(Loc.t("Epilogue", "บทส่งท้าย"), () -> {
            state = GameState.ENDING;
            sound.playMusic(story.ending == EndingType.RULE_FOUR ? "kalt" : "pastoral");
        });
    }

    /**
     * Intuitive 2-Step JRPG Menu:
     *  - Left Column (!inSubPanel): [W/S] move tab, [Z / ENTER / SPACE] ENTER selected section, [X / ESC] close Menu.
     *  - Inside Section (inSubPanel): [W/S] move inside section, [Z / ENTER] activate/toggle, [X / ESC] back to Left Menu.
     */
    private void updateStatus() {
        if (!statusUI.inSubPanel) {
            if (keyH.consumeUp()) {
                statusUI.menuTab = (statusUI.menuTab + StatusUI.TAB_COUNT - 1) % StatusUI.TAB_COUNT;
                menuToast = "";
                sound.playSfx("click");
                return;
            }
            if (keyH.consumeDown()) {
                statusUI.menuTab = (statusUI.menuTab + 1) % StatusUI.TAB_COUNT;
                menuToast = "";
                sound.playSfx("click");
                return;
            }
            if (keyH.consumeConfirm()) {
                statusUI.inSubPanel = true;
                statusUI.subCursor = 0;
                menuToast = "";
                sound.playSfx("confirm");
                return;
            }
            if (keyH.consumeEsc() || keyH.consumeStatus()) {
                state = GameState.PLAY;
                sound.playSfx("cancel");
            }
            return;
        }

        // Inside Selected Menu Section!
        if (keyH.consumeEsc() || keyH.consumeStatus()) {
            statusUI.inSubPanel = false;
            menuToast = "";
            sound.playSfx("cancel");
            return;
        }

        int items = statusUI.subItemCount(player, story, dialogueLog);
        if (statusUI.menuTab == 6 && (keyH.consumeLeft() || keyH.consumeRight())) {
            statusUI.saveLoadModeIsLoad = !statusUI.saveLoadModeIsLoad;
            menuToast = "";
            sound.playSfx("click");
            return;
        }
        if (items > 1) {
            if (keyH.consumeUp()) {
                statusUI.subCursor = (statusUI.subCursor + items - 1) % items;
                sound.playSfx("click");
                return;
            }
            if (keyH.consumeDown()) {
                statusUI.subCursor = (statusUI.subCursor + 1) % items;
                sound.playSfx("click");
                return;
            }
        }

        if (keyH.consumeConfirm()) {
            switch (statusUI.menuTab) {
                case 0 -> { // Fast travel directly from World Map list!
                    MapId dest = WorldMapData.ORDERED_NODES.get(statusUI.subCursor);
                    if (!story.unlockedMaps.contains(dest)) {
                        sound.playSfx("denied");
                    } else if (dest == currentMapId) {
                        statusUI.inSubPanel = false;
                        state = GameState.PLAY;
                        sound.playSfx("click");
                    } else {
                        GameMap m = maps.get(dest);
                        statusUI.inSubPanel = false;
                        travelToMap(dest, m.spawnCol, m.spawnRow);
                    }
                }
                case 5 -> { // Promotion
                    int eligibleTier = story.resolvedBossCount() >= 3 ? 3 : (story.resolvedBossCount() >= 1 ? 2 : 1);
                    if (eligibleTier > player.classTier) {
                        player.promoteIfEligible(eligibleTier);
                        sound.playSfx("chime");
                    } else {
                        sound.playSfx("denied");
                    }
                }
                case 6 -> { // Autosave (0) + 5 Manual Save / Load Ledger Slots (1..5)
                    int slot = statusUI.subCursor;
                    String slotTag = (slot == SaveManager.AUTOSAVE_SLOT) ? "AUTO" : String.format("%02d", slot);
                    if (!statusUI.saveLoadModeIsLoad) {
                        if (slot == SaveManager.AUTOSAVE_SLOT) {
                            menuToast = Loc.t("Autosave updates automatically — choose Slot 01..05 to save.",
                                              "ช่องออโต้เซฟบันทึกอัตโนมัติ — เลือกช่อง 01..05 เพื่อบันทึกเอง");
                            sound.playSfx("denied");
                        } else {
                            boolean ok = SaveManager.save(slot, currentMapId, player, story, difficulty, dialogueLog);
                            if (ok) activeSaveSlot = slot;
                            menuToast = ok ? Loc.t("Saved cleanly to Ledger Slot " + slotTag + "!", "บันทึกลงสมุดช่อง " + slotTag + " เรียบร้อย!")
                                           : Loc.t("Save failed.", "บันทึกไม่สำเร็จ");
                            sound.playSfx(ok ? "save_chime" : "denied");
                        }
                    } else {
                        SaveManager.SlotMeta meta = SaveManager.peekSlot(slot);
                        if (meta.corrupt) {
                            menuToast = Loc.t("Ledger Slot " + slotTag + " is corrupted.", "สมุดช่อง " + slotTag + " ไฟล์เสียหาย");
                            sound.playSfx("denied");
                        } else if (meta.occupied) {
                            statusUI.inSubPanel = false;
                            loadSavedJourney(slot);
                        } else {
                            menuToast = Loc.t("Ledger Slot " + slotTag + " is empty.", "สมุดช่อง " + slotTag + " ยังว่างอยู่");
                            sound.playSfx("denied");
                        }
                    }
                }
                case 7 -> { // Settings toggles
                    if (statusUI.subCursor == 0) toggleFullscreen();
                    else if (statusUI.subCursor == 1) sound.toggleMute();
                    else if (statusUI.subCursor == 2) SpringValue.reducedMotion = !SpringValue.reducedMotion;
                    else Loc.toggle();
                    sound.playSfx("confirm");
                }
                default -> {
                    // Read-only sections (Journal, History, Status, Skills): pressing Z steps neatly back out
                    statusUI.inSubPanel = false;
                    sound.playSfx("click");
                }
            }
        }
    }

    private void updateEnding() {
        if (keyH.consumeConfirm()) {
            transition.start(Loc.t("The Ledger of Veyr", "บันทึกบัญชีแห่งเวียร์"), this::initWorld);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D screen = (Graphics2D) g;
        screen.setColor(Theme.INK_BG);
        screen.fillRect(0, 0, getWidth(), getHeight());

        // 1. Render crisp native 1280x720 game frame into offscreen integer pixel buffer
        Graphics2D g2 = frameBuffer.createGraphics();
        g2.setColor(Theme.INK_BG);
        g2.fillRect(0, 0, SCREEN_W, SCREEN_H);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        GameState snapState = state;
        CombatEngine snapCombat = combat;
        MapId snapMap = currentMapId;

        switch (snapState) {
            case TITLE -> titleUI.drawTitle(g2, SCREEN_W, SCREEN_H, hd2d, maps.get(MapId.LOWLAND_PIER), particles, timeSec, sound.isMuted(), fullscreen);
            case CLASS_SELECT -> titleUI.drawClassSelect(g2, SCREEN_W, SCREEN_H, atlas, timeSec);
            case CUTSCENE -> cutsceneUI.draw(g2, SCREEN_W, SCREEN_H, atlas);
            case PLAY, DIALOGUE, STATUS -> {
                GameMap map = maps.get(snapMap);
                boolean veyrBarred = (story.bossOutcomes.get("voss") == StoryState.BossOutcome.KILLED || player.forceCount >= 3);
                hd2d.renderWorld(g2, map, player, particles, SCREEN_W, SCREEN_H, timeSec, true, player.coldness(), veyrBarred);
                int pCol = player.tileCol(MapFactory.TILE);
                int pRow = player.tileRow(MapFactory.TILE);
                if (snapState == GameState.PLAY) {
                    Waypoint nearWp = (warpCooldown <= 0f) ? map.findNearbyWaypoint(pCol, pRow, player.direction) : null;
                    GameMap.SavePoint nearSave = map.findNearbySavePoint(pCol, pRow);
                    NPC nearNpc = cChecker.findFacingOrNearbyNpc(player, map);
                    GameMap.WorldClue nearClue = map.findNearbyClue(pCol, pRow);
                    statusUI.drawOverworldHud(g2, SCREEN_W, SCREEN_H, map, player, difficulty, story,
                        nearWp, nearSave, nearNpc, nearClue, false,
                        toastText, toastTimer, atlas, timeSec, arrivalTimer, sound.isMuted());
                } else {
                    statusUI.drawOverworldHud(g2, SCREEN_W, SCREEN_H, map, player, difficulty, story,
                        null, null, null, null, false, "", 0f, atlas, timeSec, -1f, sound.isMuted());
                }
                if (snapState == GameState.DIALOGUE) dialogueUI.draw(g2, SCREEN_W, SCREEN_H, player.isForceRoute(), atlas, timeSec);
                if (snapState == GameState.STATUS) {
                    statusUI.drawStatusOverlay(g2, SCREEN_W, SCREEN_H, player, story, dialogueLog, activeSaveSlot,
                        difficulty, snapMap, atlas, timeSec, fullscreen, sound.isMuted(), menuToast);
                }
                if (historyOverlayOpen && (snapState == GameState.PLAY || snapState == GameState.DIALOGUE)) {
                    statusUI.drawHistoryOverlay(g2, SCREEN_W, SCREEN_H, dialogueLog, historyScroll);
                }
            }
            case WORLD_MAP -> worldMapUI.draw(g2, SCREEN_W, SCREEN_H, atlas.worldMapImg, snapMap, story, timeSec);
            case BATTLE -> {
                if (snapCombat != null) battleUI.draw(g2, SCREEN_W, SCREEN_H, snapCombat, snapMap, hd2d, atlas, particles, timeSec);
            }
            case ENDING -> statusUI.drawEnding(g2, SCREEN_W, SCREEN_H, story.ending, player, atlas);
        }

        transition.draw(g2, SCREEN_W, SCREEN_H);
        g2.dispose();

        // 2. Crisp HiDPI / 1080p / 1440p Scaling:
        //    - Exact integer multiple (1x 720p, 2x 1440p, 3x 4K): pure NEAREST_NEIGHBOR integer blit
        //    - Fractional fullscreen (e.g. 1.5x at 1920x1080): 2x integer-nearest offscreen stage -> smooth BILINEAR fit (zero uneven mixels!)
        double rawScale = Math.min(getWidth() / (double) SCREEN_W, getHeight() / (double) SCREEN_H);
        double nearestInt = Math.floor(rawScale);
        boolean exactInteger = (nearestInt >= 1.0 && Math.abs(rawScale - nearestInt) < 0.04);
        double finalScale = exactInteger ? nearestInt : rawScale;
        int dw = (int) Math.round(SCREEN_W * finalScale);
        int dh = (int) Math.round(SCREEN_H * finalScale);
        int ox = (getWidth() - dw) / 2;
        int oy = (getHeight() - dh) / 2;
        if (exactInteger) {
            screen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            screen.drawImage(frameBuffer, ox, oy, dw, dh, null);
        } else if (rawScale > 1.05 && rawScale < 2.0) {
            if (integerStageBuffer == null) {
                integerStageBuffer = new java.awt.image.BufferedImage(SCREEN_W * 2, SCREEN_H * 2, java.awt.image.BufferedImage.TYPE_INT_RGB);
            }
            Graphics2D up = integerStageBuffer.createGraphics();
            up.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            up.drawImage(frameBuffer, 0, 0, SCREEN_W * 2, SCREEN_H * 2, null);
            up.dispose();
            screen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            screen.drawImage(integerStageBuffer, ox, oy, dw, dh, null);
        } else {
            screen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            screen.drawImage(frameBuffer, ox, oy, dw, dh, null);
        }
    }
}
