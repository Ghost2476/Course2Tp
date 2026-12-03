package com.example.course2tp.ui.teacher;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.example.course2tp.R;
import com.example.course2tp.core.AppExecutors;
import com.example.course2tp.core.BaseActivity;
import com.example.course2tp.core.Extras;
import com.example.course2tp.data.model.CourseDocument;
import com.example.course2tp.data.model.Exercise;
import com.example.course2tp.data.model.PracticalWork;
import com.example.course2tp.data.repo.DocumentRepository;
import com.example.course2tp.data.repo.ExerciseRepository;
import com.example.course2tp.importer.ImportReport;
import com.example.course2tp.importer.ImportService;
import com.example.course2tp.pdf.DocumentStore;
import com.example.course2tp.pdf.PdfViewerActivity;
import com.example.course2tp.ui.common.CardItem;
import com.example.course2tp.ui.common.CardList;
import com.example.course2tp.ui.common.CorrectionNotifier;
import com.example.course2tp.ui.common.ImportMessages;
import com.example.course2tp.ui.common.InputDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;

import java.util.ArrayList;
import java.util.List;

public class ReviewTpActivity extends BaseActivity {

    private static final class ScreenData {
        PracticalWork work;
        final List<CardItem> items = new ArrayList<>();
        String courseName = "";
        int withSolution;
    }

    private long workId;
    private PracticalWork work;
    private ExerciseRepository exercises;
    private DocumentRepository docs;
    private CardList cards;
    private TextView textSummary;
    private TextView textEmpty;
    private MaterialSwitch switchPublish;

