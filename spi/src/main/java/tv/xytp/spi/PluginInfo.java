package tv.xytp.spi;

/** Immutable description of a registered plugin. */
public final class PluginInfo {

    private final String id;
    private final String className;
    private final PluginKind kind;
    private final int minSpi;

    PluginInfo(String id, String className, PluginKind kind, int minSpi) {
        this.id = id;
        this.className = className;
        this.kind = kind;
        this.minSpi = minSpi;
    }

    public String id() {
        return id;
    }

    public String className() {
        return className;
    }

    public PluginKind kind() {
        return kind;
    }

    public int minSpi() {
        return minSpi;
    }

    @Override
    public String toString() {
        return id + " [" + kind + "] " + className;
    }
}
