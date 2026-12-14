package tv.xytp.receiver.bundle;

import java.io.IOException;

/**
 * Where a bundle lives: assets in v0.1.0, an unpacked directory or a downloaded archive later.
 *
 * <p>Listing bundles through an interface keeps the loader free of storage assumptions, so the
 * same code path serves the bundled sample and a remotely delivered package.
 */
public interface BundleSource {

    /** Reads a UTF-8 text file relative to the bundle root. */
    String readText(String path) throws IOException;

    /** True when the file exists and is readable. */
    boolean exists(String path);
}
