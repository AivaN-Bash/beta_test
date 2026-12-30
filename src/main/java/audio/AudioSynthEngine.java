package audio;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sound.sampled.*;

/**
 * Warm, non-fatiguing 44.1kHz Stereo Felt-Piano & Medieval Chamber OST Engine:
 *  - Soft felt-hammer acoustic piano + Karplus-Strong Celtic harp + lush mellow cello
 *  - Natural breathing rests & low-pass warmth (zero piercing high-pitched sine beeps!)
 *  - Seamless 30ms loop crossfade + smooth 320ms track crossfade
 */
public final class AudioSynthEngine {
    private static final float SR = 44100f;
    private static final AudioFormat STEREO_16 = new AudioFormat(SR, 16, 2, true, false);
    private static final float BASE_GAIN_DB = -8.5f;
    private static final float DUCKED_GAIN_DB = -13.0f;
    private static final float AMB_GAIN_DB = -23.5f;
    private static final float TENSION_MAX_DB = -13.5f;
    private static final float MUTE_GAIN_DB = -80.0f;

    private final Map<String, byte[]> pcmCache = new ConcurrentHashMap<>();
    private final Thread duckerThread;
    private volatile Clip activeClip;
    private volatile Clip ambienceClip;
    private volatile Clip tensionClip;
    private volatile String currentTrack = "";
    private volatile String currentAmbience = "";
    private volatile float targetTension = 0f;
    private volatile boolean muted = false;
    private volatile boolean running = true;
    private volatile int requestToken = 0;
    private volatile int ambToken = 0;
    private volatile long duckUntilMs = 0L;
    private final AtomicBoolean tensionLoading = new AtomicBoolean(false);

    public AudioSynthEngine() {
        duckerThread = new Thread(() -> {
            float curGain = BASE_GAIN_DB;
            float curAmbGain = MUTE_GAIN_DB;
            float curTensionGain = MUTE_GAIN_DB;
            while (running) {
                boolean ramping = false;
                Clip c = activeClip;
                if (c != null && c.isOpen()) {
                    if (!c.isRunning()) {
                        applyGain(c, MUTE_GAIN_DB);
                        curGain = MUTE_GAIN_DB;
                        c.loop(Clip.LOOP_CONTINUOUSLY);
                    }
                    float target = muted ? MUTE_GAIN_DB
                        : ((System.currentTimeMillis() < duckUntilMs) ? DUCKED_GAIN_DB : BASE_GAIN_DB);
                    float diff = target - curGain;
                    if (Math.abs(diff) > 0.25f) {
                        float maxStep = (muted || curGain < -24f) ? 14.5f : 1.8f;
                        curGain += Math.max(-maxStep, Math.min(maxStep, diff));
                        ramping = true;
                    } else {
                        curGain = target;
                    }
                    applyGain(c, curGain);
                }

                // Smooth non-fatiguing Room Ambience layer (hearth crackle / gorge wind / river flow)
                Clip ac = ambienceClip;
                if (ac != null && ac.isOpen()) {
                    if (!ac.isRunning()) {
                        applyGain(ac, MUTE_GAIN_DB);
                        curAmbGain = MUTE_GAIN_DB;
                        ac.loop(Clip.LOOP_CONTINUOUSLY);
                    }
                    float aTarget = (muted || currentAmbience.isEmpty()) ? MUTE_GAIN_DB : AMB_GAIN_DB;
                    float aDiff = aTarget - curAmbGain;
                    if (Math.abs(aDiff) > 0.3f) {
                        float step = muted ? 14.5f : 2.8f;
                        curAmbGain += Math.max(-step, Math.min(step, aDiff));
                        ramping = true;
                    } else {
                        curAmbGain = aTarget;
                    }
                    applyGain(ac, curAmbGain);
                }

                // Adaptive Battle Low-String / Heartbeat Tension stem
                Clip tc = tensionClip;
                if (tc != null && tc.isOpen()) {
                    if (!tc.isRunning()) {
                        applyGain(tc, MUTE_GAIN_DB);
                        curTensionGain = MUTE_GAIN_DB;
                        tc.loop(Clip.LOOP_CONTINUOUSLY);
                    }
                    float tLevel = muted ? 0f : Math.max(0f, Math.min(1f, targetTension));
                    float tTarget = (tLevel <= 0.05f) ? MUTE_GAIN_DB
                        : (MUTE_GAIN_DB + (TENSION_MAX_DB - MUTE_GAIN_DB) * (0.48f + 0.52f * tLevel));
                    float tDiff = tTarget - curTensionGain;
                    if (Math.abs(tDiff) > 0.35f) {
                        float step = muted ? 14.5f : 2.4f;
                        curTensionGain += Math.max(-step, Math.min(step, tDiff));
                        ramping = true;
                    } else {
                        curTensionGain = tTarget;
                    }
                    applyGain(tc, curTensionGain);
                }
                try { Thread.sleep(ramping ? 2 : 28); } catch (InterruptedException e) { break; }
            }
        }, "OST-Ducker");
        duckerThread.setDaemon(true);
        duckerThread.start();
    }

