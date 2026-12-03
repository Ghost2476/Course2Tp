package com.example.course2tp.ui.teacher;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.text.Editable;
import android.text.TextWatcher;




import com.example.course2tp.R;
import com.example.course2tp.core.AppExecutors;
import com.example.course2tp.core.BaseActivity;
import com.example.course2tp.core.Extras;
import com.example.course2tp.data.model.Exercise;
import com.example.course2tp.data.model.PracticalWork;
import com.example.course2tp.data.model.Question;
import com.example.course2tp.data.repo.ExerciseRepository;
import com.example.course2tp.importer.ImportService;
import com.example.course2tp.pdf.PdfViewerActivity;
import com.example.course2tp.ui.common.StatementFormatter;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;


import java.util.ArrayList;
import java.util.List;

public class EditExerciseActivity extends BaseActivity {

    private static final class Loaded {
        Exercise exercise;
        PracticalWork work;
        List<Question> questions;
    }

    private ExerciseRepository repo;
    private Exercise exercise;
    private final List<Question> working = new ArrayList<>();
    private final List<View> blocks = new ArrayList<>();
    private boolean questionsEdited;

    private TextInputEditText editStatement;
    private TextInputEditText editSolution;
    private MaterialSwitch switchDrawing;
    private LinearLayout questionsContainer;
    private View textQuestionsHeader;
    private View btnSplitStatement;
    private TextView textPreview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_exercise);
        padSystemBars(findViewById(R.id.content));

        repo = new ExerciseRepository(this);
        editStatement = findViewById(R.id.editStatement);
        editSolution = findViewById(R.id.editSolution);
        switchDrawing = findViewById(R.id.switchDrawing);
        questionsContainer = findViewById(R.id.questionsContainer);
        textQuestionsHeader = findViewById(R.id.textQuestionsHeader);
        btnSplitStatement = findViewById(R.id.btnSplitStatement);

        long exerciseId = getIntent().getLongExtra(Extras.EXERCISE_ID, -1);
        long newForWork = getIntent().getLongExtra(Extras.WORK_ID, -1);
        AppExecutors.run(() -> {
            Loaded loaded = new Loaded();
            if (exerciseId > 0) {
                loaded.exercise = repo.getExercise(exerciseId);
                if (loaded.exercise == null) return loaded;
                loaded.work = repo.getWork(loaded.exercise.practicalWorkId);
                loaded.questions = repo.getQuestions(exerciseId);
            } else {
                loaded.exercise = new Exercise();
                loaded.exercise.practicalWorkId = newForWork;
                loaded.work = repo.getWork(newForWork);
                loaded.questions = new ArrayList<>();
            }
            return loaded;
        }, this::bind);

        btnSplitStatement.setOnClickListener(v -> splitStatement());
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete());
    }

    private void bind(Loaded loaded) {
        if (loaded.exercise == null || loaded.work == null) {
            finish();
            return;
        }
        exercise = loaded.exercise;
        PracticalWork work = loaded.work;
        setTitle(exercise.id == 0 ? getString(R.string.edit_new_title)
                : getString(R.string.exercise_label, exercise.number));
        findViewById(R.id.btnDelete).setVisibility(exercise.id == 0 ? View.GONE : View.VISIBLE);

        editStatement.setText(exercise.statement);
        textPreview = findViewById(R.id.textPreview);
        editStatement.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { updatePreview(); }
        });
        editSolution.setText(exercise.solutionText);
        boolean drawing = !loaded.questions.isEmpty()
                && Question.MODE_SELF_CHECK.equals(loaded.questions.get(0).checkMode);
        switchDrawing.setChecked(drawing);

        working.clear();
        working.addAll(loaded.questions);
        questionsEdited = false;
        renderQuestions();

        View btnTp = findViewById(R.id.btnOpenTpPage);
        boolean hasTpPage = work.pdfPath != null && !work.pdfPath.isEmpty() && exercise.pdfPage > 0;
        btnTp.setVisibility(hasTpPage ? View.VISIBLE : View.GONE);
        btnTp.setOnClickListener(v -> PdfViewerActivity.start(this, work.pdfPath,
                work.bundled, exercise.pdfPage, work.title));

        View btnSolution = findViewById(R.id.btnOpenSolutionPage);
        boolean hasSolutionPage = work.solutionPdfPath != null
                && !work.solutionPdfPath.isEmpty() && exercise.solutionPage > 0;
        btnSolution.setVisibility(hasSolutionPage ? View.VISIBLE : View.GONE);
        btnSolution.setOnClickListener(v -> PdfViewerActivity.start(this,
                work.solutionPdfPath, false, exercise.solutionPage, work.title));
    }

    private void renderQuestions() {
        questionsContainer.removeAllViews();
        blocks.clear();
        boolean multi = working.size() > 1;
        int visibility = multi ? View.VISIBLE : View.GONE;
        questionsContainer.setVisibility(visibility);
        textQuestionsHeader.setVisibility(visibility);
        findViewById(R.id.textMultiNote).setVisibility(visibility);
        btnSplitStatement.setVisibility(!multi && exercise.id != 0 && working.size() == 1
                ? View.VISIBLE : View.GONE);
        if (!multi) return;

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < working.size(); i++) {
            final int index = i;
            Question q = working.get(i);
            View block = inflater.inflate(R.layout.item_question_edit, questionsContainer, false);
            TextView title = block.findViewById(R.id.textQuestionTitle);
            title.setText(q.label == null || q.label.isEmpty()
                    ? getString(R.string.edit_question_title, i + 1)
                    : getString(R.string.edit_question_title_label, i + 1, q.label));
            ((TextInputEditText) block.findViewById(R.id.editQuestionText)).setText(q.text);
            ((TextInputEditText) block.findViewById(R.id.editQuestionSolution))
                    .setText(q.referenceAnswer);
            block.findViewById(R.id.btnSplitQuestion)
                    .setOnClickListener(v -> splitQuestion(index));
            block.findViewById(R.id.btnRemoveQuestion)
                    .setOnClickListener(v -> removeQuestion(index));
            questionsContainer.addView(block);
            blocks.add(block);
        }
    }

    private void collectQuestions() {
        for (int i = 0; i < blocks.size() && i < working.size(); i++) {
            View block = blocks.get(i);
            working.get(i).text = text(block.findViewById(R.id.editQuestionText));
            working.get(i).referenceAnswer = text(block.findViewById(R.id.editQuestionSolution));
        }
    }

    private static String raw(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }

    private boolean splitPoint(TextInputEditText field, String[] parts) {
        String value = raw(field);
        int cursor = field.getSelectionStart();
        if (cursor <= 0 || cursor >= value.length()) return false;
        String before = value.substring(0, cursor).trim();
        String after = value.substring(cursor).trim();
        if (before.isEmpty() || after.isEmpty()) return false;
        parts[0] = before;
        parts[1] = after;
        return true;
    }

    private Question questionAfter(Question source, String newText) {
        Question next = new Question();
        next.exerciseId = source.exerciseId;
        next.text = newText;
        next.checkMode = source.checkMode;
        next.sectionId = source.sectionId;
        return next;
    }

    private void splitStatement() {
        if (exercise == null || working.size() != 1) return;
        String[] parts = new String[2];
        if (!splitPoint(editStatement, parts)) {
            Toast.makeText(this, R.string.edit_split_error, Toast.LENGTH_SHORT).show();
            return;
        }
        Question first = working.get(0);
        first.text = parts[0];
        working.add(questionAfter(first, parts[1]));
        questionsEdited = true;
        renderQuestions();
    }

    private void splitQuestion(int index) {
        collectQuestions();
        TextInputEditText field = blocks.get(index).findViewById(R.id.editQuestionText);
        String[] parts = new String[2];
        if (!splitPoint(field, parts)) {
            Toast.makeText(this, R.string.edit_split_error, Toast.LENGTH_SHORT).show();
            return;
        }
        Question current = working.get(index);
        current.text = parts[0];
        working.add(index + 1, questionAfter(current, parts[1]));
        questionsEdited = true;
        renderQuestions();
    }

    private void removeQuestion(int index) {
        collectQuestions();
        if (working.size() <= 1) return;
        working.remove(index);
        questionsEdited = true;
        renderQuestions();
    }

    private void save() {
        if (exercise == null) return;
        collectQuestions();
        exercise.statement = text(editStatement);
        exercise.solutionText = text(editSolution);
        if (exercise.statement.isEmpty()) {
            Toast.makeText(this, R.string.edit_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        boolean drawing = switchDrawing.isChecked();
        List<Question> toSave = new ArrayList<>(working);
        boolean structured = questionsEdited || toSave.size() > 1;
        Context app = getApplicationContext();
        AppExecutors.run(() -> {
            if (exercise.id == 0) {
                repo.insertNew(exercise, drawing);
            } else if (structured) {
                repo.saveAll(exercise, toSave, drawing);
                ImportService.linkSections(app, exercise.practicalWorkId);
            } else {
                repo.saveEdits(exercise, drawing);
            }
            return true;
        }, done -> {
            Toast.makeText(this, R.string.edit_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void confirmDelete() {
        if (exercise == null) return;
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.edit_delete_confirm)
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        AppExecutors.run(() -> {
                            repo.delete(exercise);
                            return true;
                        }, done -> finish()))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
    private void updatePreview() {
        textPreview.setText(StatementFormatter.format(this, raw(editStatement)));
    }
}