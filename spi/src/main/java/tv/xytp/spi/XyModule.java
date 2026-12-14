package tv.xytp.spi;

import java.util.Map;

/**
 * A headless capability exposed to bundles.
 *
 * <p>Implementations may live in a closed-source artifact. The host only ever holds this
 * interface, so a plugin can be swapped, versioned or dropped without recompiling the host.
 */
public interface XyModule {

    /** Human-readable name, shown in diagnostics. */
    String name();

    /**
     * Handles one call from a bundle.
     *
     * @param action plugin-defined verb, e.g. {@code "discover"}
     * @param params plugin-defined arguments; never null, but may be empty
     * @return a result; return {@link XyResult#error(String)} instead of throwing for
     *         expected failures such as "no device found"
     */
    XyResult invoke(String action, Map<String, String> params);

    /** Called when the host is shutting the module down; safe to leave empty. */
    void release();
}
