package tv.xytp.spi;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contract self-check.
 *
 * <p>Runs on a plain JVM so the registration rules can be verified without a device, an emulator
 * or the Android SDK. Any change to this module that breaks a rule below fails the build.
 *
 * <p>Run: {@code ./gradlew :spi:selfCheck}
 */
public final class SelfCheck {

    private static int failures;

    public static void main(String[] args) {
        PluginRegistry registry = new PluginRegistry();

        check("good module registers", registry.register(GoodModule.class));
        check("duplicate id refused", !registry.register(GoodModuleAgain.class));
        check("missing @XyPlugin refused", !registry.register(NoAnnotation.class));
        check("kind/interface mismatch refused", !registry.register(WrongKind.class));
        check("minSpi above host refused", !registry.register(FutureSpi.class));
        check("module without no-arg ctor refused", !registry.register(NoCtorModule.class));
        check("component registers", registry.register(SampleComponent.class));

        check("exactly two plugins kept", registry.plugins().size() == 2);
        check("rejections reported, not thrown", registry.rejected().size() == 5);

        try {
            registry.newModule("does.not.exist");
            check("unknown id throws", false);
        } catch (IllegalStateException expected) {
            check("unknown id throws", true);
        }

        try {
            registry.newModule("sample.component");
            check("newModule on a COMPONENT throws", false);
        } catch (IllegalStateException expected) {
            check("newModule on a COMPONENT throws", true);
        }

        XyModule module = registry.newModule("sample.good");
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put("message", "hi");
        XyResult result = module.invoke("ping", params);
        check("invoke returns ok", result.isOk());
        check("invoke echoes data", "hi".equals(result.data().get("echo")));
        check("unknown action is an error result", !module.invoke("nope", params).isOk());

        for (String rejection : registry.rejected()) {
            System.out.println("    rejected: " + rejection);
        }

        if (failures > 0) {
            System.out.println("\nSPI self-check FAILED: " + failures + " rule(s) broken");
            System.exit(1);
        }
        System.out.println("\nSPI self-check passed (SPI " + Spi.VERSION + ")");
    }

    private static void check(String what, boolean ok) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + what);
        if (!ok) {
            failures++;
        }
    }

    // ---------------------------------------------------------------- fixtures

    @XyPlugin(id = "sample.good", kind = PluginKind.MODULE)
    public static final class GoodModule implements XyModule {
        public String name() {
            return "good";
        }

        public XyResult invoke(String action, Map<String, String> params) {
            if (!"ping".equals(action)) {
                return XyResult.error("unknown action: " + action);
            }
            Map<String, String> data = new LinkedHashMap<String, String>();
            data.put("echo", params == null ? "" : String.valueOf(params.get("message")));
            return XyResult.ok("pong", data);
        }

        public void release() {
        }
    }

    @XyPlugin(id = "sample.good", kind = PluginKind.MODULE)
    public static final class GoodModuleAgain implements XyModule {
        public String name() {
            return "good again";
        }

        public XyResult invoke(String action, Map<String, String> params) {
            return XyResult.ok("pong");
        }

        public void release() {
        }
    }

    public static final class NoAnnotation implements XyModule {
        public String name() {
            return "no annotation";
        }

        public XyResult invoke(String action, Map<String, String> params) {
            return XyResult.ok("");
        }

        public void release() {
        }
    }

    @XyPlugin(id = "sample.wrongkind", kind = PluginKind.MODULE)
    public static final class WrongKind implements XyComponent {
        public String name() {
            return "wrong kind";
        }
    }

    @XyPlugin(id = "sample.future", kind = PluginKind.MODULE, minSpi = 99)
    public static final class FutureSpi implements XyModule {
        public String name() {
            return "future";
        }

        public XyResult invoke(String action, Map<String, String> params) {
            return XyResult.ok("");
        }

        public void release() {
        }
    }

    @XyPlugin(id = "sample.noctor", kind = PluginKind.MODULE)
    public static final class NoCtorModule implements XyModule {
        public NoCtorModule(String unused) {
        }

        public String name() {
            return "no ctor";
        }

        public XyResult invoke(String action, Map<String, String> params) {
            return XyResult.ok("");
        }

        public void release() {
        }
    }

    @XyPlugin(id = "sample.component", kind = PluginKind.COMPONENT)
    public static final class SampleComponent implements XyComponent {
        public String name() {
            return "sample";
        }
    }

    private SelfCheck() {
    }
}
