package android.content.res;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AssetManager {
    public AssetManager() {}

    public InputStream open(String fileName) throws IOException {
        Path root = andwind.launcher.RuntimeContext.getAppRoot().resolve("assets");
        Path p = root.resolve(fileName);
        if (!Files.exists(p)) {
            throw new IOException("asset 不存在: " + fileName);
        }
        return Files.newInputStream(p);
    }

    public InputStream open(String fileName, int accessMode) throws IOException {
        return open(fileName);
    }

    public String[] list(String path) throws IOException {
        File dir = andwind.launcher.RuntimeContext.getAppRoot().resolve("assets")
                .resolve(path).toFile();
        String[] r = dir.list();
        return r == null ? new String[0] : r;
    }

    public boolean exists(String fileName) {
        return Files.exists(andwind.launcher.RuntimeContext.getAppRoot()
                .resolve("assets").resolve(fileName));
    }

    public long getSize(String fileName) throws IOException {
        return Files.size(andwind.launcher.RuntimeContext.getAppRoot()
                .resolve("assets").resolve(fileName));
    }

    public void close() {}

    public static String getGlobalAssetManagerPointer() {
        return "andwind-assetmanager";
    }
}
