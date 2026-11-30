package andwind.launcher;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.os.Looper;

public final class Main {
    private Main() {}

    public static void main(String[] args) throws Exception {
        System.setOut(new java.io.PrintStream(
                new java.io.FileOutputStream(java.io.FileDescriptor.out), true,
                java.nio.charset.StandardCharsets.UTF_8));
        if (args.length < 1) {
            System.err.println("usage: java -cp andwind.jar andwind.launcher.Main <app-dir>");
            System.exit(2);
        }
        Path appDir = Paths.get(args[0]);

        String analysisJson = Files.readString(appDir.resolve("analysis.json"));
        String pkg = regex(analysisJson, "\"package\"\\s*:\\s*\"([^\"]+)\"", "com.andwind.unknown");
        String activity = regex(analysisJson,
                "\"launcher_activities\"\\s*:\\s*\\[\\s*\"([^\"]+)\"", null);
        String application = regex(analysisJson, "\"application\"\\s*:\\s*\"([^\"]+)\"", null);
        if (activity == null) {
            throw new IllegalStateException("analysis.json 中没有 launcher activity");
        }
        if (activity.startsWith(".")) {
            activity = pkg + activity;
        } else if (!activity.contains(".")) {
            activity = pkg + "." + activity;
        }

        RuntimeContext.init(pkg, appDir.resolve("runtime-data"));
        RuntimeContext.setAppRoot(appDir);
        try {
            andwind.res.ResourceStore.init(appDir);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("ResourceStore 初始化失败", e);
        }

        URL appJar = appDir.resolve("translated/app.jar").toUri().toURL();
        ClassLoader cl = new AndwindClassLoader(new URL[] {appJar},
                Main.class.getClassLoader());

        System.out.println("[andwind] package=" + pkg + " application=" + application
                + " activity=" + activity);

        final String activityName = activity;
        final String applicationName = application;
        final ClassLoader appLoader = cl;
        final Throwable[] error = new Throwable[1];
        Thread uiThread = new Thread(() -> {
            try {
                Looper.prepare();
                RuntimeContext.setMainLooper(Looper.myLooper());
                andwind.ui.PlatformUI.init(pkg);

                Class<?> contextClass = Class.forName("android.content.Context", true, appLoader);
                Class<?> bundleClass = Class.forName("android.os.Bundle", true, appLoader);

                if (applicationName != null && !applicationName.isEmpty()) {
                    try {
                        Class<?> appClass = Class.forName(applicationName, true, appLoader);
                        Constructor<?> ctor = appClass.getDeclaredConstructor();
                        ctor.setAccessible(true);
                        Object app = ctor.newInstance();
                        if (app instanceof android.app.Application) {
                            android.app.ActivityThread.registerApplication((android.app.Application) app);
                        }
                        try {
                            Method attach = appClass.getMethod("attachBaseContext", contextClass);
                            attach.invoke(app, new Object[] {
                                    andwind.launcher.RuntimeContext.createStubContext() });
                        } catch (NoSuchMethodException e) {
                            // ignore
                        }
                        Method onCreate = appClass.getMethod("onCreate");
                        onCreate.invoke(app);
                        System.out.println("[andwind] Application.onCreate 完成: " + application);
                    } catch (Throwable t) {
                        System.out.println("[andwind] Application 阶段异常（继续尝试 Activity）:");
                        t.printStackTrace();
                    }
                }

                Class<?> activityClass = Class.forName(activityName, true, appLoader);
                Constructor<?> ctor = activityClass.getDeclaredConstructor();
                ctor.setAccessible(true);
                Object instance = ctor.newInstance();
                Method onCreate = activityClass.getMethod("onCreate", bundleClass);
                onCreate.invoke(instance, new Object[] {null});
                System.out.println("[andwind] Activity.onCreate 完成，进入消息循环");
                Looper.loop();
            } catch (Throwable t) {
                error[0] = t;
                t.printStackTrace();
            }
        }, "andwind-ui");
        uiThread.start();
        String autostop = System.getProperty("andwind.autostop");
        if (autostop != null) {
            long ms = Long.parseLong(autostop);
            new Thread(() -> {
                try {
                    Thread.sleep(ms);
                    System.out.println("[andwind] autostop 触发，退出");
                    System.exit(0);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "andwind-autostop").start();
        }
        uiThread.join();
        if (error[0] != null) {
            System.exit(1);
        }
    }

    private static String regex(String text, String pattern, String def) {
        Matcher m = Pattern.compile(pattern).matcher(text);
        return m.find() ? m.group(1) : def;
    }
}
