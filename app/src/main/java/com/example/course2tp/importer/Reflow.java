package com.example.course2tp.importer;

import java.util.regex.Pattern;

public final class Reflow {
    private static final Pattern BULLET =
            Pattern.compile("^\\s*[\\u2022\\u25CF\\u25AA\\u25E6\\-\\u2013\\u2014*]\\s+.*$");
    private static final Pattern LIST_ITEM = Pattern.compile("^\\s*\\d+[.)]\\s+.*$");
    private static final Pattern ENDS_SENTENCE = Pattern.compile(".*[.:;?!]\\s*$");
    private static final Pattern STARTS_LOWER = Pattern.compile("^\\s*\\p{Ll}.*$");

    private Reflow() { }

    public static String apply(String text, Pattern sub) {
        if (text == null || text.isEmpty()) return "";
        StringBuilder out = new StringBuilder();
        String previous = null;
        for (String line : text.split("\\n")) {
            if (previous == null) {
                out.append(line);
            } else {
                boolean join = STARTS_LOWER.matcher(line).matches()
                        && !ENDS_SENTENCE.matcher(previous).matches()
                        && !BULLET.matcher(line).matches()
                        && !LIST_ITEM.matcher(line).matches()
                        && !sub.matcher(line).matches();
                out.append(join ? " " : "\n").append(line);
            }
            previous = line;
        }
        return out.toString();
    }
}