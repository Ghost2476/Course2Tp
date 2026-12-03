package com.example.course2tp.importer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class StatementParser {

    public static final class Item {
        public final String text;
        public final int level;

        public Item(String text, int level) {
            this.text = text;
            this.level = level;
        }
    }

    public static final class Parts {
        public final List<String> task = new ArrayList<>();
        public final List<Item> requirements = new ArrayList<>();
        public final List<String> alsoDo = new ArrayList<>();
        public final List<String> notes = new ArrayList<>();
    }

    private static final Pattern TOP = Pattern.compile("^\\u2022\\s+(.*)$");
    private static final Pattern SUB = Pattern.compile("^[-\\u2013]\\s+(.*)$");
    private static final Pattern NOTE = Pattern.compile(
            "^(?:N\\.?B\\.?|Note|Remarque|Attention|Hint|Indice)(?=[\\s:.]|$).*$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern SENTENCE_BREAK = Pattern.compile("(?<=[.!?])\\s+(?=\\p{Lu})");

    private StatementParser() { }

    public static Parts parse(String statement) {
        Parts parts = new Parts();
        if (statement == null) return parts;
        boolean seenTop = false;
        boolean seenBullet = false;

        for (String raw : statement.split("\\n")) {
            String t = raw.trim();
            if (t.isEmpty()) continue;
            Matcher top = TOP.matcher(t);
            Matcher sub = SUB.matcher(t);
            if (NOTE.matcher(t).matches()) {
                parts.notes.add(t);
            } else if (top.matches()) {
                seenTop = true;
                seenBullet = true;
                parts.requirements.add(new Item(top.group(1).trim(), 1));
            } else if (sub.matches()) {
                seenBullet = true;
                parts.requirements.add(new Item(sub.group(1).trim(), seenTop ? 2 : 1));
            } else if (!seenBullet) {
                parts.task.add(t);
            } else {
                parts.alsoDo.add(t);
            }
        }
        if (!seenBullet && parts.alsoDo.isEmpty()) splitProse(parts);
        return parts;
    }

    private static void splitProse(Parts parts) {
        String joined = String.join(" ", parts.task).trim();
        String[] sentences = SENTENCE_BREAK.split(joined);
        if (sentences.length < 2) return;
        parts.task.clear();
        parts.task.add(sentences[0].trim());
        for (int i = 1; i < sentences.length; i++) {
            parts.requirements.add(new Item(sentences[i].trim(), 1));
        }
    }

    public static String toPrompt(String statement) {
        Parts p = parse(statement);
        StringBuilder sb = new StringBuilder();
        appendLines(sb, "TASK", p.task);
        if (!p.requirements.isEmpty()) {
            sb.append("REQUIREMENTS:\n");
            for (Item item : p.requirements) {
                sb.append(item.level > 1 ? "    - " : "- ").append(item.text).append('\n');
            }
        }
        appendLines(sb, "ALSO TO DO", p.alsoDo);
        appendLines(sb, "NOTE", p.notes);
        return sb.toString().trim();
    }

    private static void appendLines(StringBuilder sb, String label, List<String> lines) {
        if (lines.isEmpty()) return;
        sb.append(label).append(":\n");
        for (String line : lines) sb.append(line).append('\n');
    }
}