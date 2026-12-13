package io.github.markdechamps.arbiter.support;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads rendered pages by their data-testid attributes, the contract between the pages and these tests. */
public final class Html {
    private Html() {}

    public static boolean has(String html, String testId) {
        return html.contains("data-testid=\"" + testId + "\"");
    }

    /** The text directly inside the first element with the test id, trimmed; empty when there is none. */
    public static String textOf(String html, String testId) {
        Matcher m = Pattern.compile("data-testid=\"" + Pattern.quote(testId) + "\"[^>]*>([^<]*)<").matcher(html);
        return m.find() ? m.group(1).trim() : "";
    }

    public static List<String> textsOf(String html, String testId) {
        Matcher m = Pattern.compile("data-testid=\"" + Pattern.quote(testId) + "\"[^>]*>([^<]*)<").matcher(html);
        List<String> texts = new ArrayList<>();
        while (m.find()) {
            texts.add(m.group(1).trim());
        }
        return texts;
    }

    /** The opening tag of the first element with the test id; empty when there is none. */
    public static String openTagOf(String html, String testId) {
        Matcher m = Pattern.compile("<[^<>]*data-testid=\"" + Pattern.quote(testId) + "\"[^<>]*>").matcher(html);
        return m.find() ? m.group() : "";
    }

    /** One segment per element with the test id: from its start up to the start of the next one. */
    public static List<String> segments(String html, String testId) {
        String marker = "data-testid=\"" + testId + "\"";
        List<String> segments = new ArrayList<>();
        int from = html.indexOf(marker);
        while (from >= 0) {
            int next = html.indexOf(marker, from + marker.length());
            segments.add(next < 0 ? html.substring(from) : html.substring(from, next));
            from = next;
        }
        return segments;
    }
}
