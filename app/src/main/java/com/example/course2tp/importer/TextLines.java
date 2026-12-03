package com.example.course2tp.importer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TextLines {

    public static final class Line {
        public final int page;
        public final String text;

        public Line(int page, String text) {
            this.page = page;
            this.text = text;
        }
    }

    private static final Pattern CODE_HINT = Pattern.compile("[;()]|:=");
    private static final Pattern ONLY_DIGITS = Pattern.compile("\\d{1,3}");
    private static final Pattern NUMBERED = Pattern.compile("^(\\d{1,3})\\s+(.+)$");
    private static final Pattern TRAILING_NUM = Pattern.compile("\\s+\\d{1,2}$");
    private static final Pattern CID = Pattern.compile("\\(cid:\\d+\\)");
    private static final Pattern PRIVATE_USE = Pattern.compile("[\\uE000-\\uF8FF]");
    private static final Pattern BULLET_START = Pattern.compile("^[\\uE000-\\uF8FF]\\s*");

    private TextLines() { }

    public static List<Line> clean(List<String> pages, boolean stripCodeNumbers) {
        List<String> headers = findRunningHeaders(pages);
        List<Line> out = new ArrayList<>();
        int expected = 1;
        boolean lastWasPageNumber = false;

        for (int p = 0; p < pages.size(); p++) {
            for (String raw : pages.get(p).split("\\r?\\n")) {
                String s = BULLET_START.matcher(raw.trim()).replaceFirst("\u2022 ");
                s = PRIVATE_USE.matcher(CID.matcher(s).replaceAll("")).replaceAll("").trim();                boolean wasDigits = ONLY_DIGITS.matcher(s).matches();

                boolean hadHeader = false;
                for (String h : headers) {
                    if (s.contains(h)) {
                        s = s.replace(h, " ").trim();
                        hadHeader = true;
                    }
                }
                if (hadHeader && !out.isEmpty() && !lastWasPageNumber) {
                    Line prev = out.get(out.size() - 1);
                    String fixed = TRAILING_NUM.matcher(prev.text).replaceFirst("");
                    if (!fixed.equals(prev.text) && !fixed.isEmpty()) {
                        out.set(out.size() - 1, new Line(prev.page, fixed));
                    }
                }
                if (!hadHeader && !s.isEmpty()) lastWasPageNumber = wasDigits;

                if (stripCodeNumbers) {
                    if (ONLY_DIGITS.matcher(s).matches() && Integer.parseInt(s) == expected) {
                        expected++;
                        continue;
                    }
                    Matcher m = NUMBERED.matcher(s);
                    if (m.matches()) {
                        int n = Integer.parseInt(m.group(1));
                        if (n == expected || n == 1) {
                            expected = n + 1;
                            s = m.group(2);
                        }
                    }
                }

                if (s.isEmpty() || ONLY_DIGITS.matcher(s).matches()
                        || DocPatterns.DOT_LEADER.matcher(s).find()) {
                    continue;
                }
                out.add(new Line(p + 1, s));
            }
        }
        return out;
    }

    private static List<String> findRunningHeaders(List<String> pages) {
        Map<String, Set<Integer>> seen = new HashMap<>();
        for (int p = 0; p < pages.size(); p++) {
            for (String raw : pages.get(p).split("\\r?\\n")) {
                String t = raw.trim();
                if (t.length() >= 25 && !CODE_HINT.matcher(t).find()) {
                    seen.computeIfAbsent(t, k -> new HashSet<>()).add(p);
                }
            }
        }
        List<String> headers = new ArrayList<>();
        for (Map.Entry<String, Set<Integer>> e : seen.entrySet()) {
            if (e.getValue().size() >= 2) headers.add(e.getKey());
        }
        headers.sort((a, b) -> b.length() - a.length());
        return headers;
    }
}