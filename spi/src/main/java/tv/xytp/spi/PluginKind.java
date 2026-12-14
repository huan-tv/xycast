package tv.xytp.spi;

/** What kind of extension a {@link XyPlugin} is. */
public enum PluginKind {

    /** A headless capability the host can call: a protocol stack, a storage bridge, a cloud relay. */
    MODULE,

    /** A visual element the engine instantiates and renders inside a bundle. */
    COMPONENT
}
