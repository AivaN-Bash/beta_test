package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * Thread-safe volatile key state handler between Swing EDT and 60fps Game Loop.
 */
public final class KeyHandler implements KeyListener {
    public volatile boolean up, down, left, right;
    private volatile boolean spaceJust, enterJust, escJust, mapJust, statusJust, historyJust, muteJust, motionJust, fullJust, langJust;
    private volatile boolean upJust, downJust, leftJust, rightJust, boostIncJust, boostDecJust;

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_F11 || (e.getKeyCode() == KeyEvent.VK_ENTER && e.isAltDown())) {
            fullJust = true;
            return;
        }
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W, KeyEvent.VK_UP -> { if (!up) upJust = true; up = true; }
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> { if (!down) downJust = true; down = true; }
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> { if (!left) leftJust = true; left = true; }
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> { if (!right) rightJust = true; right = true; }
            case KeyEvent.VK_SPACE -> spaceJust = true;
            case KeyEvent.VK_ENTER, KeyEvent.VK_Z -> enterJust = true;
            case KeyEvent.VK_ESCAPE, KeyEvent.VK_X -> escJust = true;
            case KeyEvent.VK_M -> mapJust = true;
            case KeyEvent.VK_C, KeyEvent.VK_TAB -> statusJust = true;
            case KeyEvent.VK_H -> historyJust = true;
            case KeyEvent.VK_V -> muteJust = true;
            case KeyEvent.VK_R -> motionJust = true;
            case KeyEvent.VK_L -> langJust = true;
            case KeyEvent.VK_E -> boostIncJust = true;
            case KeyEvent.VK_Q -> boostDecJust = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W, KeyEvent.VK_UP -> up = false;
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> down = false;
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> left = false;
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> right = false;
        }
    }

    public boolean consumeConfirm() { boolean v = spaceJust || enterJust; spaceJust = false; enterJust = false; return v; }
    public boolean consumeEsc() { boolean v = escJust; escJust = false; return v; }
    public boolean consumeMap() { boolean v = mapJust; mapJust = false; return v; }
    public boolean consumeStatus() { boolean v = statusJust; statusJust = false; return v; }
    public boolean consumeHistory() { boolean v = historyJust; historyJust = false; return v; }
    public boolean consumeMute() { boolean v = muteJust; muteJust = false; return v; }
    public boolean consumeReducedMotion() { boolean v = motionJust; motionJust = false; return v; }
    public boolean consumeFullscreen() { boolean v = fullJust; fullJust = false; return v; }
    public boolean consumeLang() { boolean v = langJust; langJust = false; return v; }
    public boolean consumeUp() { boolean v = upJust; upJust = false; return v; }
    public boolean consumeDown() { boolean v = downJust; downJust = false; return v; }
    public boolean consumeLeft() { boolean v = leftJust; leftJust = false; return v; }
    public boolean consumeRight() { boolean v = rightJust; rightJust = false; return v; }
    public boolean consumeBoostInc() { boolean v = boostIncJust; boostIncJust = false; return v; }
    public boolean consumeBoostDec() { boolean v = boostDecJust; boostDecJust = false; return v; }

    public void clearEdgeTriggers() {
        spaceJust = enterJust = escJust = mapJust = statusJust = historyJust = false;
        upJust = downJust = leftJust = rightJust = boostIncJust = boostDecJust = false;
    }

    public void clearAll() {
        up = down = left = right = false;
        clearEdgeTriggers();
    }
}
