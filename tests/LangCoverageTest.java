package com.ukbuild.padlinklab;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Plain-JVM checks that all five languages stay in step with the UI text.
 *
 * Run from the repository root: every Korean string literal outside Lang.java must have an
 * entry in Lang.words with English, Simplified Chinese, Japanese and Russian translations.
 * Regression: v1.5.0 added "키보드 연결이 변경됐습니다" (HotspotService) without a translation,
 * so non-Korean users saw Korean in the toast and in the recent log.
 */
public final class LangCoverageTest {
    static int checks;
    static final Pattern KOREAN = Pattern.compile("[\\uAC00-\\uD7A3]");
    static final Pattern LITERAL = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"");
    /** Literals that are intentionally not dictionary keys. */
    static final Set<String> ALLOWED = new HashSet<>(Arrays.asList(
        "한국어", "새 버전 v", "을 설치할 수 있습니다.", "다운로드 중 · "));

    static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }

    /** Turns a source literal (with \n, \" escapes) into the runtime string Lang.words stores. */
    static String unescape(String s) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                switch (next) {
                    case 'n': out.append('\n'); break;
                    case 't': out.append('\t'); break;
                    case 'r': out.append('\r'); break;
                    case '"': out.append('"'); break;
                    case '\'': out.append('\''); break;
                    case '\\': out.append('\\'); break;
                    default: out.append('\\').append(next);
                }
            } else out.append(ch);
        }
        return out.toString();
    }

    public static void main(String[] args) throws Exception {
        Map<String, String[]> words = Lang.words;
        check(words.size() > 300, "Lang dictionary looks incomplete: " + words.size());

        List<String> broken = new ArrayList<>();
        for (Map.Entry<String, String[]> entry : words.entrySet()) {
            String key = entry.getKey();
            String[] values = entry.getValue();
            if (!KOREAN.matcher(key).find()) broken.add("key is not Korean: " + key);
            if (values == null || values.length != 4) {
                broken.add("expected 4 translations: " + key);
                continue;
            }
            for (int i = 0; i < values.length; i++) {
                if (values[i] == null || values[i].trim().isEmpty()) broken.add("blank translation " + (i + 1) + ": " + key);
                else if (KOREAN.matcher(values[i]).find() && !values[i].equals(key)) broken.add("Korean left in translation " + (i + 1) + ": " + key);
                else if (values[i].equals(key)) broken.add("untranslated slot " + (i + 1) + ": " + key);
            }
        }
        check(broken.isEmpty(), "Lang dictionary problems: " + broken);

        File dir = new File(args.length > 0 ? args[0] : "src");
        File[] files = dir.listFiles((d, name) -> name.endsWith(".java") && !name.equals("Lang.java"));
        check(files != null && files.length > 0, "run from the repository root; src/*.java not found");

        List<String> missing = new ArrayList<>();
        List<String> missingKeys = new ArrayList<>();
        Pattern direct = Pattern.compile("Lang\\.t\\([^,\\n]+,\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
        for (File file : files) {
            for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
                Matcher directMatch = direct.matcher(line);
                while (directMatch.find()) {
                    String key = unescape(directMatch.group(1));
                    if (!words.containsKey(key)) missingKeys.add(file.getName() + ": " + key);
                }
                Matcher m = LITERAL.matcher(line);
                while (m.find()) {
                    String text = unescape(m.group(1));
                    if (KOREAN.matcher(text).find() && !ALLOWED.contains(text) && !words.containsKey(text)) {
                        missing.add(file.getName() + ": " + text);
                    }
                }
            }
        }
        check(missing.isEmpty(), "Korean UI text without a Lang entry: " + missing);
        check(missingKeys.isEmpty(), "Lang.t lookup to an unknown key: " + missingKeys);

        // Texts added with the 1.6.0 repair round.
        for (String key : new String[]{"키보드 연결이 변경됐습니다", "자동 끄기 · 잠금 상태", "업데이트 서버 응답 제한 · 잠시 후 다시 시도하세요."}) {
            check(words.containsKey(key), "missing translation entry: " + key);
        }

        System.out.println("LangCoverageTest: " + checks + " checks passed (" + words.size() + " entries)");
    }
}
