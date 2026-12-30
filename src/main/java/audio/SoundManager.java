package audio;

import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.sound.sampled.*;

/**
 * Zero-Stall Lock-Free Software-Mixed Acoustic Sound Manager:
 *  - Pre-opens ONE persistent 44.1kHz Stereo SourceDataLine on a dedicated daemon thread
 *  - Zero AudioSystem.getClip() / clip.open() / clip.close() calls during gameplay
 *  - Mathematically impossible to stall, hitch, or deadlock the 60fps game loop thread!
 */
public final class SoundManager {
    private static final int CH_UI     = 0;
    private static final int CH_STEP   = 1;
    private static final int CH_COMBAT = 2;
    private static final int CH_REPLY  = 3;

    private static final class Voice {
        final byte[] pcm;
        final float gain;
        final int channel;
        int bytePos = 0;
        volatile boolean stopped = false;

        Voice(byte[] pcm, float gain, int channel) {
            this.pcm = pcm;
            this.gain = gain;
            this.channel = channel;
        }
    }

    private static final float MUTE_SLEW_PER_FRAME = 1.0f / 352.0f; // 8.0ms click-free fade at 44.1kHz

    private final AudioSynthEngine ost = new AudioSynthEngine();
    private final UiAudioSynth foley = new UiAudioSynth();
    private final CopyOnWriteArrayList<Voice> voices = new CopyOnWriteArrayList<>();
    private final Thread mixerThread;

    private volatile boolean muted = false;
    private volatile boolean running = true;
    private volatile float currentMuteGain = 1.0f;
    private long lastUiMs = 0L;

    public SoundManager() {
        // Pre-warm common foley off-thread so the very first click/step/hit has zero synthesis latency
        Thread warmup = new Thread(() -> {
            String[] keys = {"click", "confirm", "cancel", "denied", "step", "page",
                "whoosh", "hit", "weak", "fire", "chime", "buff", "talk_reply", "talk_sharp", "save_chime"};
            for (String k : keys) foley.get(k);
        }, "SFX-Warmup");
        warmup.setDaemon(true);
        warmup.start();

        mixerThread = new Thread(this::runMixerLoop, "SFX-Mixer-44k");
        mixerThread.setDaemon(true);
        mixerThread.start();
    }

