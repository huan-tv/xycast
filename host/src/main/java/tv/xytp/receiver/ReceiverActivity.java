package tv.xytp.receiver;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import tv.xytp.receiver.bundle.AssetBundleSource;
import tv.xytp.receiver.bundle.BundleLoader;
import tv.xytp.receiver.bundle.BundleManifest;
import tv.xytp.receiver.bundle.BundleSource;
import tv.xytp.receiver.engine.Engine;
import tv.xytp.receiver.engine.NoopEngine;
import tv.xytp.spi.PluginInfo;
import tv.xytp.spi.PluginRegistry;
import tv.xytp.spi.Spi;
import tv.xytp.spi.XyModule;
import tv.xytp.spi.XyResult;

/**
 * The TV-side shell.
 *
 * <p>v0.1.0 does exactly one thing: it boots, discovers plugins, validates a bundle, hands it to
 * the engine interface and reports what happened. There is no casting protocol code in this
 * repository, so the screen doubles as the diagnostics view that proves the wiring works.
 */
public final class ReceiverActivity extends Activity {

    private Engine engine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView output = new TextView(this);
        output.setTypeface(Typeface.MONOSPACE);
        output.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        output.setTextIsSelectable(true);
        output.setTextColor(0xFF14181C);
        int pad = dp(28);
        output.setPadding(pad, pad, pad, pad);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFFFBFBF9);
        scroll.addView(output, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(scroll);

        output.setText(boot());
    }

    @Override
    protected void onDestroy() {
        if (engine != null) {
            engine.destroy();
        }
        super.onDestroy();
    }

    @SuppressWarnings("deprecation") // Build.CPU_ABI is the only ABI source below API 21
    private String boot() {
        StringBuilder out = new StringBuilder();
        out.append("xycast  Receiver Host\n");
        out.append("SPI ").append(Spi.VERSION).append("  ·  skeleton v0.1.0\n");
        out.append("--------------------------------------------------\n\n");

        out.append("device\n");
        out.append("  ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');
        out.append("  Android ").append(Build.VERSION.RELEASE)
                .append("  API ").append(Build.VERSION.SDK_INT).append('\n');
        out.append("  ABI ").append(Build.CPU_ABI).append("\n\n");

        PluginRegistry registry = new PluginRegistry();
        List<String> loadErrors = PluginScanner.scan(getAssets(), registry);

        out.append("plugins\n");
        List<PluginInfo> plugins = registry.plugins();
        if (plugins.isEmpty()) {
            out.append("  (none registered)\n");
        }
        for (PluginInfo info : plugins) {
            out.append("  ok  ").append(info.id())
                    .append("  ").append(info.kind())
                    .append("  ").append(info.className()).append('\n');
        }
        for (String error : loadErrors) {
            out.append("  !!  ").append(error).append('\n');
        }
        for (String error : registry.rejected()) {
            out.append("  !!  ").append(error).append('\n');
        }
        out.append('\n');

        String bundleId = null;
        out.append("bundle\n");
        try {
            BundleSource source = new AssetBundleSource(getAssets(), "samples/hello");
            BundleManifest manifest = BundleLoader.load(source);
            bundleId = manifest.id();
            out.append("  ").append(manifest.id()).append("  v").append(manifest.version()).append('\n');
            out.append("  name   ").append(manifest.name()).append('\n');
            out.append("  entry  ").append(manifest.entry()).append('\n');
        } catch (Exception e) {
            out.append("  !!  ").append(e).append('\n');
        }
        out.append('\n');

        out.append("engine\n");
        engine = new NoopEngine();
        try {
            if (bundleId == null) {
                out.append("  skipped: no loadable bundle\n");
            } else {
                BundleSource source = new AssetBundleSource(getAssets(), "samples/hello");
                BundleManifest manifest = BundleLoader.load(source);
                engine.mount(manifest, source);
                engine.start(bundleId);
                List<String> trace = ((NoopEngine) engine).trace();
                for (String step : trace) {
                    out.append("  ").append(engine.name()).append("  ").append(step).append('\n');
                }
            }
        } catch (Exception e) {
            out.append("  !!  ").append(e).append('\n');
        }
        out.append('\n');

        out.append("plugin call\n");
        try {
            XyModule echo = registry.newModule("echo");
            Map<String, String> params = new LinkedHashMap<String, String>();
            params.put("message", "hello from the host");
            XyResult result = echo.invoke("ping", params);
            out.append("  echo.ping -> ").append(result).append('\n');
            if (!result.data().isEmpty()) {
                out.append("  data       ").append(result.data()).append('\n');
            }
        } catch (Exception e) {
            out.append("  !!  ").append(e).append('\n');
        }
        out.append('\n');

        out.append("--------------------------------------------------\n");
        out.append("This repository ships no casting protocol code.\n");
        out.append("Protocol stacks are closed-source plugins behind the SPI.\n");
        out.append("Ready for an engine adapter: see docs/host.md\n");

        registry.releaseAll();
        return out.toString();
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }
}
