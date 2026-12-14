package tv.xytp.receiver.engine;

import java.io.IOException;

import tv.xytp.receiver.bundle.BundleManifest;
import tv.xytp.receiver.bundle.BundleSource;

/**
 * What the host needs from a runtime.
 *
 * <p>The host deliberately does not link against any engine artifact: the upstream runtime is not
 * published to Maven Central, and pinning a fork would make the host unbuildable for everyone
 * else. An engine adapter is supplied separately and implements this interface.
 *
 * <p>v0.1.0 ships {@link NoopEngine} so the chain host -> engine -> bundle can be exercised in CI
 * and on a device without a real runtime.
 */
public interface Engine {

    /** Name shown in diagnostics. */
    String name();

    /** Makes a validated bundle available to the runtime. */
    void mount(BundleManifest manifest, BundleSource source) throws IOException;

    /** Starts the entry of a previously mounted bundle. */
    void start(String bundleId) throws IOException;

    /** Tears the runtime down. Must be safe to call more than once. */
    void destroy();
}
