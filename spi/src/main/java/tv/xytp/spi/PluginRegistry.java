package tv.xytp.spi;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Validates and holds plugins for one host process.
 *
 * <p>Discovery is deliberately not baked in here. The host decides where candidate classes come
 * from (an asset manifest in v0.1.0, a dex or APK scan later) and calls {@link #register(Class)}.
 * Keeping discovery out of the contract means a plugin packaged in a separate APK can be
 * supported later without an SPI change.
 *
 * <p>Registration never throws: bad candidates are collected in {@link #rejected()} so a single
 * broken plugin cannot stop the host from booting.
 */
public final class PluginRegistry {

    private final Map<String, PluginInfo> plugins = new LinkedHashMap<String, PluginInfo>();
    private final Map<String, Class<?>> types = new LinkedHashMap<String, Class<?>>();
    private final List<String> rejected = new ArrayList<String>();

    /**
     * Validates {@code type} and registers it.
     *
     * @return true when registered, false when rejected (see {@link #rejected()})
     */
    public boolean register(Class<?> type) {
        if (type == null) {
            reject("<null>", "type is null");
            return false;
        }
        XyPlugin meta = type.getAnnotation(XyPlugin.class);
        if (meta == null) {
            reject(type.getName(), "missing @XyPlugin");
            return false;
        }
        String id = meta.id() == null ? "" : meta.id().trim();
        if (id.isEmpty()) {
            reject(type.getName(), "@XyPlugin id is empty");
            return false;
        }
        if (meta.minSpi() > Spi.VERSION) {
            reject(type.getName(), "needs SPI " + meta.minSpi() + ", host has " + Spi.VERSION);
            return false;
        }
        if (plugins.containsKey(id)) {
            reject(type.getName(), "duplicate id '" + id + "' already used by "
                    + plugins.get(id).className());
            return false;
        }
        if (meta.kind() == PluginKind.MODULE) {
            if (!XyModule.class.isAssignableFrom(type)) {
                reject(type.getName(), "kind MODULE but does not implement XyModule");
                return false;
            }
            if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
                reject(type.getName(), "MODULE must be a concrete class");
                return false;
            }
            if (!hasPublicNoArgConstructor(type)) {
                reject(type.getName(), "MODULE needs a public no-arg constructor");
                return false;
            }
        } else if (!XyComponent.class.isAssignableFrom(type)) {
            reject(type.getName(), "kind COMPONENT but does not implement XyComponent");
            return false;
        }

        plugins.put(id, new PluginInfo(id, type.getName(), meta.kind(), meta.minSpi()));
        types.put(id, type);
        return true;
    }

    /** Snapshot of registered plugins, in registration order. */
    public List<PluginInfo> plugins() {
        return Collections.unmodifiableList(new ArrayList<PluginInfo>(plugins.values()));
    }

    /** Why candidates were refused, in the order they were attempted. */
    public List<String> rejected() {
        return Collections.unmodifiableList(rejected);
    }

    public PluginInfo find(String id) {
        return plugins.get(id);
    }

    /** Instantiates a registered MODULE. */
    public XyModule newModule(String id) {
        PluginInfo info = plugins.get(id);
        if (info == null) {
            throw new IllegalStateException("no plugin registered as '" + id + "'");
        }
        if (info.kind() != PluginKind.MODULE) {
            throw new IllegalStateException("'" + id + "' is a " + info.kind() + ", not a MODULE");
        }
        try {
            return (XyModule) types.get(id).getConstructor().newInstance();
        } catch (Exception e) {
            throw new IllegalStateException("cannot instantiate '" + id + "': " + e, e);
        }
    }

    /** Releases every module that can be instantiated, ignoring failures. */
    public void releaseAll() {
        for (PluginInfo info : plugins()) {
            if (info.kind() != PluginKind.MODULE) {
                continue;
            }
            try {
                newModule(info.id()).release();
            } catch (RuntimeException ignored) {
                // a plugin that cannot release must not break shutdown
            }
        }
    }

    private void reject(String className, String reason) {
        rejected.add(className + " — " + reason);
    }

    private static boolean hasPublicNoArgConstructor(Class<?> type) {
        try {
            Constructor<?> ctor = type.getConstructor();
            return Modifier.isPublic(ctor.getModifiers());
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
