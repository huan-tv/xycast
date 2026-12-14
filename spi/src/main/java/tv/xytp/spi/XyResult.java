package tv.xytp.spi;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Outcome of one {@link XyModule#invoke(String, Map)} call. */
public final class XyResult {

    private final boolean ok;
    private final String message;
    private final Map<String, String> data;

    private XyResult(boolean ok, String message, Map<String, String> data) {
        this.ok = ok;
        this.message = message == null ? "" : message;
        this.data = data == null
                ? Collections.<String, String>emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<String, String>(data));
    }

    public static XyResult ok(String message) {
        return new XyResult(true, message, null);
    }

    public static XyResult ok(String message, Map<String, String> data) {
        return new XyResult(true, message, data);
    }

    public static XyResult error(String message) {
        return new XyResult(false, message, null);
    }

    public boolean isOk() {
        return ok;
    }

    public String message() {
        return message;
    }

    public Map<String, String> data() {
        return data;
    }

    @Override
    public String toString() {
        return (ok ? "ok" : "error") + "(" + message + ")";
    }
}
