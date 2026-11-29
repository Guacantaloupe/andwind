package andwind.res;

import android.content.Context;
import android.view.View;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class ResourceStore {
    private static Path appDir;
    private static ArscReader arsc;
    private static final Map<String, byte[]> layoutCache = new HashMap<>();

    private ResourceStore() {}

    public static void init(Path dir) throws IOException {
        appDir = dir;
        Path arscPath = dir.resolve("resources.arsc");
        if (Files.exists(arscPath)) {
            arsc = ArscReader.parse(Files.readAllBytes(arscPath));
        }
    }

    public static String getString(int resId) {
        if (arsc == null) {
            return null;
        }
        return arsc.strings.get(resId);
    }

    public static String getLayoutPath(int resId) {
        if (arsc == null) {
            return null;
        }
        return arsc.layoutPaths.get(resId);
    }

    public static View inflateLayout(int resId, Context context) {
        if (arsc == null) {
            throw new IllegalStateException("resources.arsc 未加载");
        }
        String path = arsc.layoutPaths.get(resId);
        if (path == null) {
            throw new IllegalStateException("layout 资源未找到: 0x" + Integer.toHexString(resId));
        }
        try {
            byte[] xml = layoutCache.computeIfAbsent(path, p -> {
                try {
                    return Files.readAllBytes(appDir.resolve(p));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            AxmlReader.Node root = AxmlReader.parse(xml);
            return LayoutInflater.inflate(root, context);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("inflate 失败: " + path, e);
        }
    }
}