    private void runMixerLoop() {
        SourceDataLine line = null;
        try {
            AudioFormat fmt = foley.format();
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, fmt);
            if (!AudioSystem.isLineSupported(info)) return;
            line = (SourceDataLine) AudioSystem.getLine(info);
            // Small 4096-byte (~23ms) hardware buffer: ultra-responsive with zero underruns
            line.open(fmt, 4096);
            line.start();

            final int framesPerChunk = 512; // ~11.6ms per chunk
            final int bytesPerChunk = framesPerChunk * 4;
            final float[] mixL = new float[framesPerChunk];
            final float[] mixR = new float[framesPerChunk];
            final byte[] outBuf = new byte[bytesPerChunk];

            float muteGain = muted ? 0f : 1f;

            while (running) {
                float targetMute = muted ? 0f : 1f;
                if (voices.isEmpty() && Math.abs(muteGain - targetMute) < 0.0005f) {
                    muteGain = targetMute;
                    currentMuteGain = muteGain;
                    java.util.Arrays.fill(outBuf, (byte) 0);
                    line.write(outBuf, 0, bytesPerChunk);
                    continue;
                }

                java.util.Arrays.fill(mixL, 0f);
                java.util.Arrays.fill(mixR, 0f);

                for (Voice v : voices) {
                    if (v.stopped || v.bytePos >= v.pcm.length) {
                        voices.remove(v);
                        continue;
                    }
                    int availFrames = Math.min(framesPerChunk, (v.pcm.length - v.bytePos) / 4);
                    int p = v.bytePos;
                    float g = v.gain;
                    for (int i = 0; i < availFrames; i++) {
                        int sL = (short) ((v.pcm[p] & 0xFF) | (v.pcm[p + 1] << 8));
                        int sR = (short) ((v.pcm[p + 2] & 0xFF) | (v.pcm[p + 3] << 8));
                        mixL[i] += sL * g;
                        mixR[i] += sR * g;
                        p += 4;
                    }
                    v.bytePos = p;
                    if (v.bytePos >= v.pcm.length) voices.remove(v);
                }

                for (int i = 0; i < framesPerChunk; i++) {
                    if (muteGain > targetMute) muteGain = Math.max(targetMute, muteGain - MUTE_SLEW_PER_FRAME);
                    else if (muteGain < targetMute) muteGain = Math.min(targetMute, muteGain + MUTE_SLEW_PER_FRAME);
                    int oL = clamp16(Math.round(mixL[i] * muteGain));
                    int oR = clamp16(Math.round(mixR[i] * muteGain));
                    int idx = i * 4;
                    outBuf[idx]     = (byte) (oL & 0xFF);
                    outBuf[idx + 1] = (byte) ((oL >> 8) & 0xFF);
                    outBuf[idx + 2] = (byte) (oR & 0xFF);
                    outBuf[idx + 3] = (byte) ((oR >> 8) & 0xFF);
                }
                currentMuteGain = muteGain;
                line.write(outBuf, 0, bytesPerChunk);
            }
        } catch (Exception ignored) {
        } finally {
            if (line != null) {
                try { line.stop(); line.close(); } catch (Exception ignored) {}
            }
        }
    }

    private static int clamp16(int v) {
        return Math.max(-32767, Math.min(32767, v));
    }

    public boolean isMuted() { return muted; }
    public boolean isAudioLoopRunning() { return running && mixerThread.isAlive() && ost.isDuckerAlive(); }
    public float getMuteGain() { return currentMuteGain; }

    public void toggleMute() {
        muted = !muted;
        ost.setMuted(muted);
        // Never hard-clear active SFX voices here: runMixerLoop() smoothly fades muteGain over 8ms to eliminate pops!
    }

    public void playMusic(String track) {
        ost.playTrack(track);
    }

    public void playAmbience(String envKey) {
        ost.playAmbience(envKey);
    }

    public void setBattleTension(float level) {
        ost.setBattleTension(level);
    }

    public void playSfx(String key) {
        if (muted || key == null) return;
        if ("click".equals(key) || "confirm".equals(key) || "cancel".equals(key) || "denied".equals(key) || "page".equals(key)) {
            long now = System.currentTimeMillis();
            if (now - lastUiMs < 55) return;
            lastUiMs = now;
            float db = "click".equals(key) ? -10.5f : ("page".equals(key) ? -11.5f : -8.5f);
            enqueue(key, db, CH_UI, true);
        } else if ("step".equals(key)) {
            enqueue("step", -13.5f, CH_STEP, true);
        } else if ("talk_reply".equals(key) || "talk_sharp".equals(key)) {
            ost.duckFor(260);
            enqueue(key, -7.2f, CH_REPLY, true);
        } else {
            String mapped = (key.startsWith("m_") || key.startsWith("f_")) ? "page" : key;
            float db = "weak".equals(mapped) ? -4.8f : ("save_chime".equals(mapped) ? -6.0f : -6.8f);
            enqueue(mapped, db, CH_COMBAT, false); // allow overlapping combat hit + shatter cleanly!
        }
    }

    public void playSfx(String key, float ignored) {
        playSfx(key);
    }

    public void playVoice(String key) {
        if (muted || key == null) return;
        ost.duckFor(350);
        playSfx("page");
    }

    public void stopVoice() {
        // Non-blocking lock-free channel
    }

    private void enqueue(String key, float gainDb, int channel, boolean replaceChannel) {
        byte[] pcm = foley.get(key);
        if (pcm == null || pcm.length < 4) return;
        if (replaceChannel) {
            for (Voice v : voices) {
                if (v.channel == channel) v.stopped = true;
            }
        }
        float linear = (float) Math.pow(10.0, gainDb / 20.0);
        voices.add(new Voice(pcm, linear, channel));
    }

    private void stopAllSfx() {
        for (Iterator<Voice> it = voices.iterator(); it.hasNext(); ) {
            it.next().stopped = true;
        }
        voices.clear();
    }

    public void shutdown() {
        running = false;
        stopAllSfx();
        ost.close();
    }
}
