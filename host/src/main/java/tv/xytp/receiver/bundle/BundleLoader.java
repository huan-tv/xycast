package tv.xytp.receiver.bundle;

import java.io.IOException;

/**
 * Loads and validates a bundle before an {@link tv.xytp.receiver.engine.Engine} sees it.
 *
 * <p>Validation belongs to the host, not the engine: a malformed bundle must be rejected the
 * same way whichever engine is mounted, and the error must be readable in a log rather than
 * surfacing as an engine crash.
 */
public final class BundleLoader {

    private BundleLoader() {
    }

    public static BundleManifest load(BundleSource source) throws IOException {
        BundleManifest manifest = BundleManifest.parse(source.readText("manifest.json"));
        if (!source.exists(manifest.entry())) {
            throw new IOException("entry file listed in manifest.json is missing: "
                    + manifest.entry());
        }
        return manifest;
    }
}
