package com.example.course2tp.importer;

import android.content.Context;

import com.example.course2tp.data.AppDatabase;
import com.example.course2tp.data.model.CourseDocument;
import com.example.course2tp.data.model.CourseSection;
import com.example.course2tp.data.model.Exercise;
import com.example.course2tp.data.model.PracticalWork;
import com.example.course2tp.data.model.Question;
import com.example.course2tp.pdf.PdfOpener;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class ImportService {
    private ImportService() { }

    public static ImportReport importTp(Context context, long workId, String keyword)
            throws IOException {
        AppDatabase db = AppDatabase.getInstance(context);
        PracticalWork work = db.practicalWorkDao().getById(workId);
        File pdf = PdfOpener.resolve(context, work.pdfPath, work.bundled);
        List<String> pages = PdfText.pages(context, pdf);

        ImportReport report = new ImportReport();
        work.hasText = PdfText.hasText(pages);
        db.practicalWorkDao().update(work);
        if (!work.hasText) {
            report.noText = true;
            return report;
        }

        List<TpParser.Ex> parsed = TpParser.parse(TextLines.clean(pages, false),
                DocPatterns.exerciseHeader(keyword), DocPatterns.SUB_QUESTION, true);
        if (parsed.isEmpty()) {
            report.noneFound = true;
            return report;
        }

        db.runInTransaction(() -> {
            db.exerciseDao().deleteByWork(workId);
            for (TpParser.Ex p : parsed) {
                Exercise e = new Exercise();
                e.practicalWorkId = workId;
                e.number = p.number;
                e.title = p.title;
                e.statement = p.statement;
                e.pdfPage = p.page;
                long exerciseId = db.exerciseDao().insert(e);
                String mode = DocPatterns.suggestsDrawing(p.statement)
                        ? Question.MODE_SELF_CHECK : Question.MODE_AI_TEXT;
                int position = 0;
                for (TpParser.Q q : p.questions) {
                    Question row = new Question();
                    row.exerciseId = exerciseId;
                    row.position = position++;
                    row.label = q.label;
                    row.text = q.text;
                    row.checkMode = mode;
                    db.questionDao().insert(row);
                }
            }
        });

        report.items = parsed.size();
        List<Integer> numbers = new ArrayList<>();
        for (TpParser.Ex p : parsed) numbers.add(p.number);
        report.computeGaps(numbers);
        if (work.solutionPdfPath != null && !work.solutionPdfPath.isEmpty()
                && new File(work.solutionPdfPath).exists()) {
            try {
                importSolutions(context, workId, work.solutionPdfPath);
            } catch (IOException ignored) { }
        }
        linkSections(context, workId);
        return report;
    }

    public static ImportReport importCourse(Context context, long courseId) throws IOException {
        AppDatabase db = AppDatabase.getInstance(context);
        CourseDocument course = db.courseDao().getById(courseId);
        File pdf = PdfOpener.resolve(context, course.pdfPath, course.bundled);
        List<String> pages = PdfText.pages(context, pdf);

        ImportReport report = new ImportReport();
        course.hasText = PdfText.hasText(pages);
        db.courseDao().update(course);
        if (!course.hasText) {
            report.noText = true;
            return report;
        }

        List<CourseParser.Sec> parsed = CourseParser.parse(TextLines.clean(pages, false));
        if (parsed.isEmpty()) {
            report.noneFound = true;
            return report;
        }

        db.runInTransaction(() -> {
            db.courseSectionDao().deleteByCourse(courseId);
            for (CourseParser.Sec p : parsed) {
                CourseSection s = new CourseSection();
                s.courseId = courseId;
                s.number = p.number;
                s.title = p.title;
                s.startPage = p.startPage;
                s.endPage = p.endPage;
                s.text = p.text;
                db.courseSectionDao().insert(s);
            }
        });

        report.items = parsed.size();
        for (PracticalWork w : db.practicalWorkDao().getBySubject(course.subjectId)) {
            linkSections(context, w.id);
        }
        return report;
    }

    public static ImportReport importSolutions(Context context, long workId, String solutionPath)
            throws IOException {
        AppDatabase db = AppDatabase.getInstance(context);
        PracticalWork work = db.practicalWorkDao().getById(workId);
        List<String> pages = PdfText.pages(context, new File(solutionPath));

        ImportReport report = new ImportReport();
        if (!PdfText.hasText(pages)) {
            report.noText = true;
            return report;
        }
        List<TpParser.Ex> parsed = TpParser.parse(TextLines.clean(pages, true),
                DocPatterns.exerciseHeader(""), DocPatterns.SUB_SOLUTION);
        if (parsed.isEmpty()) {
            report.noneFound = true;
            return report;
        }

        work.solutionPdfPath = solutionPath;
        db.practicalWorkDao().update(work);
        List<Exercise> exercises = db.exerciseDao().getByWork(workId);
        db.runInTransaction(() -> {
            for (TpParser.Ex p : parsed) {
                for (Exercise e : exercises) {
                    if (e.number != p.number) continue;
                    e.solutionText = p.statement;
                    e.solutionPage = p.page;
                    db.exerciseDao().update(e);
                    for (Question q : db.questionDao().getByExercise(e.id)) {
                        String answer = "";
                        if (q.label != null && !q.label.isEmpty()) {
                            for (TpParser.Q pq : p.questions) {
                                if (q.label.equals(pq.label)) answer = pq.text;
                            }
                        }
                        q.referenceAnswer = answer.isEmpty() ? p.statement : answer;
                        db.questionDao().update(q);
                    }
                    report.items++;
                }
            }
        });
        return report;
    }

    public static void linkSections(Context context, long workId) {
        AppDatabase db = AppDatabase.getInstance(context);
        PracticalWork work = db.practicalWorkDao().getById(workId);
        if (work == null) return;
        List<CourseSection> all = work.courseId > 0
                ? db.courseSectionDao().getByCourse(work.courseId)
                : db.courseSectionDao().getBySubject(work.subjectId);

        List<CourseSection> eligible = new ArrayList<>();
        List<String> titles = new ArrayList<>();
        for (CourseSection s : all) {
            if (s.text != null && s.text.length() >= 60) {
                eligible.add(s);
                titles.add(s.title);
            }
        }
        for (Exercise e : db.exerciseDao().getByWork(workId)) {
            for (Question q : db.questionDao().getByExercise(e.id)) {
                boolean single = q.label == null || q.label.isEmpty();
                int index = SectionMatcher.best(single ? e.statement : q.text, titles);
                q.sectionId = index < 0 ? 0 : eligible.get(index).id;
                db.questionDao().update(q);
            }
        }
    }
}