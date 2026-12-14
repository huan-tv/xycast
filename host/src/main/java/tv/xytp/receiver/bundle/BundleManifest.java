package tv.xytp.receiver.bundle;

import org.json.JSONObject;

import java.io.IOException;

/** Parsed {@code manifest.json} of a bundle. */
public final class BundleManifest {

    private final String id;
    private final String name;
    private final String version;
    private final String entry;
    private final int minSpi;

    private BundleManifest(String id, String name, String version, String entry, int minSpi) {
        this.id = id;
        this.name = name;
        this.version = version;
        this.entry = entry;
        this.minSpi = minSpi;
    }

    public static BundleManifest parse(String raw) throws IOException {
        JSONObject json;
        try {
            json = new JSONObject(raw);
        } catch (Exception e) {
            throw new IOException("manifest.json is not valid JSON: " + e.getMessage());
        }
        String id = required(json, "id");
        String entry = required(json, "entry");
        return new BundleManifest(
                id,
                json.optString("name", id),
                json.optString("version", "0.0.0"),
                entry,
                json.optInt("minSpi", 1));
    }

    private static String required(JSONObject json, String key) throws IOException {
        String value = json.optString(key, "").trim();
        if (value.isEmpty()) {
            throw new IOException("manifest.json is missing required field '" + key + "'");
        }
        return value;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String version() {
        return version;
    }

    public String entry() {
        return entry;
    }

    public int minSpi() {
        return minSpi;
    }
}