    public boolean isDuckerAlive() {
        return running && duckerThread.isAlive();
    }

    public void setBattleTension(float level) {
        this.targetTension = Math.max(0f, Math.min(1f, level));
        if (this.targetTension > 0.08f && tensionClip == null && tensionLoading.compareAndSet(false, true)) {
            Thread tLoader = new Thread(() -> {
                try {
                    byte[] pcm = pcmCache.computeIfAbsent("amb_tension", k -> renderTensionStem());
                    synchronized (this) {
                        if (!running || tensionClip != null || pcm == null) return;
                        try {
                            Clip clip = AudioSystem.getClip();
                            clip.open(STEREO_16, pcm, 0, pcm.length);
                            applyGain(clip, MUTE_GAIN_DB);
                            clip.loop(Clip.LOOP_CONTINUOUSLY);
                            tensionClip = clip;
                        } catch (Exception ignored) {}
                    }
                } finally {
                    tensionLoading.set(false);
                }
            }, "OST-TensionStem");
            tLoader.setDaemon(true);
            tLoader.start();
        }
    }

    public void playAmbience(String envKey) {
        String key = (envKey == null) ? "" : envKey;
        if (key.equals(currentAmbience)) return;
        currentAmbience = key;
        final int token = ++ambToken;
        if (key.isEmpty()) return;

        Thread aLoader = new Thread(() -> {
            byte[] pcm = pcmCache.computeIfAbsent("amb_" + key, k -> renderAmbience(key));
            if (token != ambToken || !running || pcm == null) return;
            synchronized (this) {
                if (token != ambToken || !running) return;
                Clip old = ambienceClip;
                ambienceClip = null;
                if (old != null) fadeOutAndClose(old);
                try {
                    Clip clip = AudioSystem.getClip();
                    clip.open(STEREO_16, pcm, 0, pcm.length);
                    applyGain(clip, MUTE_GAIN_DB);
                    clip.loop(Clip.LOOP_CONTINUOUSLY);
                    ambienceClip = clip;
                } catch (Exception ignored) {}
            }
        }, "AMB-" + key);
        aLoader.setDaemon(true);
        aLoader.start();
    }

    public void duckFor(int millis) {
        long until = System.currentTimeMillis() + Math.max(150, millis);
        if (until > duckUntilMs) duckUntilMs = until;
    }

    public void setMuted(boolean muted) {
        // 100% non-blocking volatile flag — OST-Ducker applies clip stop/loop safely off the game thread!
        this.muted = muted;
    }

    public void playTrack(String trackName) {
        if (trackName == null || trackName.equals(currentTrack)) return;
        currentTrack = trackName;
        final int token = ++requestToken;

        Thread loader = new Thread(() -> {
            byte[] pcm = pcmCache.computeIfAbsent(trackName, this::renderTrack);
            if (token != requestToken) return;
            swapClipSmooth(pcm, token);
        }, "OST-" + trackName);
        loader.setDaemon(true);
        loader.start();
    }

