package com.example.course2tp.importer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SectionMatcher {
    private SectionMatcher() { }

    public static int best(String text, List<String> titles) {
        List<Set<String>> titleTokens = new ArrayList<>();
        Map<String, Integer> df = new HashMap<>();
        for (String title : titles) {
            Set<String> tokens = TextNormalizer.tokens(title);
            titleTokens.add(tokens);
            for (String t : tokens) df.merge(t, 1, Integer::sum);
        }
        Set<String> question = TextNormalizer.tokens(text);

        double best = 0;
        double second = 0;
        int winner = -1;
        for (int i = 0; i < titleTokens.size(); i++) {
            double score = 0;
            for (String t : titleTokens.get(i)) {
                if (question.contains(t)) score += 1.0 / df.get(t);
            }
            if (score > best) {
                second = best;
                best = score;
                winner = i;
            } else if (score > second) {
                second = score;
            }
        }
        return (winner >= 0 && best - second > 1e-9) ? winner : -1;
    }
}