    private final ActivityResultLauncher<String[]> pickSolution =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(),
                    this::onSolutionPicked);
    private final ActivityResultLauncher<String> notifPermission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted && work != null && work.correctionsPublished) {
                    CorrectionNotifier.show(getApplicationContext(), work);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);
        padSystemBars(findViewById(R.id.content));

        workId = getIntent().getLongExtra(Extras.WORK_ID, -1);
        exercises = new ExerciseRepository(this);
        docs = new DocumentRepository(this);

        textSummary = findViewById(R.id.textSummary);
        textEmpty = findViewById(R.id.textEmpty);
        switchPublish = findViewById(R.id.switchPublish);

        cards = new CardList(findViewById(R.id.list), item -> openEditor(item.id));

        findViewById(R.id.btnAddSolution).setOnClickListener(v ->
                pickSolution.launch(new String[]{"application/pdf"}));
        findViewById(R.id.btnChooseCourse).setOnClickListener(v -> chooseCourse());
        findViewById(R.id.btnReimport).setOnClickListener(v -> askReimport());
        findViewById(R.id.btnOpenTp).setOnClickListener(v -> {
            if (work != null) {
                PdfViewerActivity.start(this, work.pdfPath, work.bundled, 1, work.title);
            }
        });
        findViewById(R.id.btnAddExercise).setOnClickListener(v -> {
            Intent intent = new Intent(this, EditExerciseActivity.class);
            intent.putExtra(Extras.WORK_ID, workId);
            startActivity(intent);
        });
        switchPublish.setOnClickListener(v -> {
            if (work == null) return;
            boolean on = switchPublish.isChecked();
            work.correctionsPublished = on;
            AppExecutors.run(() -> {
                exercises.updateWork(work);
                return on;
            }, saved -> {
                Toast.makeText(this,
                        saved ? R.string.review_published : R.string.review_unpublished,
                        Toast.LENGTH_SHORT).show();
                if (saved) notifyPublished();
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppExecutors.run(this::load, this::render);
    }

    private ScreenData load() {
        ScreenData data = new ScreenData();
        data.work = exercises.getWork(workId);
        if (data.work == null) return data;
        CourseDocument course = data.work.courseId > 0 ? docs.getCourse(data.work.courseId) : null;
        data.courseName = course != null ? course.title : getString(R.string.course_all);
        for (Exercise e : exercises.getExercises(workId)) {
            int questionCount = exercises.getQuestions(e.id).size();
            boolean hasSolution = e.solutionText != null && !e.solutionText.isEmpty();
            if (hasSolution) data.withSolution++;
            String title = getString(R.string.exercise_label, e.number)
                    + (e.title == null || e.title.isEmpty() ? "" : " · " + e.title);
            data.items.add(new CardItem(e.id, title, getString(
                    R.string.review_item_subtitle, questionCount, hasSolution ? "✓" : "–")));
        }
        return data;
    }

    private void render(ScreenData data) {
        if (data.work == null) {
            finish();
            return;
        }
        work = data.work;
        setTitle(work.title);
        textSummary.setText(getString(R.string.review_summary,
                data.items.size(), data.withSolution, data.courseName));
        switchPublish.setChecked(work.correctionsPublished);
        cards.submit(data.items);
        textEmpty.setVisibility(data.items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openEditor(long exerciseId) {
        Intent intent = new Intent(this, EditExerciseActivity.class);
        intent.putExtra(Extras.EXERCISE_ID, exerciseId);
        startActivity(intent);
    }

    private void onSolutionPicked(Uri uri) {
        if (uri == null) return;
        View progress = findViewById(R.id.progress);
        progress.setVisibility(View.VISIBLE);
        AppExecutors.run(() -> {
            Context app = getApplicationContext();
            String path = DocumentStore.importPdf(app, uri);
            try {
                return ImportService.importSolutions(app, workId, path);
            } catch (Exception e) {
                Log.e("Import", "Corrigé parsing failed", e);
                return ImportReport.failure();
            }
        }, report -> {
            progress.setVisibility(View.GONE);
            ImportMessages.showResult(this, describeSolutions(report));
            AppExecutors.run(this::load, this::render);
        }, error -> {
            progress.setVisibility(View.GONE);
            ImportMessages.showResult(this, getString(R.string.import_failed));
        });
    }

    private String describeSolutions(ImportReport r) {
        if (r.failed) return getString(R.string.import_parse_failed);
        if (r.noText) return getString(R.string.import_no_text);
        if (r.noneFound) return getString(R.string.solutions_none);
        return getString(R.string.solutions_ok, r.items);
    }

    private void chooseCourse() {
        if (work == null) return;
        AppExecutors.run(() -> docs.getCourses(work.subjectId), courses -> {
            String[] names = new String[courses.size() + 1];
            names[0] = getString(R.string.course_all);
            int checked = 0;
            for (int i = 0; i < courses.size(); i++) {
                names[i + 1] = courses.get(i).title;
                if (courses.get(i).id == work.courseId) checked = i + 1;
            }
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.course_dialog_title)
                    .setSingleChoiceItems(names, checked, (dialog, which) -> {
                        work.courseId = which == 0 ? 0 : courses.get(which - 1).id;
                        dialog.dismiss();
                        AppExecutors.run(() -> {
                            exercises.updateWork(work);
                            ImportService.linkSections(getApplicationContext(), workId);
                            return true;
                        }, done -> AppExecutors.run(this::load, this::render));
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });
    }

    private void askReimport() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.reimport_title)
                .setMessage(R.string.reimport_warning)
                .setPositiveButton(R.string.reimport_default, (d, which) -> reimport(""))
                .setNeutralButton(R.string.reimport_custom, (d, which) ->
                        InputDialog.show(this, R.string.reimport_title,
                                R.string.reimport_hint, this::reimport))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void reimport(String keyword) {
        View progress = findViewById(R.id.progress);
        progress.setVisibility(View.VISIBLE);
        AppExecutors.run(() -> {
            try {
                return ImportService.importTp(getApplicationContext(), workId, keyword);
            } catch (Exception e) {
                Log.e("Import", "Re-import failed", e);
                return ImportReport.failure();
            }
        }, report -> {
            progress.setVisibility(View.GONE);
            ImportMessages.showResult(this, ImportMessages.describe(this, report, false));
            AppExecutors.run(this::load, this::render);
        });
    }

    private void notifyPublished() {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
            return;
        }
        CorrectionNotifier.show(getApplicationContext(), work);
    }
}