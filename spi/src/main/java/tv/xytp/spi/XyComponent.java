package tv.xytp.spi;

/**
 * A visual element a bundle can mount.
 *
 * <p>The host does not render components itself: it hands the class to the engine, which knows
 * how to build a native view out of it. Keeping this behind an interface is what allows the
 * engine to be upgraded or forked without touching plugin code.
 */
public interface XyComponent {

    /** Name the bundle uses to reference this component. */
    String name();
}
