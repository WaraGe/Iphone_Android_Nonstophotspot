package com.ukbuild.padlink;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Plain-JVM checks for the in-app updater's HTTP failure classification and metadata files.
 *
 * GitHub answers 403/429 when the unauthenticated updater hits a rate limit. That case used to
 * fall through to "check your internet connection", which is misleading; it must be treated as
 * a temporary server limit instead. Run from the repository root so update-v2.json can be read.
 */
public final class UpdatesTest {
    static int checks;

    static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }

    static String read(String path) throws Exception {
        return new String(Files.readAllBytes(new File(path).toPath()), StandardCharsets.UTF_8);
    }

    static String group(String pattern, String text) {
        Matcher m = Pattern.compile(pattern).matcher(text);
        return m.find() ? m.group(1) : null;
    }

    public static void main(String[] args) throws Exception {
        check(Updates.rateLimited(403), "403 must be treated as a temporary rate limit");
        check(Updates.rateLimited(429), "429 must be treated as a temporary rate limit");
        check(!Updates.rateLimited(404), "404 is not a rate limit");
        check(!Updates.rateLimited(500), "500 is not a rate limit");
        check(!Updates.rateLimited(200), "200 is not a rate limit");
        check(!Updates.rateLimited(-1), "unknown code is not a rate limit");

        // The user-facing messages must be distinct so the rate limit can be told apart.
        check(!Updates.RATE_LIMITED.equals(Updates.CHECK_FAILED), "rate-limit text must differ from the generic check failure");
        check(!Updates.RATE_LIMITED.equals(Updates.DOWNLOAD_FAILED), "rate-limit text must differ from the generic download failure");

        // HttpStatus carries the response code.
        Updates.HttpStatus status = new Updates.HttpStatus(429);
        check(status.code == 429, "HttpStatus must keep the code");
        check(status instanceof java.io.IOException, "HttpStatus must be an IOException");

        // update-v2.json must describe the same build as the manifest (release consistency).
        String update = read("update-v2.json").trim();
        String manifest = read("AndroidManifest.xml");
        String version = group("\"version\"\\s*:\\s*\"([^\"]+)\"", update);
        String code = group("\"versionCode\"\\s*:\\s*(\\d+)", update);
        String sha = group("\"sha256\"\\s*:\\s*\"([^\"]+)\"", update);
        check(version != null && version.equals(group("android:versionName=\"([^\"]+)\"", manifest)),
            "update-v2.json version must match AndroidManifest versionName");
        check(code != null && code.equals(group("android:versionCode=\"([^\"]+)\"", manifest)),
            "update-v2.json versionCode must match AndroidManifest versionCode");
        check(sha != null && sha.matches("[0-9a-f]{64}"), "update-v2.json sha256 must be a lowercase 64-hex digest");
        check(update.split("\n").length == 1, "update-v2.json must stay a one-line JSON object");
        check(update.replace(" ", "").contains("\"package\":\"com.ukbuild.padlink\""), "PadLink package required");
        check(Updates.META.startsWith("https://") && Updates.META.endsWith("/main/update-v2.json"), "metadata URL changed");

        System.out.println("UpdatesTest: " + checks + " checks passed");
    }
}
