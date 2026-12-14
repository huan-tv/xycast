package tv.xytp.receiver.engine;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import tv.xytp.receiver.bundle.BundleManifest;
import tv.xytp.receiver.bundle.BundleSource;

/**
 * Engine stub that records what the host asked for, without rendering anything.
 *
 * <p>It exists so the boot sequence, validation and error paths can be tested before an engine
 * adapter is chosen, and so this repository stays buildable with zero external dependencies.
 */
public final class NoopEngine implements Engine {

    private final List<String> trace = new ArrayList<String>();
    private String mountedId;

    @Override
    public String name() {
        return "noop";
    }

    @Override
    public void mount(BundleManifest manifest, BundleSource source) throws IOException {
        if (manifest == null) {
            throw new IOException("manifest is null");
        }
        if (manifest.minSpi() > 1) {
            throw new IOException("bundle needs SPI " + manifest.minSpi() + ", host has 1");
        }
        mountedId = manifest.id();
        trace.add("mount(" + manifest.id() + " v" + manifest.version()
                + " entry=" + manifest.entry() + ")");
    }

    @Override
    public void start(String bundleId) throws IOException {
        if (mountedId == null) {
            throw new IOException("start(" + bundleId + ") before mount()");
        }
        if (!mountedId.equals(bundleId)) {
            throw new IOException("start(" + bundleId + ") but " + mountedId + " is mounted");
        }
        trace.add("start(" + bundleId + ")");
    }

    @Override
    public void destroy() {
        trace.add("destroy()");
        mountedId = null;
    }

    /** What the host asked the engine to do, in order. */
    public List<String> trace() {
        return Collections.unmodifiableList(trace);
    }
}
