import java.net.URL;
import java.net.URLClassLoader;

public class LoadTest {
    public static void main(String[] args) throws Exception {
        URL jar = java.nio.file.Paths.get(args[0]).toUri().toURL();
        URLClassLoader cl = new URLClassLoader(new URL[]{jar}, LoadTest.class.getClassLoader());
        Class<?> c = Class.forName(args[1], true, cl);
        System.out.println("loaded: " + c.getName() + " from " + c.getProtectionDomain().getCodeSource().getLocation());
    }
}