    private synchronized void swapClipSmooth(byte[] pcm, int token) {
        if (token != requestToken || pcm == null) return;
        Clip old = activeClip;
        activeClip = null;
        if (old != null) fadeOutAndClose(old);
        if (token != requestToken) return;
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(STEREO_16, pcm, 0, pcm.length);
            applyGain(clip, MUTE_GAIN_DB);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            activeClip = clip;
        } catch (Exception ignored) {}
    }

    private void fadeOutAndClose(Clip c) {
        try {
            if (c.isRunning() && c.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl fc = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
                float start = fc.getValue();
                for (int i = 1; i <= 6; i++) {
                    applyGain(c, start - i * 4.5f);
                    Thread.sleep(18);
                }
            }
        } catch (Exception ignored) {}
        try { c.stop(); c.close(); } catch (Exception ignored) {}
    }

    private static void applyGain(Clip c, float db) {
        try {
            if (c != null && c.isOpen() && c.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl fc = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
                fc.setValue(Math.max(fc.getMinimum(), Math.min(fc.getMaximum(), db)));
            }
        } catch (Exception ignored) {}
    }

    public synchronized void close() {
        running = false;
        requestToken++;
        ambToken++;
        if (activeClip != null) {
            try { activeClip.stop(); activeClip.close(); } catch (Exception ignored) {}
            activeClip = null;
        }
        if (ambienceClip != null) {
            try { ambienceClip.stop(); ambienceClip.close(); } catch (Exception ignored) {}
            ambienceClip = null;
        }
        if (tensionClip != null) {
            try { tensionClip.stop(); tensionClip.close(); } catch (Exception ignored) {}
            tensionClip = null;
        }
        tensionLoading.set(false);
    }

    /** Soft non-fatiguing room & pass ambience loops (hearth crackle, alpine wind swells, lowland river flow). */
    private byte[] renderAmbience(String envKey) {
        double sec = 8.0;
        MixBuffer mix = new MixBuffer(sec);
        Random rng = new Random(envKey.hashCode() * 31L + 7);
        int n = mix.len;
        if ("hearth".equals(envKey)) {
            float lpL = 0f, lpR = 0f;
            for (int i = 0; i < n; i++) {
                float rumble = (rng.nextFloat() * 2f - 1f) * 0.14f;
                lpL = lpL * 0.965f + rumble * 0.035f;
                lpR = lpR * 0.965f + ((rng.nextFloat() * 2f - 1f) * 0.14f) * 0.035f;
                mix.left[i] = lpL;
                mix.right[i] = lpR;
            }
            // Gentle sparse warm wood crackles
            for (int c = 0; c < 18; c++) {
                int pos = rng.nextInt(Math.max(1, n - 400));
                float pan = rng.nextFloat() * 0.6f - 0.3f;
                float amp = 0.08f + rng.nextFloat() * 0.10f;
                for (int k = 0; k < 220; k++) {
                    float env = (float) Math.exp(-k / 36.0);
                    float pop = (rng.nextFloat() * 2f - 1f) * env * amp;
                    mix.addWrapped(pos + k, pop, pan);
                }
            }
        } else if ("wind".equals(envKey)) {
            float lpL = 0f, lpR = 0f;
            for (int i = 0; i < n; i++) {
                double t = i / (double) SR;
                float gust = 0.38f + 0.62f * (float) (0.5 + 0.5 * Math.sin(2 * Math.PI * (t / 4.0)));
                float nL = (rng.nextFloat() * 2f - 1f) * 0.32f * gust;
                float nR = (rng.nextFloat() * 2f - 1f) * 0.32f * gust;
                lpL = lpL * 0.955f + nL * 0.045f;
                lpR = lpR * 0.955f + nR * 0.045f;
                float howl = (float) Math.sin(2 * Math.PI * (168.0 + 26.0 * gust) * t) * 0.028f * gust;
                mix.left[i] = lpL + howl;
                mix.right[i] = lpR + howl * 0.85f;
            }
        } else { // "river" — soft lowland stream bed
            float lpL = 0f, lpR = 0f;
            for (int i = 0; i < n; i++) {
                double t = i / (double) SR;
                float swell = 0.78f + 0.22f * (float) Math.sin(2 * Math.PI * (t / 2.666));
                lpL = lpL * 0.92f + (rng.nextFloat() * 2f - 1f) * 0.16f * swell * 0.08f;
                lpR = lpR * 0.92f + (rng.nextFloat() * 2f - 1f) * 0.16f * swell * 0.08f;
                mix.left[i] = lpL;
                mix.right[i] = lpR;
            }
        }
        return mix.toPcm16();
    }

    /** Dynamic combat tension stem: deep cello D2 pulse + muted double-thump heartbeat ostinato. */
    private byte[] renderTensionStem() {
        double beat = 60.0 / 92.0;
        double sec = 4 * 4 * beat;
        MixBuffer mix = new MixBuffer(sec);
        int[] bass = {38, 38, 36, 33}; // D2 -> D2 -> C2 -> A1
        for (int bar = 0; bar < 4; bar++) {
            double bt = bar * 4 * beat;
            addWarmCello(mix, midiToHz(bass[bar]), bt, 4.05 * beat, 0.26f, -0.14f);
            addWarmCello(mix, midiToHz(bass[bar] + 7), bt + 2.0 * beat, 2.0 * beat, 0.14f, 0.14f);
            // Quiet heartbeat double-thump on beats 1 and 3
            addFrameDrum(mix, bt, 0.20f);
            addFrameDrum(mix, bt + 0.36 * beat, 0.12f);
            addFrameDrum(mix, bt + 2.0 * beat, 0.18f);
            addFrameDrum(mix, bt + 2.36 * beat, 0.11f);
        }
        applyWarmHall(mix, 0.24f);
        return mix.toPcm16();
    }

    private byte[] renderTrack(String name) {
        return switch (name) {
            case "pastoral" -> renderFrierenPastoral();
            case "mist" -> renderMistRoad();
            case "cave" -> renderSunkenCave();
            case "kalt" -> renderKaltLament();
            case "battle" -> renderChamberBattle();
            case "waltz" -> renderDarkWaltz();
            default -> renderFrierenPastoral();
        };
    }

    /**
     * HOPE TOWN / OPENING — Warm Felt Piano + Soft Celtic Harp + Mellow Cello (Frieren pastoral stillness).
     * Gentle breathing space between phrases so it feels soothing and cinematic indefinitely.
     */
    private byte[] renderFrierenPastoral() {
        double beat = 60.0 / 78.0;
        double totalSec = 12 * 4 * beat;
        MixBuffer mix = new MixBuffer(totalSec);

        int[][] chords = {
            {50, 57, 62, 64}, {48, 55, 60, 62}, {46, 53, 58, 60}, {45, 52, 57, 60},
            {50, 57, 62, 65}, {53, 60, 65, 67}, {55, 62, 67, 69}, {45, 52, 57, 64},
            {50, 57, 62, 64}, {48, 55, 60, 64}, {46, 53, 58, 62}, {45, 52, 57, 62}
        };

        // Warm middle-register felt-piano melody with quiet breathing rests
        double[][] piano = {
            {69, 0.0, 2.0}, {72, 2.0, 1.0}, {74, 3.0, 1.5},
            {72, 4.5, 1.5}, {69, 6.0, 2.0},
            {67, 8.5, 1.5}, {69, 10.0, 2.0},
            {64, 12.0, 3.0},
            {74, 16.0, 1.5}, {76, 17.5, 0.5}, {77, 18.0, 2.0},
            {76, 20.0, 1.5}, {74, 21.5, 0.5}, {72, 22.0, 2.0},
            {74, 24.0, 2.0}, {71, 26.0, 2.0},
            {69, 28.0, 3.5},
            // Quiet reflective 4-bar coda (harp + sparse piano resonance)
            {62, 32.0, 3.0}, {65, 36.0, 3.0}, {64, 40.0, 3.0}, {69, 44.0, 3.5}
        };

        for (int bar = 0; bar < 12; bar++) {
            double bt = bar * 4 * beat;
            int[] c = chords[bar];
            addWarmCello(mix, midiToHz(c[0] - 12), bt, 4.15 * beat, 0.24f, -0.22f);
            addWarmCello(mix, midiToHz(c[1]), bt, 4.10 * beat, 0.10f, 0.22f);
            // Soft unhurried harp quarter-eighth arpeggio
            addPluckedHarp(mix, midiToHz(c[0]), bt, 2.6 * beat, 0.24f, -0.30f);
            addPluckedHarp(mix, midiToHz(c[1]), bt + 0.5 * beat, 2.4 * beat, 0.20f, -0.10f);
            addPluckedHarp(mix, midiToHz(c[2]), bt + 1.0 * beat, 2.4 * beat, 0.22f, 0.12f);
            addPluckedHarp(mix, midiToHz(c[3]), bt + 2.0 * beat, 2.5 * beat, 0.20f, 0.28f);
            addPluckedHarp(mix, midiToHz(c[2]), bt + 3.0 * beat, 2.0 * beat, 0.16f, 0.05f);
        }
        for (double[] n : piano) {
            addFeltPiano(mix, midiToHz((int) n[0]), n[1] * beat, n[2] * beat * 1.35, 0.34f, 0.06f);
        }
        applyWarmHall(mix, 0.32f);
        return mix.toPcm16();
    }

    private byte[] renderMistRoad() {
        double beat = 60.0 / 68.0;
        double totalSec = 8 * 4 * beat;
        MixBuffer mix = new MixBuffer(totalSec);

        int[][] chords = {
            {45, 52, 57, 60}, {45, 52, 57, 59}, {41, 48, 53, 57}, {43, 50, 55, 59},
            {45, 52, 57, 60}, {48, 55, 60, 62}, {43, 50, 55, 57}, {40, 47, 52, 56}
        };
        double[][] melody = {
            {64, 0.5, 2.5}, {60, 3.0, 1.5}, {59, 4.5, 3.0},
            {57, 8.5, 2.5}, {60, 11.0, 1.5}, {59, 12.5, 3.0},
            {64, 16.5, 2.0}, {67, 18.5, 1.5}, {64, 20.0, 2.5},
            {62, 24.5, 2.5}, {59, 28.0, 3.5}
        };
        for (int bar = 0; bar < 8; bar++) {
            double bt = bar * 4 * beat;
            int[] c = chords[bar];
            addWarmCello(mix, midiToHz(c[0] - 12), bt, 4.15 * beat, 0.22f, 0f);
            addPluckedHarp(mix, midiToHz(c[0]), bt, 2.6 * beat, 0.22f, -0.28f);
            addPluckedHarp(mix, midiToHz(c[2]), bt + 1.5 * beat, 2.2 * beat, 0.19f, 0.22f);
            addPluckedHarp(mix, midiToHz(c[3]), bt + 3.0 * beat, 2.2 * beat, 0.17f, -0.10f);
        }
        for (double[] m : melody) addFeltPiano(mix, midiToHz((int) m[0]), m[1] * beat, m[2] * beat * 1.4, 0.30f, 0.08f);
        applyWarmHall(mix, 0.36f);
        return mix.toPcm16();
    }

    private byte[] renderSunkenCave() {
        double beat = 60.0 / 64.0;
        double totalSec = 8 * 4 * beat;
        MixBuffer mix = new MixBuffer(totalSec);
        int[] roots = {40, 40, 38, 38, 43, 41, 40, 38};
        int[] drops = {69, 64, 67, 62, 71, 69, 64, 61};
        for (int bar = 0; bar < 8; bar++) {
            double bt = bar * 4 * beat;
            addWarmCello(mix, midiToHz(roots[bar]), bt, 4.2 * beat, 0.24f, -0.18f);
            addWarmCello(mix, midiToHz(roots[bar] + 7), bt, 4.2 * beat, 0.12f, 0.18f);
            addFeltPiano(mix, midiToHz(drops[bar]), bt + 1.0 * beat, 3.2 * beat, 0.24f, (bar % 2 == 0) ? -0.25f : 0.25f);
        }
        applyWarmHall(mix, 0.44f);
        return mix.toPcm16();
    }

    private byte[] renderKaltLament() {
        double beat = 60.0 / 66.0;
        double totalSec = 8 * 4 * beat;
        MixBuffer mix = new MixBuffer(totalSec);
        addIronBell(mix, midiToHz(50), 0.0, 6.0 * beat, 0.18f, -0.15f);
        addIronBell(mix, midiToHz(45), 16.0 * beat, 6.0 * beat, 0.16f, 0.15f);
        int[][] pad = {{38, 50, 57}, {38, 50, 57}, {36, 48, 55}, {33, 45, 52},
                       {34, 46, 53}, {33, 45, 52}, {38, 50, 56}, {33, 45, 52}};
        double[][] mel = {{62, 1.0, 2.5}, {65, 3.5, 1.5}, {64, 5.0, 2.5}, {61, 9.0, 3.0},
                          {65, 17.0, 2.5}, {69, 19.5, 1.5}, {67, 21.0, 2.5}, {64, 25.0, 3.0}};
        for (int bar = 0; bar < 8; bar++) {
            double bt = bar * 4 * beat;
            for (int p : pad[bar]) addWarmCello(mix, midiToHz(p), bt, 4.15 * beat, 0.15f, 0f);
        }
        for (double[] m : mel) addFeltPiano(mix, midiToHz((int) m[0]), m[1] * beat, m[2] * beat * 1.4, 0.28f, 0.06f);
        applyWarmHall(mix, 0.42f);
        return mix.toPcm16();
    }

    private byte[] renderChamberBattle() {
        double beat = 60.0 / 112.0;
        double totalSec = 8 * 4 * beat;
        MixBuffer mix = new MixBuffer(totalSec);
        int[] roots = {50, 50, 48, 48, 46, 46, 45, 45};
        int[][] ost = {{57, 62, 65, 62}, {57, 62, 67, 62}, {55, 60, 64, 60}, {55, 60, 65, 60},
                       {53, 58, 62, 58}, {53, 58, 64, 58}, {52, 57, 61, 57}, {52, 57, 64, 57}};
        double[][] lead = {
            {69, 0.0, 1.5}, {72, 1.5, 0.5}, {70, 2.0, 1.0}, {69, 3.0, 1.0},
            {67, 4.0, 2.0}, {69, 6.0, 2.0},
            {70, 8.0, 1.5}, {69, 9.5, 0.5}, {67, 10.0, 2.0},
            {65, 12.0, 2.0}, {64, 14.0, 2.0},
            {69, 16.0, 1.5}, {74, 17.5, 1.5}, {72, 19.0, 1.0},
            {70, 20.0, 2.0}, {69, 22.0, 2.0},
            {70, 24.0, 1.5}, {69, 25.5, 0.5}, {68, 26.0, 2.0},
            {69, 28.0, 3.5}
        };
        for (int bar = 0; bar < 8; bar++) {
            double bt = bar * 4 * beat;
            addWarmCello(mix, midiToHz(roots[bar] - 12), bt, 2.0 * beat, 0.28f, -0.2f);
            addWarmCello(mix, midiToHz(roots[bar] - 12), bt + 2.0 * beat, 2.0 * beat, 0.24f, -0.2f);
            addFrameDrum(mix, bt, 0.24f);
            addFrameDrum(mix, bt + 2.0 * beat, 0.20f);
            for (int i = 0; i < 8; i++) {
                addPluckedHarp(mix, midiToHz(ost[bar][i % 4]), bt + i * 0.5 * beat, 0.9 * beat, 0.21f, (i % 2 == 0) ? -0.3f : 0.3f);
            }
        }
        for (double[] v : lead) addFeltPiano(mix, midiToHz((int) v[0]), v[1] * beat, v[2] * beat * 1.25, 0.34f, 0.08f);
        applyWarmHall(mix, 0.26f);
        return mix.toPcm16();
    }

    /**
     * CRITICAL BOSS / OATH-BELL CLIMAX — Warm 3/4 Haunting Dark Waltz ("Waltz for the Dead Clown" vibe).
     * Deep cello OOM, warm felt-piano & bowed strings PAH-PAH, haunting middle-register waltz melody + Oath-Bell.
     */
    private byte[] renderDarkWaltz() {
        double beat = 60.0 / 106.0;
        double totalSec = 16 * 3 * beat;
        MixBuffer mix = new MixBuffer(totalSec);

        int[][] waltz = {
            {45, 57, 60, 64}, {43, 55, 60, 64}, {41, 53, 57, 60}, {40, 52, 56, 59},
            {50, 57, 62, 65}, {48, 57, 60, 64}, {47, 53, 59, 62}, {40, 52, 56, 62},
            {45, 57, 60, 64}, {45, 57, 60, 64}, {41, 53, 57, 64}, {50, 57, 62, 65},
            {48, 55, 60, 64}, {47, 53, 59, 62}, {40, 52, 56, 62}, {45, 57, 60, 64}
        };
        double[][] lead = {
            {69, 0, 0.0, 2.0}, {72, 0, 2.0, 1.0}, {71, 1, 0.0, 1.5}, {72, 1, 1.5, 0.5}, {69, 1, 2.0, 1.0},
            {72, 2, 0.0, 2.0}, {71, 2, 2.0, 1.0}, {68, 3, 0.0, 2.5},
            {74, 4, 0.0, 2.0}, {72, 4, 2.0, 1.0}, {71, 5, 0.0, 2.0}, {69, 5, 2.0, 1.0},
            {71, 6, 0.0, 2.0}, {74, 6, 2.0, 1.0}, {76, 7, 0.0, 2.5},
            {76, 8, 0.0, 2.0}, {74, 8, 2.0, 1.0}, {72, 9, 0.0, 1.5}, {71, 9, 1.5, 0.5}, {69, 9, 2.0, 1.0},
            {76, 10, 0.0, 2.0}, {72, 10, 2.0, 1.0}, {74, 11, 0.0, 2.0}, {71, 11, 2.0, 1.0},
            {72, 12, 0.0, 1.5}, {69, 12, 1.5, 0.5}, {68, 12, 2.0, 1.0}, {71, 13, 0.0, 2.0}, {68, 13, 2.0, 1.0},
            {76, 14, 0.0, 2.0}, {71, 14, 2.0, 1.0}, {69, 15, 0.0, 2.8}
        };

        addIronBell(mix, midiToHz(45), 0.0, 5.5 * beat, 0.18f, 0f);
        addIronBell(mix, midiToHz(45), 8 * 3 * beat, 5.5 * beat, 0.22f, 0f);

        for (int bar = 0; bar < 16; bar++) {
            double bt = bar * 3 * beat;
            int[] c = waltz[bar];
            float swell = bar >= 8 ? 1.12f : 0.90f;
            addWarmCello(mix, midiToHz(c[0] - 12), bt, 1.45 * beat, 0.28f * swell, -0.25f);
            addPluckedHarp(mix, midiToHz(c[0]), bt, 1.8 * beat, 0.21f * swell, -0.32f);
            if (bar >= 8) addFrameDrum(mix, bt, 0.18f);
            for (int b = 1; b <= 2; b++) {
                double t = bt + b * beat;
                float bv = (b == 1 ? 0.14f : 0.11f) * swell;
                addWarmCello(mix, midiToHz(c[1]), t, 0.85 * beat, bv, -0.18f);
                addWarmCello(mix, midiToHz(c[2]), t, 0.85 * beat, bv, 0.18f);
                addPluckedHarp(mix, midiToHz(c[3]), t, 1.1 * beat, 0.15f * swell, 0.28f);
            }
        }
        for (double[] m : lead) {
            int pitch = (int) m[0];
            double t = (m[1] * 3.0 + m[2]) * beat;
            double dur = m[3] * beat;
            addFeltPiano(mix, midiToHz(pitch), t, dur * 1.45, 0.34f, -0.08f);
            if (m[1] >= 8) addWarmCello(mix, midiToHz(pitch), t, dur * 1.05, 0.22f, 0.15f);
        }
        applyWarmHall(mix, 0.34f);
        return mix.toPcm16();
    }

    private static double midiToHz(int midi) {
        return 440.0 * Math.pow(2.0, (midi - 69) / 12.0);
    }

    // Soft Felt-Hammer Acoustic Piano (warm mellow fundamental + gentle decaying 2nd/3rd harmonics)
    private void addFeltPiano(MixBuffer mix, double freq, double startSec, double durSec, float amp, float pan) {
        int start = (int) (startSec * SR);
        int len = (int) (durSec * SR);
        for (int i = 0; i < len; i++) {
            double t = i / (double) SR;
            double atk = Math.min(1.0, i / 180.0);
            double e1 = Math.exp(-t * 1.9);
            double e2 = Math.exp(-t * 4.5);
            double e3 = Math.exp(-t * 9.0);
            double s = 0.72 * e1 * Math.sin(2 * Math.PI * freq * t)
                + 0.20 * e2 * Math.sin(2 * Math.PI * freq * 2.0 * t)
                + 0.08 * e3 * Math.sin(2 * Math.PI * freq * 3.0 * t);
            double fadeOut = (i > len - 1800) ? Math.max(0.0, (len - i) / 1800.0) : 1.0;
            mix.addWrapped(start + i, (float) (s * atk * fadeOut * amp), pan);
        }
    }

    private void addPluckedHarp(MixBuffer mix, double freq, double startSec, double durSec, float amp, float pan) {
        int period = Math.max(8, (int) Math.round(SR / freq));
        float[] ring = new float[period];
        Random rng = new Random((long) (freq * 100 + startSec * 1000));
        float prev = 0f;
        for (int i = 0; i < period; i++) {
            prev = prev * 0.76f + (rng.nextFloat() * 2f - 1f) * 0.24f;
            ring[i] = prev;
        }
        int start = (int) (startSec * SR);
        int len = (int) (durSec * SR);
        int idx = 0;
        float lp = 0f;
        float damp = freq > 440 ? 0.9942f : 0.9965f;
        for (int i = 0; i < len; i++) {
            int next = (idx + 1) % period;
            float s = 0.5f * (ring[idx] + ring[next]) * damp;
            ring[idx] = s;
            idx = next;
            lp = lp * 0.44f + s * 0.56f;
            float env = (i < 200) ? (i / 200f) : ((i > len - 2400) ? Math.max(0f, (len - i) / 2400f) : 1f);
            mix.addWrapped(start + i, lp * amp * env, pan);
        }
    }

    private void addWarmCello(MixBuffer mix, double freq, double startSec, double durSec, float amp, float pan) {
        int start = (int) (startSec * SR);
        int len = (int) (durSec * SR);
        double phase1 = 0, phase2 = 0;
        double attack = Math.min(len * 0.35, SR * 0.22);
        double release = Math.min(len * 0.35, SR * 0.26);
        for (int i = 0; i < len; i++) {
            double t = i / (double) SR;
            double vib = 1.0 + 0.0035 * Math.sin(2 * Math.PI * 4.8 * t) * Math.min(1.0, t * 2.2);
            phase1 += (2 * Math.PI * freq * vib) / SR;
            phase2 += (2 * Math.PI * freq * 1.002 * vib) / SR;
            double s = 0.68 * Math.sin(phase1) + 0.22 * Math.sin(2 * phase1) + 0.06 * Math.sin(3 * phase1)
                + 0.28 * Math.sin(phase2) + 0.08 * Math.sin(2 * phase2);
            double env = (i < attack) ? (i / attack) : ((i > len - release) ? Math.max(0.0, (len - i) / release) : 1.0);
            mix.addWrapped(start + i, (float) (s * amp * env * 0.48), pan);
        }
    }

    private void addIronBell(MixBuffer mix, double freq, double startSec, double durSec, float amp, float pan) {
        int start = (int) (startSec * SR);
        int len = (int) (durSec * SR);
        double[] ratios = {0.5, 1.0, 1.183, 1.506, 2.0};
        double[] weights = {0.36, 0.44, 0.24, 0.14, 0.12};
        double[] decays = {0.65, 1.05, 1.5, 2.1, 2.7};
        for (int i = 0; i < len; i++) {
            double t = i / (double) SR;
            double attack = Math.min(1.0, i / 140.0);
            double s = 0;
            for (int k = 0; k < ratios.length; k++) {
                s += weights[k] * Math.exp(-t * decays[k]) * Math.sin(2 * Math.PI * freq * ratios[k] * t);
            }
            mix.addWrapped(start + i, (float) (s * amp * attack * 0.58), pan);
        }
    }

    private void addFrameDrum(MixBuffer mix, double startSec, float amp) {
        int start = (int) (startSec * SR);
        int len = (int) (0.20 * SR);
        double phase = 0;
        for (int i = 0; i < len; i++) {
            double t = i / (double) SR;
            double f = 54.0 + 54.0 * Math.exp(-t * 28.0);
            phase += (2 * Math.PI * f) / SR;
            double env = Math.exp(-t * 16.0) * Math.min(1.0, i / 70.0);
            mix.addWrapped(start + i, (float) (Math.sin(phase) * amp * env), 0f);
        }
    }

    private void applyWarmHall(MixBuffer mix, float wet) {
        int n = mix.len;
        int[] tapsL = {1307, 2111, 3313, 4909};
        int[] tapsR = {1451, 2297, 3557, 5179};
        float[] gains = {0.36f, 0.25f, 0.16f, 0.10f};
        float[] revL = new float[n];
        float[] revR = new float[n];
        for (int k = 0; k < tapsL.length; k++) {
            int dL = tapsL[k], dR = tapsR[k];
            float g = gains[k];
            for (int i = 0; i < n; i++) {
                revL[i] += mix.left[(i - dL + n) % n] * g;
                revR[i] += mix.right[(i - dR + n) % n] * g;
            }
        }
        // Final global warm low-pass smoothing (eliminates any harsh upper frequency fizz)
        float lpL = 0, lpR = 0, outL = 0, outR = 0;
        for (int i = 0; i < n; i++) {
            lpL = lpL * 0.68f + revL[i] * 0.32f;
            lpR = lpR * 0.68f + revR[i] * 0.32f;
            float dryL = mix.left[i] * (1f - wet * 0.28f) + lpL * wet;
            float dryR = mix.right[i] * (1f - wet * 0.28f) + lpR * wet;
            outL = outL * 0.28f + dryL * 0.72f;
            outR = outR * 0.28f + dryR * 0.72f;
            mix.left[i] = outL;
            mix.right[i] = outR;
        }
    }

    private static final class MixBuffer {
        final int len;
        final float[] left;
        final float[] right;

        MixBuffer(double seconds) {
            this.len = Math.max(1, (int) Math.round(seconds * SR));
            this.left = new float[len];
            this.right = new float[len];
        }

        void addWrapped(int idx, float sample, float pan) {
            int i = ((idx % len) + len) % len;
            left[i] += sample * 0.707f * (1f - pan * 0.5f);
            right[i] += sample * 0.707f * (1f + pan * 0.5f);
        }

        byte[] toPcm16() {
            int xf = Math.min(1320, len / 10);
            for (int i = 0; i < xf; i++) {
                float a = i / (float) xf;
                left[i] = left[i] * a + left[len - xf + i] * (1f - a);
                right[i] = right[i] * a + right[len - xf + i] * (1f - a);
            }
            float peak = 0.001f;
            for (int i = 0; i < len; i++) {
                peak = Math.max(peak, Math.max(Math.abs(left[i]), Math.abs(right[i])));
            }
            float scale = Math.min(1.0f, 0.78f / peak);
            byte[] out = new byte[len * 4];
            for (int i = 0; i < len; i++) {
                short l = (short) (Math.tanh(left[i] * scale) * 28500);
                short r = (short) (Math.tanh(right[i] * scale) * 28500);
                int o = i * 4;
                out[o] = (byte) (l & 0xFF);
                out[o + 1] = (byte) ((l >> 8) & 0xFF);
                out[o + 2] = (byte) (r & 0xFF);
                out[o + 3] = (byte) ((r >> 8) & 0xFF);
            }
            return out;
        }
    }
}
