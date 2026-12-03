package com.example.course2tp.importer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CourseParser {

    public static final class Sec {
        public String number = "";
        public String title = "";
        public int startPage;
        public int endPage;
        public String text = "";
    }

    private static final Pattern ALL_CAPS = Pattern.compile("[A-Z_ ]+");

    private CourseParser() { }

    public static List<Sec> parse(List<TextLines.Line> lines) {
        List<Sec> out = new ArrayList<>();
        Sec current = null;
        StringBuilder body = new StringBuilder();

        for (TextLines.Line line : lines) {
            Matcher m = DocPatterns.COURSE_HEADING.matcher(line.text);
            if (m.matches() && isHeading(m)) {
                if (current != null) current.text = body.toString().trim();
                current = new Sec();
                current.number = m.group(1);
                current.title = m.group(2).trim();
                current.startPage = line.page;
                current.endPage = line.page;
                body.setLength(0);
                out.add(current);
            } else if (current != null) {
                if (body.length() > 0) body.append('\n');
                body.append(line.text);
                current.endPage = line.page;
            }
        }
        if (current != null) current.text = body.toString().trim();
        return out;
    }

    private static boolean isHeading(Matcher m) {
        boolean shortTop = m.group(1).split("\\.")[0].length() <= 2;
        return shortTop && !ALL_CAPS.matcher(m.group(2).trim()).matches();
    }
}