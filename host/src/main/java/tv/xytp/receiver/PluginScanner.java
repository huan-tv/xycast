package tv.xytp.receiver;

import android.content.res.AssetManager;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import tv.xytp.spi.PluginRegistry;

/**
 * Reads candidate plugin class names from {@code assets/plugins.txt}.
 *
 * <p>v0.1.0 stops here on purpose: a plugin shipped inside the host APK is listed by hand, which
 * makes the boot path obvious and keeps API 19 support trivially correct. Scanning dex or a
 * separate plugin APK arrives with the loader in a later version, without changing the SPI.
 */
public final class PluginScanner {

    private static final String MANIFEST = "plugins.txt";

    private PluginScanner() {
    }

    /**
     * @return problems encountered while loading classes; rejected plugins are reported by the
     *         registry itself
     */
    public static List<String> scan(AssetManager assets, PluginRegistry registry) {
        List<String> errors = new ArrayList<String>();
        for (String line : readLines(assets, errors)) {
            String name = line.trim();
            if (name.isEmpty() || name.startsWith("#")) {
                continue;
            }
            try {
                registry.register(Class.forName(name));
            } catch (ClassNotFoundException e) {
                errors.add(name + " — class not found");
            } catch (LinkageError e) {
                errors.add(name + " — cannot be linked: " + e);
            }
        }
        return errors;
    }

    private static List<String> readLines(AssetManager assets, List<String> errors) {
        List<String> lines = new ArrayList<String>();
        InputStream in = null;
        try {
            in = assets.open(MANIFEST);
            ByteArrayOutputStream out = new ByteArrayOutputStream(1024);
            byte[] buffer = new byte[1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            String[] split = out.toString("UTF-8").split("\n");
            for (String line : split) {
                lines.add(line);
            }
        } catch (IOException e) {
            errors.add(MANIFEST + " — cannot be read: " + e.getMessage());
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                    // ignore
                }
            }
        }
        return lines;
    }
}
