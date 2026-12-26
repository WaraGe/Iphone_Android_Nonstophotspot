package com.ukbuild.padlinklab;

import android.content.SharedPreferences;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Plain-JVM checks for Recents. No JUnit or device needed.
 *
 * Compile against the Android platform stub jar and the compiled app classes, for example:
 *   javac -encoding UTF-8 -cp "$ANDROID_HOME/platforms/android-35/android.jar" \
 *       -d build/test-classes src/Recents.java tests/RecentsTest.java
 *   java -cp "build/test-classes:$ANDROID_HOME/platforms/android-35/android.jar" \
 *       com.ukbuild.padlinklab.RecentsTest
 */
public final class RecentsTest {
    static int checks;

    static final class FakeTask implements Recents.Task {
        final String name;
        boolean excluded;
        int calls;
        boolean throwSecurity;
        FakeTask(String name) { this.name = name; }
        public void setExcludeFromRecents(boolean exclude) {
            calls++;
            if (throwSecurity) throw new SecurityException("blocked");
            excluded = exclude;
        }
    }

    static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }

    static SharedPreferences fakePrefs(final Map<String, Object> data) {
        return (SharedPreferences) Proxy.newProxyInstance(
            RecentsTest.class.getClassLoader(),
            new Class<?>[]{SharedPreferences.class},
            (proxy, method, args) -> {
                switch (method.getName()) {
                    case "getBoolean":
                        Object value = data.get(args[0]);
                        return value instanceof Boolean ? value : args[1];
                    case "edit":
                        return fakeEditor(data);
                    case "contains":
                        return data.containsKey(args[0]);
                    default:
                        return null;
                }
            });
    }

    static SharedPreferences.Editor fakeEditor(final Map<String, Object> data) {
        return (SharedPreferences.Editor) Proxy.newProxyInstance(
            RecentsTest.class.getClassLoader(),
            new Class<?>[]{SharedPreferences.Editor.class},
            (proxy, method, args) -> {
                switch (method.getName()) {
                    case "putBoolean":
                        data.put((String) args[0], args[1]);
                        return proxy;
                    case "apply":
                    case "commit":
                        return true;
                    default:
                        return proxy;
                }
            });
    }

    public static void main(String[] args) {
        // Default OFF, key naming kept for upgrade compatibility.
        Map<String, Object> values = new HashMap<>();
        SharedPreferences prefs = fakePrefs(values);
        check("updates".equals(Recents.PREFS), "prefs file must stay 'updates'");
        check("hideFromRecents".equals(Recents.KEY), "preference key changed");
        check(!Recents.enabled(prefs), "default must be OFF");
        check(!Recents.enabled(null), "null prefs must read as OFF");

        // Toggle on and off persists.
        Recents.setEnabled(prefs, true);
        check(Recents.enabled(prefs), "enabling must persist");
        Recents.setEnabled(prefs, false);
        check(!Recents.enabled(prefs), "disabling must persist");

        // Enabling applies exclude=true to every task.
        final List<Recents.Task> tasks = new ArrayList<>(Arrays.asList(
            new FakeTask("main"), new FakeTask("secondary")));
        int updated = Recents.apply(() -> tasks, true);
        check(updated == 2, "expected 2 updated, got " + updated);
        for (Recents.Task task : tasks) check(((FakeTask) task).excluded, "task must be excluded");

        // Disabling clears the flag on the same tasks (dynamic ON/OFF).
        updated = Recents.apply(() -> tasks, false);
        check(updated == 2, "expected 2 updated on disable, got " + updated);
        for (Recents.Task task : tasks) check(!((FakeTask) task).excluded, "task must be visible again");

        // Missing ActivityManager source is reported as unavailable, not a crash.
        check(Recents.apply(null, true) == Recents.UNAVAILABLE, "null source must be unavailable");

        // ROMs that throw SecurityException from getAppTasks() are contained.
        check(Recents.apply(() -> { throw new SecurityException("denied"); }, true) == Recents.UNAVAILABLE,
            "SecurityException from appTasks must be unavailable");
        check(Recents.apply(() -> { throw new IllegalStateException("rom"); }, false) == Recents.UNAVAILABLE,
            "RuntimeException from appTasks must be unavailable");

        // Zero tasks (common on some Chinese ROMs once the task is hidden) is not an error.
        check(Recents.apply(ArrayList::new, true) == Recents.EMPTY, "empty list must return EMPTY");
        check(Recents.apply(() -> null, true) == Recents.EMPTY, "null list must return EMPTY");

        // Individual bad entries must not block the others.
        FakeTask ok = new FakeTask("ok");
        FakeTask denied = new FakeTask("denied");
        denied.throwSecurity = true;
        updated = Recents.apply(() -> Arrays.asList(denied, null, ok), true);
        check(updated == 1, "only reachable tasks count, got " + updated);
        check(ok.excluded && !denied.excluded, "reachable task must be updated despite failures");

        // All tasks rejecting the call reports 0 so the UI can revert.
        FakeTask blocked = new FakeTask("blocked");
        blocked.throwSecurity = true;
        check(Recents.apply(() -> Arrays.asList(blocked), true) == 0, "all failing must return 0");

        // Repeated application is idempotent and calls every handle each time.
        final FakeTask repeat = new FakeTask("repeat");
        Recents.apply(() -> Arrays.asList(repeat), true);
        Recents.apply(() -> Arrays.asList(repeat), true);
        check(repeat.calls == 2 && repeat.excluded, "repeated apply must stay excluded");

        System.out.println("RecentsTest: " + checks + " checks passed");
    }
}
