package tv.xytp.receiver.bundle;

import android.content.res.AssetManager;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Reads a bundle packaged under {@code assets/}. */
public final class AssetBundleSource implements BundleSource {

    private final AssetManager assets;
    private final String root;

    public AssetBundleSource(AssetManager assets, String root) {
        this.assets = assets;
        this.root = root.endsWith("/") ? root.substring(0, root.length() - 1) : root;
    }

    @Override
    public String readText(String path) throws IOException {
        InputStream in = null;
        try {
            in = assets.open(root + "/" + path);
            ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toString("UTF-8");
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                    // nothing useful to do on close failure
                }
            }
        }
    }

    @Override
    public boolean exists(String path) {
        InputStream in = null;
        try {
            in = assets.open(root + "/" + path);
            return true;
        } catch (IOException e) {
            return false;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                    // ignore
                }
            }
        }
    }
}
