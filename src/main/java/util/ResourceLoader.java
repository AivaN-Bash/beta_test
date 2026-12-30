package util;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;

/**
 * Classpath-first asset loader so dist/TheLedgerOfVeyr.jar runs cleanly from ANY folder
 * (Desktop, Downloads, isolated directory) with zero external resources/ folder required,
 * while retaining local filesystem fallback for unpacked development runs.
 */
public final class ResourceLoader {
    private ResourceLoader() {}

    public static InputStream openStream(String path) {
        if (path == null || path.isBlank()) return null;
        String norm = path.replace('\\', '/');
        while (norm.startsWith("./")) norm = norm.substring(2);
        while (norm.startsWith("/")) norm = norm.substring(1);

        InputStream in = ResourceLoader.class.getResourceAsStream("/" + norm);
        if (in != null) return in;

        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl != null) {
            in = cl.getResourceAsStream(norm);
            if (in != null) return in;
        }

        File f = new File(norm);
        if (f.isFile()) {
            try { return new FileInputStream(f); } catch (FileNotFoundException ignored) {}
        }
        return null;
    }

    public static BufferedImage readImage(String path) {
        try (InputStream in = openStream(path)) {
            if (in != null) return ImageIO.read(in);
        } catch (Exception ignored) {}
        return null;
    }

    public static String readText(String path) {
        try (InputStream in = openStream(path)) {
            if (in != null) return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception ignored) {}
        return null;
    }

    public static Font loadFont(String path, String fallback, int style) {
        try (InputStream in = openStream(path)) {
            if (in != null) {
                Font loaded = Font.createFont(Font.TRUETYPE_FONT, in);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(loaded);
                return loaded;
            }
        } catch (Exception ignored) {}
        return new Font(fallback, style, 17);
    }

    /**
     * Resolves writable user persistence files (save / settings):
     *  - Keeps local project files when running inside workspace or if file already exists in CWD.
     *  - Uses ~/.ledger_of_veyr/ when launched as a standalone JAR outside the repo so saves persist cleanly.
     */
    public static File resolveUserFile(String filename) {
        File local = new File(filename);
        if (local.exists() || new File("build.bat").isFile() || new File("src").isDirectory()) {
            return local;
        }
        return resolveSaveFile(filename);
    }

    /** Always resolves persistent multi-slot save files inside ~/.ledger_of_veyr/ (with CWD fallback). */
    public static File resolveSaveFile(String filename) {
        String home = System.getProperty("user.home");
        if (home != null && !home.isBlank()) {
            File appDir = new File(home, ".ledger_of_veyr");
            if (appDir.isDirectory() || appDir.mkdirs()) {
                return new File(appDir, filename);
            }
        }
        return new File(filename);
    }
}
