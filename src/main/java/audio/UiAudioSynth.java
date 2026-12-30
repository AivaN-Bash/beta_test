package audio;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import javax.sound.sampled.*;

/**
 * Bespoke 44.1kHz Stereo Acoustic UI & Combat Foley Synthesizer.
 * Zero 8-bit beeps, zero harsh metallic clangs, zero grating buzzers:
 *  - Apple-tactile warm muted wood/parchment UI ticks
 *  - Soft acoustic harp confirm & gentle muted wooden cancel
 *  - Shimmering Octopath ascending crystal-harp Boost chime
 *  - Crisp organic sword whoosh, weighted hit thud, crystalline Weak-Break shatter, warm bell chime
 */
public final class UiAudioSynth {
    private static final float SR = 44100f;
    private static final AudioFormat STEREO_16 = new AudioFormat(SR, 16, 2, true, false);
    private final Map<String, byte[]> cache = new ConcurrentHashMap<>();

    public byte[] get(String key) {
        return cache.computeIfAbsent(key, this::synthesize);
    }

    public AudioFormat format() {
        return STEREO_16;
    }

    private byte[] synthesize(String key) {
        return switch (key) {
            case "click" -> synthWoodTick(520, 0.032, 0.22f);      // silky subtle wooden cursor tap
            case "confirm" -> synthHarpConfirm();                   // warm 2-note soft harp confirm
            case "cancel" -> synthWoodTick(310, 0.048, 0.24f);     // gentle low muted wooden back
            case "denied" -> synthSoftThump(190, 0.085, 0.26f);    // soft dull wood knock (never a buzzer!)
            case "boost" -> synthBoostShimmer();                    // Octopath ascending crystal-harp shine
            case "step" -> synthSoftStep();                         // whisper-quiet earthy grass/wood brush
            case "page" -> synthParchmentTurn();                    // delicate storybook page/dialogue tick
            case "whoosh" -> synthSwordWhoosh();                    // clean air blade sweep
            case "hit" -> synthWeightedImpact();                    // organic wooden/steel strike thud
            case "weak" -> synthWeakBreak();                        // crisp impact + crystalline shield break!
            case "fire" -> synthWarmEmber();                        // organic lantern flare whoosh
            case "chime" -> synthStillBell();                       // resonant warm bronze bell harmonic
            case "buff" -> synthHealGlow();                         // warm gentle major-9th harp bloom
            case "talk_reply" -> synthTalkCadence(false);           // warm low cello/wood speech cadence when enemy talks back
            case "talk_sharp" -> synthTalkCadence(true);            // brisk sharp lute-knock cadence when enemy counters/bristles
            case "brace_deflect" -> synthClothWoodDeflect();        // muted cloth/wood forearm deflect on Timed Brace!
            case "save_chime" -> synthSaveJournalChime();           // luminous warm medieval quill + harp chord on save
            default -> synthWoodTick(440, 0.035, 0.20f);
        };
    }

    private byte[] synthClothWoodDeflect() {
        int n = (int) (SR * 0.14);
        float[] l = new float[n], r = new float[n];
        Random rng = new Random(4117);
        float lp = 0f;
        for (int i = 0; i < n; i++) {
            double t = i / (double) SR;
            // Muted heavy wool/leather thud + dry ash-wood tap (grounded medieval parry!)
            double wood = Math.sin(2 * Math.PI * (245.0 * Math.exp(-t * 14.0)) * t) * Math.exp(-t * 42.0);
            float white = rng.nextFloat() * 2f - 1f;
            lp = lp * 0.84f + white * 0.16f;
            double cloth = lp * Math.exp(-t * 28.0) * 0.65;
            double env = Math.min(1.0, i / 24.0);
            float v = (float) ((wood * 0.55 + cloth * 0.45) * env * 0.48);
            l[i] = v * 0.92f;
            r[i] = v * 1.04f;
        }
        return toStereo(l, r);
    }

