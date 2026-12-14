package tv.xytp.spi;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class as an xycast plugin.
 *
 * <p>The receiver host discovers annotated types and exposes them to bundles. The host never
 * inspects what a plugin does, so a closed-source plugin (casting protocols, cloud bridges)
 * can be dropped into an open-source host without touching host code.
 *
 * <p>This contract is the boundary: the <em>interface</em> lives in this repository, the
 * <em>implementation</em> does not.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface XyPlugin {

    /** Stable, globally unique id, e.g. {@code cast.dlna}. Never reuse an id for another purpose. */
    String id();

    /** What the host should do with the type. */
    PluginKind kind() default PluginKind.MODULE;

    /**
     * Minimum SPI version required. The host refuses plugins whose value is higher than the
     * SPI version it was built against, instead of failing at call time.
     */
    int minSpi() default 1;
}
