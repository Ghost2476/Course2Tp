package com.example.course2tp.data.repo;

import android.content.Context;

import com.example.course2tp.data.AppDatabase;
import com.example.course2tp.data.model.CourseDocument;
import com.example.course2tp.data.model.PracticalWork;

import java.util.List;

import java.io.File;


public class DocumentRepository {
    private final AppDatabase db;

    public DocumentRepository(Context context) {
        db = AppDatabase.getInstance(context);
    }

    public long addCourse(long subjectId, String title, String path, boolean bundled) {
        CourseDocument course = new CourseDocument();
        course.subjectId = subjectId;
        course.title = title;
        course.pdfPath = path;
        course.bundled = bundled;
        return db.courseDao().insert(course);
    }

    public long addWork(long subjectId, String title, String path, boolean bundled) {
        PracticalWork work = new PracticalWork();
        work.subjectId = subjectId;
        work.title = title;
        work.pdfPath = path;
        work.bundled = bundled;
        return db.practicalWorkDao().insert(work);
    }

    public List<CourseDocument> getCourses(long subjectId) {
        return db.courseDao().getBySubject(subjectId);
    }

    public List<PracticalWork> getWorks(long subjectId) {
        return db.practicalWorkDao().getBySubject(subjectId);
    }

    public CourseDocument getCourse(long id) {
        return db.courseDao().getById(id);
    }

    public PracticalWork getWork(long id) {
        return db.practicalWorkDao().getById(id);
    }

    public void deleteCourse(long id) {
        CourseDocument course = db.courseDao().getById(id);
        if (course == null) return;
        db.practicalWorkDao().clearCourse(id);
        db.courseDao().delete(course);
        deleteStoredFile(course.pdfPath, course.bundled);
    }

    public void deleteWork(long id) {
        PracticalWork work = db.practicalWorkDao().getById(id);
        if (work == null) return;
        db.practicalWorkDao().delete(work);
        deleteStoredFile(work.pdfPath, work.bundled);
        deleteStoredFile(work.solutionPdfPath, false);
    }

    private void deleteStoredFile(String path, boolean bundled) {
        if (!bundled && path != null && !path.isEmpty()) {
            new File(path).delete();
        }
    }
}