    private byte[] synthWoodTick(double freq, double dur, float amp) {
        int n = (int) (SR * dur);
        float[] s = new float[n];
        for (int i = 0; i < n; i++) {
            double t = i / (double) SR;
            double env = Math.exp(-t * 115.0) * Math.min(1.0, i / 28.0);
            double wave = Math.sin(2 * Math.PI * freq * t) + 0.35 * Math.sin(2 * Math.PI * (freq * 2.42) * t) * Math.exp(-t * 220.0);
            s[i] = (float) (wave * env * amp);
        }
        return toStereo(s, s);
    }

    private byte[] synthSoftThump(double freq, double dur, float amp) {
        int n = (int) (SR * dur);
        float[] s = new float[n];
        for (int i = 0; i < n; i++) {
            double t = i / (double) SR;
            double f = freq * (1.0 - 0.35 * Math.min(1.0, t * 18.0));
            double env = Math.exp(-t * 48.0) * Math.min(1.0, i / 45.0);
            s[i] = (float) (Math.sin(2 * Math.PI * f * t) * env * amp);
        }
        return toStereo(s, s);
    }

    private byte[] synthHarpConfirm() {
        int n = (int) (SR * 0.16);
        float[] l = new float[n], r = new float[n];
        double[] freqs = {587.33, 880.0}; // D5 -> A5 warm open fifth
        int[] offsets = {0, (int) (SR * 0.028)};
        for (int k = 0; k < 2; k++) {
            for (int i = offsets[k]; i < n; i++) {
                double t = (i - offsets[k]) / (double) SR;
                double env = Math.exp(-t * 24.0) * Math.min(1.0, (i - offsets[k]) / 45.0);
                double w = 0.78 * Math.sin(2 * Math.PI * freqs[k] * t) + 0.22 * Math.sin(2 * Math.PI * freqs[k] * 2.0 * t);
                float v = (float) (w * env * 0.24f);
                l[i] += v * (k == 0 ? 0.9f : 0.75f);
                r[i] += v * (k == 0 ? 0.75f : 0.9f);
            }
        }
        return toStereo(l, r);
    }

    private byte[] synthBoostShimmer() {
        int n = (int) (SR * 0.36);
        float[] l = new float[n], r = new float[n];
        double[] notes = {587.33, 739.99, 880.0, 1174.66}; // D5 F#5 A5 D6 luminous Octopath arpeggio
        for (int k = 0; k < notes.length; k++) {
            int off = (int) (k * 0.032 * SR);
            for (int i = off; i < n; i++) {
                double t = (i - off) / (double) SR;
                double env = Math.exp(-t * 11.5) * Math.min(1.0, (i - off) / 60.0);
                double w = 0.72 * Math.sin(2 * Math.PI * notes[k] * t) + 0.28 * Math.sin(2 * Math.PI * notes[k] * 2.0 * t) * Math.exp(-t * 18.0);
                float v = (float) (w * env * 0.20f);
                float pan = -0.35f + k * 0.23f;
                l[i] += v * (1f - pan * 0.4f);
                r[i] += v * (1f + pan * 0.4f);
            }
        }
        return toStereo(l, r);
    }

    private byte[] synthSoftStep() {
        int n = (int) (SR * 0.055);
        float[] s = new float[n];
        Random rng = new Random(1042);
        float lp = 0f;
        for (int i = 0; i < n; i++) {
            double t = i / (double) SR;
            float white = rng.nextFloat() * 2f - 1f;
            lp = lp * 0.90f + white * 0.10f;
            double env = Math.sin(Math.PI * Math.min(1.0, i / (double) n)) * Math.exp(-t * 36.0);
            s[i] = (float) (lp * env * 0.22f);
        }
        return toStereo(s, s);
    }

    private byte[] synthParchmentTurn() {
        int n = (int) (SR * 0.048);
        float[] s = new float[n];
        Random rng = new Random(7331);
        float lp = 0f, prev = 0f;
        for (int i = 0; i < n; i++) {
            double t = i / (double) SR;
            float w = rng.nextFloat() * 2f - 1f;
            lp = lp * 0.76f + w * 0.24f;
            float bp = lp - prev * 0.65f;
            prev = lp;
            double env = Math.exp(-t * 58.0) * Math.min(1.0, i / 50.0);
            s[i] = (float) (bp * env * 0.18f);
        }
        return toStereo(s, s);
    }

