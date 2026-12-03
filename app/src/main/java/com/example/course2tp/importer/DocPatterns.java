package com.example.course2tp.importer;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

public final class DocPatterns {
    private DocPatterns() { }

    public static final Pattern SECTION_HEADING =
            Pattern.compile("^\\d+(?:\\.\\d+)*\\s+\\p{Lu}[^;=]{1,60}$");

    public static final Pattern COURSE_HEADING = Pattern.compile(
            "^(?:(?:Chapter|Chapitre|Partie|Part)\\s+)?(\\d+(?:\\.\\d+)*)\\s*[.:)\\-\\u2013]?\\s+"
                    + "(\\p{Lu}[^;=:]{1,80})$");

    public static final Pattern SUB_QUESTION =
            Pattern.compile("^\\s*([a-h])(?:\\)|\\s+[-\\u2013]|[-\\u2013]\\s)\\s*(\\S.*)$");

    public static final Pattern SUB_SOLUTION = Pattern.compile(
            "^\\s*(?:(?:Solutions?|R[\\u00e9e]ponses?|Corrections?)\\s+)?([a-z])\\)\\s*(.*)$",
            Pattern.CASE_INSENSITIVE);

    public static final Pattern DOT_LEADER = Pattern.compile("(?:\\.\\s*){4,}\\s*\\d*\\s*$");

    public static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "the", "and", "with", "that", "this", "from", "are", "not", "you", "your", "can",
            "will", "have", "has", "into", "any", "all", "of", "to", "in", "is", "an", "or",
            "on", "by", "as", "be", "it", "at", "les", "des", "une", "est", "sont", "pour",
            "dans", "avec", "que", "qui", "sur", "par", "pas", "nous", "vous", "ces", "aux",
            "du", "de", "la", "le", "et", "en", "un"));

    private static final String[] DRAWING_WORDS = {
            "automat", "dessin", "draw", "schema", "diagram", "graphe", "tracer", "sketch"};

    public static Pattern exerciseHeader(String extraWord) {
        String words = "Exercise|Exercice|Exo";
        if (extraWord != null && !extraWord.trim().isEmpty()) {
            words += "|" + Pattern.quote(extraWord.trim());
        }
        return Pattern.compile("^\\s*(?:\\d+(?:\\.\\d+)*\\s+)?(?:" + words + ")\\s+(\\d+)\\s*"
                        + "(?:[:.\\-\\u2013]\\s*(.*))?$",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    public static boolean suggestsDrawing(String text) {
        String folded = TextNormalizer.fold(text);
        for (String word : DRAWING_WORDS) {
            if (folded.contains(word)) return true;
        }
        return false;
    }
}