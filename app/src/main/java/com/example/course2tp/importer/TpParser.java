package com.example.course2tp.importer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TpParser {

    public static final class Q {
        public String label = "";
        public String text = "";
    }

    public static final class Ex {
        public int number;
        public String title = "";
        public int page;
        public String statement = "";
        public final List<Q> questions = new ArrayList<>();
    }

    private TpParser() { }

    public static List<Ex> parse(List<TextLines.Line> lines, Pattern header, Pattern sub) {
        return parse(lines, header, sub, false);
    }

    public static List<Ex> parse(List<TextLines.Line> lines, Pattern header, Pattern sub,
                                 boolean reflow) {
        List<Ex> out = new ArrayList<>();
        Ex current = null;
        List<String> body = new ArrayList<>();

        for (TextLines.Line line : lines) {
            Matcher h = header.matcher(line.text);
            if (h.matches()) {
                finish(current, body, sub, reflow, out);
                current = new Ex();
                current.number = Integer.parseInt(h.group(1));
                current.title = h.group(2) == null ? "" : h.group(2).trim();
                current.page = line.page;
                body = new ArrayList<>();
            } else if (DocPatterns.SECTION_HEADING.matcher(line.text).matches()) {
                finish(current, body, sub, reflow, out);
                current = null;
                body = new ArrayList<>();
            } else if (current != null) {
                body.add(line.text);
            }
        }
        finish(current, body, sub, reflow, out);
        return out;
    }

    private static void finish(Ex ex, List<String> body, Pattern sub, boolean reflow,
                               List<Ex> out) {
        if (ex == null) return;
        String raw = String.join("\n", body).trim();
        ex.statement = reflow ? Reflow.apply(raw, sub) : raw;

        Q current = null;
        StringBuilder text = new StringBuilder();
        for (String line : body) {
            Matcher m = sub.matcher(line);
            if (m.matches()) {
                if (current != null) current.text = shape(text, sub, reflow);
                current = new Q();
                current.label = m.group(1).toLowerCase();
                ex.questions.add(current);
                text.setLength(0);
                text.append(m.group(2));
            } else if (current != null) {
                text.append('\n').append(line);
            }
        }
        if (current != null) current.text = shape(text, sub, reflow);

        if (ex.questions.isEmpty()) {
            Q single = new Q();
            single.text = ex.statement;
            ex.questions.add(single);
        }
        out.add(ex);
    }

    private static String shape(StringBuilder text, Pattern sub, boolean reflow) {
        String value = text.toString().trim();
        return reflow ? Reflow.apply(value, sub) : value;
    }
}