    private byte[] synthSwordWhoosh() {
        int n = (int) (SR * 0.18);
        float[] l = new float[n], r = new float[n];
        Random rng = new Random(8821);
        float lp = 0f;
        for (int i = 0; i < n; i++) {
            double p = i / (double) n;
            float w = rng.nextFloat() * 2f - 1f;
            float coef = (float) (0.72 + 0.22 * Math.sin(Math.PI * p));
            lp = lp * coef + w * (1f - coef);
            double env = Math.sin(Math.PI * p) * Math.exp(-p * 1.4);
            float v = (float) (lp * env * 0.45f);
            l[i] = v * (float) (1.0 - p * 0.4);
            r[i] = v * (float) (0.6 + p * 0.4);
        }
        return toStereo(l, r);
    }

    private byte[] synthWeightedImpact() {
        int n = (int) (SR * 0.19);
        float[] s = new float[n];
        Random rng = new Random(4410);
        float lp = 0f;
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) SR;
            double f = 68.0 + 110.0 * Math.exp(-t * 42.0);
            phase += (2 * Math.PI * f) / SR;
            lp = lp * 0.75f + (rng.nextFloat() * 2f - 1f) * 0.25f;
            double body = Math.sin(phase) * Math.exp(-t * 18.0);
            double snap = lp * Math.exp(-t * 68.0) * 0.55;
            s[i] = (float) ((body * 0.72 + snap) * Math.min(1.0, i / 25.0) * 0.55);
        }
        return toStereo(s, s);
    }

    private byte[] synthWeakBreak() {
        int n = (int) (SR * 0.46);
        float[] l = new float[n], r = new float[n];
        double phase = 0;
        double[] glass = {1174.66, 1479.98, 1760.0, 2349.32}; // Octopath crystalline shield shatter
        for (int i = 0; i < n; i++) {
            double t = i / (double) SR;
            double f = 62.0 + 135.0 * Math.exp(-t * 36.0);
            phase += (2 * Math.PI * f) / SR;
            double thud = Math.sin(phase) * Math.exp(-t * 14.0) * 0.58;
            double crystal = 0;
            for (int k = 0; k < glass.length; k++) {
                double dt = t - k * 0.018;
                if (dt > 0) crystal += Math.sin(2 * Math.PI * glass[k] * dt) * Math.exp(-dt * 11.5) * 0.14;
            }
            float vl = (float) ((thud + crystal * 1.1) * Math.min(1.0, i / 25.0) * 0.62);
            float vr = (float) ((thud + crystal * 0.9) * Math.min(1.0, i / 25.0) * 0.62);
            l[i] = vl;
            r[i] = vr;
        }
        return toStereo(l, r);
    }

    private byte[] synthWarmEmber() {
        int n = (int) (SR * 0.34);
        float[] s = new float[n];
        Random rng = new Random(5512);
        float lp = 0f;
        for (int i = 0; i < n; i++) {
            double t = i / (double) SR;
            lp = lp * 0.86f + (rng.nextFloat() * 2f - 1f) * 0.14f;
            double env = Math.min(1.0, t * 22.0) * Math.exp(-t * 7.5);
            double warmth = Math.sin(2 * Math.PI * 165.0 * t) * Math.exp(-t * 12.0) * 0.3;
            s[i] = (float) ((lp * 0.7 + warmth) * env * 0.52);
        }
        return toStereo(s, s);
    }

    private byte[] synthStillBell() {
        int n = (int) (SR * 0.68);
        float[] l = new float[n], r = new float[n];
        double base = 440.0;
        double[] ratios = {1.0, 2.0, 2.98, 4.18};
        double[] weights = {0.55, 0.24, 0.12, 0.06};
        for (int i = 0; i < n; i++) {
            double t = i / (double) SR;
            double env = Math.min(1.0, i / 55.0);
            double v = 0;
            for (int k = 0; k < ratios.length; k++) {
                v += weights[k] * Math.exp(-t * (4.2 + k * 2.6)) * Math.sin(2 * Math.PI * base * ratios[k] * t);
            }
            l[i] = (float) (v * env * 0.36);
            r[i] = (float) (v * env * 0.34);
        }
        return toStereo(l, r);
    }

    private byte[] synthHealGlow() {
        int n = (int) (SR * 0.42);
        float[] l = new float[n], r = new float[n];
        double[] chord = {440.0, 554.37, 659.25, 880.0};
        for (int k = 0; k < chord.length; k++) {
            int off = (int) (k * 0.045 * SR);
            for (int i = off; i < n; i++) {
                double t = (i - off) / (double) SR;
                double env = Math.exp(-t * 7.5) * Math.min(1.0, (i - off) / 90.0);
                float v = (float) (Math.sin(2 * Math.PI * chord[k] * t) * env * 0.16);
                l[i] += v * (k % 2 == 0 ? 0.9f : 0.7f);
                r[i] += v * (k % 2 == 0 ? 0.7f : 0.9f);
            }
        }
        return toStereo(l, r);
    }

    /**
     * Gentle, unmistakable medieval acoustic cue whenever an enemy talks back in combat
     * (ZERO pause, ZERO harsh arcade beep — lets the player hear they spoke immediately!).
     */
    private byte[] synthTalkCadence(boolean sharp) {
        int n = (int) (SR * 0.22);
        float[] l = new float[n], r = new float[n];
        double[] freqs = sharp ? new double[]{329.63, 293.66} : new double[]{261.63, 329.63}; // E4->D4 or C4->E4
        int[] offsets = {0, (int) (SR * 0.068)};
        for (int k = 0; k < 2; k++) {
            for (int i = offsets[k]; i < n; i++) {
                double t = (i - offsets[k]) / (double) SR;
                double env = Math.exp(-t * (sharp ? 22.0 : 17.0)) * Math.min(1.0, (i - offsets[k]) / 65.0);
                double tone = 0.72 * Math.sin(2 * Math.PI * freqs[k] * t)
                    + 0.24 * Math.sin(2 * Math.PI * freqs[k] * 2.0 * t) * Math.exp(-t * 28.0);
                float v = (float) (tone * env * 0.26f);
                l[i] += v * 0.92f;
                r[i] += v * 0.78f;
            }
        }
        return toStereo(l, r);
    }

    private byte[] synthSaveJournalChime() {
        int n = (int) (SR * 0.56);
        float[] l = new float[n], r = new float[n];
        double[] chord = {293.66, 440.0, 587.33, 739.99, 880.0}; // Warm D-major open lantern chord
        for (int k = 0; k < chord.length; k++) {
            int off = (int) (k * 0.055 * SR);
            for (int i = off; i < n; i++) {
                double t = (i - off) / (double) SR;
                double env = Math.exp(-t * 5.8) * Math.min(1.0, (i - off) / 90.0);
                double w = 0.78 * Math.sin(2 * Math.PI * chord[k] * t) + 0.22 * Math.sin(2 * Math.PI * chord[k] * 2.0 * t) * Math.exp(-t * 14.0);
                float v = (float) (w * env * 0.17f);
                float pan = -0.30f + k * 0.15f;
                l[i] += v * (1f - pan * 0.4f);
                r[i] += v * (1f + pan * 0.4f);
            }
        }
        return toStereo(l, r);
    }

    private static byte[] toStereo(float[] l, float[] r) {
        byte[] out = new byte[l.length * 4];
        for (int i = 0; i < l.length; i++) {
            short sl = (short) (Math.tanh(l[i]) * 28000);
            short sr = (short) (Math.tanh(r[i]) * 28000);
            int o = i * 4;
            out[o] = (byte) (sl & 0xFF);
            out[o + 1] = (byte) ((sl >> 8) & 0xFF);
            out[o + 2] = (byte) (sr & 0xFF);
            out[o + 3] = (byte) ((sr >> 8) & 0xFF);
        }
        return out;
    }
}
