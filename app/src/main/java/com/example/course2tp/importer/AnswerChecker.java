package com.example.course2tp.importer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class AnswerChecker {
    public static final String NONE = "NONE";
    public static final String CORRECT = "CORRECT";
    public static final String ALMOST = "ALMOST";
    public static final String WRONG = "WRONG";
    public static final String UNVERIFIED = "UNVERIFIED";

    public static final class Result {
        public final String verdict;
        public final int percent;
        public final List<String> missing;

        Result(String verdict, int percent, List<String> missing) {
            this.verdict = verdict;
            this.percent = percent;
            this.missing = missing;
        }
    }

    private AnswerChecker() { }

    public static Result check(String answer, String reference, boolean selfCheck) {
        List<String> none = new ArrayList<>();
        if (selfCheck || reference == null || reference.trim().isEmpty()) {
            return new Result(UNVERIFIED, 0, none);
        }
        Set<String> expected = TextNormalizer.tokens(reference);
        if (expected.isEmpty()) return new Result(UNVERIFIED, 0, none);
        if (answer == null || answer.trim().isEmpty()) return new Result(WRONG, 0, none);

        Set<String> given = TextNormalizer.tokens(answer);
        List<String> missing = new ArrayList<>();
        int hit = 0;
        for (String token : expected) {
            if (given.contains(token)) hit++;
            else missing.add(token);
        }
        Collections.sort(missing);
        if (missing.size() > 5) missing = new ArrayList<>(missing.subList(0, 5));
        int percent = Math.round(100f * hit / expected.size());
        String verdict = percent >= 80 ? CORRECT : percent >= 50 ? ALMOST : WRONG;
        return new Result(verdict, percent, missing);
    }
}