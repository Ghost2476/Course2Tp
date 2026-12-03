package com.example.course2tp.importer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

public class ImportReport {
    public int items;
    public boolean noText;
    public boolean noneFound;
    public boolean failed;
    public final List<Integer> missingNumbers = new ArrayList<>();

    public void computeGaps(Collection<Integer> numbers) {
        missingNumbers.clear();
        if (numbers.isEmpty()) return;
        TreeSet<Integer> sorted = new TreeSet<>(numbers);
        for (int n = sorted.first(); n <= sorted.last(); n++) {
            if (!sorted.contains(n)) missingNumbers.add(n);
        }
    }

    public static ImportReport failure() {
        ImportReport r = new ImportReport();
        r.failed = true;
        return r;
    }
}