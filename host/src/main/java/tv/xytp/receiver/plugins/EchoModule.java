package tv.xytp.receiver.plugins;

import java.util.LinkedHashMap;
import java.util.Map;

import tv.xytp.spi.PluginKind;
import tv.xytp.spi.XyModule;
import tv.xytp.spi.XyPlugin;
import tv.xytp.spi.XyResult;

/**
 * Minimal plugin, kept in the host so the registration and invocation path can be verified on a
 * device without any closed-source artifact.
 */
@XyPlugin(id = "echo", kind = PluginKind.MODULE)
public final class EchoModule implements XyModule {

    @Override
    public String name() {
        return "Echo (sample)";
    }

    @Override
    public XyResult invoke(String action, Map<String, String> params) {
        if (!"ping".equals(action)) {
            return XyResult.error("unknown action: " + action);
        }
        Map<String, String> data = new LinkedHashMap<String, String>();
        data.put("echo", params == null ? "" : String.valueOf(params.get("message")));
        return XyResult.ok("pong", data);
    }

    @Override
    public void release() {
        // nothing to release
    }
}
