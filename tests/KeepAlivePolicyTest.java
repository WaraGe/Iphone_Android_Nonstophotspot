package com.ukbuild.padlinklab;

import android.content.SharedPreferences;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * Plain-JVM checks for the keep-alive pause rule. No JUnit or device needed.
 *
 * Regression: after "키보드 종료" keep-alive is suspended for the session. Leaving the app
 * (Activity.onStop, which runs on home press and screen off) must not hand the keyboard back
 * to keep-alive unless the user asked to connect again, so the saved toggle alone is not enough.
 */
public final class KeepAlivePolicyTest {
    static int checks;

    static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }

    static SharedPreferences prefs(final Map<String, Object> data) {
        return (SharedPreferences) Proxy.newProxyInstance(
            KeepAlivePolicyTest.class.getClassLoader(),
            new Class<?>[]{SharedPreferences.class},
            (proxy, method, args) -> {
                switch (method.getName()) {
                    case "getBoolean":
                        Object b = data.get(args[0]);
                        return b instanceof Boolean ? b : args[1];
                    case "getString":
                        Object s = data.get(args[0]);
                        return s instanceof String ? s : args[1];
                    case "getInt":
                        Object i = data.get(args[0]);
                        return i instanceof Integer ? i : args[1];
                    case "contains":
                        return data.containsKey(args[0]);
                    default:
                        return null;
                }
            });
    }

    static Map<String, Object> enabledFor(String address) {
        Map<String, Object> values = new HashMap<>();
        values.put("keepAlive", Boolean.TRUE);
        if (address != null) values.put("lastHidAddress", address);
        return values;
    }

    public static void main(String[] args) {
        // Normal background handover: toggle on, iPhone remembered, keyboard not stopped.
        check(AutoMonitor.keepAliveEnabled(prefs(enabledFor("AA:BB:CC:DD:EE:FF")), false),
            "enabled keep-alive with a remembered iPhone must allow the onStop handover");

        // Regression: "키보드 종료" sets keyboardPaused. onStop must not reload keep-alive then.
        check(!AutoMonitor.keepAliveEnabled(prefs(enabledFor("AA:BB:CC:DD:EE:FF")), true),
            "manual keyboard stop must block the onStop keep-alive handover");

        // Clearing the pause (explicit connect request) restores the handover.
        check(AutoMonitor.keepAliveEnabled(prefs(enabledFor("AA:BB:CC:DD:EE:FF")), false),
            "explicit connect must re-enable the handover");

        // Toggle off always wins, paused or not.
        Map<String, Object> off = enabledFor("AA:BB:CC:DD:EE:FF");
        off.put("keepAlive", Boolean.FALSE);
        check(!AutoMonitor.keepAliveEnabled(prefs(off), false), "toggle off must stay off");
        check(!AutoMonitor.keepAliveEnabled(prefs(off), true), "toggle off must stay off while paused");

        // No remembered iPhone: nothing to keep alive, and boot/automation stay off.
        check(!AutoMonitor.keepAliveEnabled(prefs(enabledFor("")), false), "empty address must disable keep-alive");
        check(!AutoMonitor.keepAliveEnabled(prefs(enabledFor(null)), false), "missing address must disable keep-alive");

        // Empty prefs (fresh install) are off and never throw.
        check(!AutoMonitor.keepAliveEnabled(prefs(new HashMap<>()), false), "fresh prefs must be off");
        check(!AutoMonitor.keepAliveEnabled(prefs(new HashMap<>()), true), "fresh prefs must be off while paused");

        System.out.println("KeepAlivePolicyTest: " + checks + " checks passed");
    }
}
