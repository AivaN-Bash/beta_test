package main;

import java.awt.Dimension;
import java.awt.Frame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class Main {
    private static boolean fullscreen = false;

    public static void main(String[] args) {
        // Lock 1:1 HiDPI scale BEFORE Swing/AWT initializes so 125%/150% Windows DPI never introduces uneven pixel shimmer!
        System.setProperty("sun.java2d.uiScale", "1");
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("The Ledger of Veyr — HD-2D Java RPG");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setResizable(true);
            window.setMinimumSize(new Dimension(960, 540));

            GamePanel panel = new GamePanel();
            panel.setFullscreenHandler(() -> {
                fullscreen = !fullscreen;
                SwingUtilities.invokeLater(() -> {
                    window.dispose();
                    window.setUndecorated(fullscreen);
                    if (fullscreen) {
                        window.setExtendedState(Frame.MAXIMIZED_BOTH);
                    } else {
                        window.setExtendedState(Frame.NORMAL);
                        window.pack();
                        window.setLocationRelativeTo(null);
                    }
                    window.setVisible(true);
                    panel.setFullscreenState(fullscreen);
                    panel.requestFocusInWindow();
                });
            });

            window.add(panel);
            window.pack();
            window.setLocationRelativeTo(null);
            window.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    panel.shutdown();
                }
            });
            window.setVisible(true);
            panel.requestFocusInWindow();
            panel.startGameThread();
        });
    }
}
