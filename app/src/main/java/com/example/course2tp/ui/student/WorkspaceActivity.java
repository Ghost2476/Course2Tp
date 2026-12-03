package com.example.course2tp.ui.student;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.FileProvider;
import java.io.File;
import android.widget.TextView;
import java.util.Locale;
import com.example.course2tp.ai.AiCoach;
import com.example.course2tp.R;
import com.example.course2tp.core.AppExecutors;
import com.example.course2tp.core.BaseActivity;
import com.example.course2tp.core.Extras;
import com.example.course2tp.core.Session;
import com.example.course2tp.data.AppDatabase;
import com.example.course2tp.data.model.Attempt;
import com.example.course2tp.data.model.CourseDocument;
import com.example.course2tp.data.model.CourseSection;
import com.example.course2tp.data.model.Exercise;
import com.example.course2tp.data.model.PracticalWork;
import com.example.course2tp.data.model.Question;
import com.example.course2tp.data.repo.AttemptRepository;
import com.example.course2tp.data.repo.ExerciseRepository;
import com.example.course2tp.importer.AnswerChecker;
import com.example.course2tp.importer.StatementParser;
import com.example.course2tp.pdf.PdfViewerActivity;
import com.example.course2tp.ui.common.CardItem;
import com.example.course2tp.ui.common.CardList;
import com.example.course2tp.ui.common.StatementFormatter;
import com.example.course2tp.ui.common.PlanFormatter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WorkspaceActivity extends BaseActivity {

    private static final class Data {
        PracticalWork work;
        final List<Exercise> exercises = new ArrayList<>();
        final Map<Long, List<Question>> questions = new HashMap<>();
        final Map<Long, Attempt> attempts = new HashMap<>();
    }

    private static final class CourseTarget {
        CourseSection section;
        CourseDocument course;
    }

    private long workId;
    private long userId;
    private ExerciseRepository repo;
    private AttemptRepository attemptRepo;
    private PracticalWork work;
    private final List<Exercise> exerciseList = new ArrayList<>();
    private final Map<Long, List<Question>> questionMap = new HashMap<>();
    private final Map<Long, Attempt> attemptMap = new HashMap<>();
    private int exerciseIndex;
    private int questionIndex;
    private int hintLevel;
    private ImageView imagePhoto;
    private File pendingPhoto;
    private final ActivityResultLauncher<Uri> takePhoto = registerForActivityResult(
            new ActivityResultContracts.TakePicture(), ok -> {
                if (ok && pendingPhoto != null) onPhotoTaken(pendingPhoto);
            });

    private CardList cards;
    private TextView textExerciseTitle;
    private TextView textStatement;
    private TextView textQuestionHeader;
    private TextView textQuestion;
    private TextView textFeedback;
    private View cardFeedback;
    private View btnOpenCourse;
    private View btnAi;
    private View btnShowSolution;
    private TextInputEditText editAnswer;
    private static final String STATE_EXERCISE = "exerciseIndex";
    private static final String STATE_QUESTION = "questionIndex";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workspace);
        padSystemBars(findViewById(R.id.content));

        workId = getIntent().getLongExtra(Extras.WORK_ID, -1);
        userId = Session.userId(this);
        repo = new ExerciseRepository(this);
        attemptRepo = new AttemptRepository(this);

        textExerciseTitle = findViewById(R.id.textExerciseTitle);
        textStatement = findViewById(R.id.textStatement);
        textQuestionHeader = findViewById(R.id.textQuestionHeader);
        textQuestion = findViewById(R.id.textQuestion);
        textFeedback = findViewById(R.id.textFeedback);
        cardFeedback = findViewById(R.id.cardFeedback);
        btnOpenCourse = findViewById(R.id.btnOpenCourse);

        btnShowSolution = findViewById(R.id.btnShowSolution);
        btnAi = findViewById(R.id.btnAi);
        btnAi.setOnClickListener(v -> askAi());
        imagePhoto = findViewById(R.id.imagePhoto);
        findViewById(R.id.btnPhoto).setOnClickListener(v -> capturePhoto());
        findViewById(R.id.btnShare).setOnClickListener(v -> shareAnswer());
        editAnswer = findViewById(R.id.editAnswer);

        cards = new CardList(findViewById(R.id.list), item -> {
            saveDraft();
            for (int i = 0; i < exerciseList.size(); i++) {
                if (exerciseList.get(i).id == item.id) exerciseIndex = i;
            }
            questionIndex = 0;
            showQuestion();
        });

        findViewById(R.id.btnCheck).setOnClickListener(v -> check());
        findViewById(R.id.btnHint).setOnClickListener(v -> hint());
        findViewById(R.id.btnPrev).setOnClickListener(v -> step(-1));
        findViewById(R.id.btnNext).setOnClickListener(v -> step(1));
        btnOpenCourse.setOnClickListener(v -> openCourse());
        btnShowSolution.setOnClickListener(v -> showSolution());

        if (savedInstanceState != null) {
            exerciseIndex = savedInstanceState.getInt(STATE_EXERCISE);
            questionIndex = savedInstanceState.getInt(STATE_QUESTION);
        }

        AppExecutors.run(() -> {
            Data data = new Data();
            data.work = repo.getWork(workId);
            data.exercises.addAll(repo.getExercises(workId));
            for (Exercise e : data.exercises) {
                data.questions.put(e.id, repo.getQuestions(e.id));
            }
            for (Attempt a : attemptRepo.getForWork(userId, workId)) {
                data.attempts.put(a.questionId, a);
            }
            return data;
        }, this::onLoaded);
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveDraft();
    }
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_EXERCISE, exerciseIndex);
        outState.putInt(STATE_QUESTION, questionIndex);
    }

    private void onLoaded(Data data) {
        if (data.work == null) {
            finish();
            return;
        }
        work = data.work;
        setTitle(work.title);
        exerciseList.clear();
        exerciseList.addAll(data.exercises);
        questionMap.clear();
        questionMap.putAll(data.questions);
        attemptMap.clear();
        attemptMap.putAll(data.attempts);
        if (exerciseIndex >= exerciseList.size()) exerciseIndex = 0;
        renderList();
        showQuestion();
    }

    private void renderList() {
        List<CardItem> items = new ArrayList<>();
        for (Exercise e : exerciseList) {
            List<Question> qs = questionMap.get(e.id);
            int total = qs == null ? 0 : qs.size();
            int done = 0;
            if (qs != null) {
                for (Question q : qs) {
                    Attempt a = attemptMap.get(q.id);
                    if (a != null && a.answerText != null && !a.answerText.isEmpty()) done++;
                }
            }
            items.add(new CardItem(e.id, getString(R.string.exercise_label, e.number),
                    getString(R.string.ws_progress, done, total)));
        }
        cards.submit(items);
    }

    private Question currentQuestion() {
        if (exerciseList.isEmpty()) return null;
        List<Question> qs = questionMap.get(exerciseList.get(exerciseIndex).id);
        if (qs == null || qs.isEmpty()) return null;
        return qs.get(Math.min(questionIndex, qs.size() - 1));
    }

    private void showQuestion() {
        Question q = currentQuestion();
        if (q == null) {
            textExerciseTitle.setText(R.string.review_empty);
            return;
        }
        Exercise e = exerciseList.get(exerciseIndex);
        List<Question> qs = questionMap.get(e.id);
        hintLevel = 0;

        String title = getString(R.string.exercise_label, e.number);
        if (e.title != null && !e.title.isEmpty()) title += " — " + e.title;
        textExerciseTitle.setText(title);
        textStatement.setText(StatementFormatter.format(this, e.statement));

        boolean multi = qs.size() > 1;
        textQuestionHeader.setVisibility(multi ? View.VISIBLE : View.GONE);
        textQuestion.setVisibility(multi ? View.VISIBLE : View.GONE);
        if (multi) {
            textQuestionHeader.setText(getString(R.string.ws_question_of,
                    questionIndex + 1, qs.size()));
            String label = q.label == null || q.label.isEmpty() ? "" : q.label + ") ";
            textQuestion.setText(label + q.text);
        }

        Attempt a = attemptMap.get(q.id);
        editAnswer.setText(a == null || a.answerText == null ? "" : a.answerText);
        showPhoto(a == null ? null : a.imagePath);
        showFeedback(a == null ? null : a.feedback);

        btnOpenCourse.setVisibility(q.sectionId != 0 ? View.VISIBLE : View.GONE);
        boolean canReveal = work != null && work.correctionsPublished
                && q.referenceAnswer != null && !q.referenceAnswer.isEmpty();
        btnShowSolution.setVisibility(canReveal ? View.VISIBLE : View.GONE);
    }

    private void showFeedback(CharSequence message) {
        boolean has = message != null && message.length() > 0;
        cardFeedback.setVisibility(has ? View.VISIBLE : View.GONE);
        textFeedback.setText(has ? message : "");
    }

    private void check() {
        Question q = currentQuestion();
        if (q == null) return;
        String answer = text(editAnswer);
        AnswerChecker.Result r = AnswerChecker.check(answer, q.referenceAnswer,
                Question.MODE_SELF_CHECK.equals(q.checkMode));
        String feedback;
        if (AnswerChecker.CORRECT.equals(r.verdict)) {
            feedback = getString(R.string.ws_correct, r.percent);
        } else if (AnswerChecker.ALMOST.equals(r.verdict)) {
            feedback = getString(R.string.ws_almost, r.percent,
                    TextUtils.join(", ", r.missing));
        } else if (AnswerChecker.WRONG.equals(r.verdict)) {
            feedback = getString(R.string.ws_wrong, r.percent);
        } else {
            feedback = getString(R.string.ws_unverified);
        }
        showFeedback(feedback);
        persist(q, answer, r.verdict, feedback);
    }

    private void hint() {
        Question q = currentQuestion();
        if (q == null) return;
        List<String> hints = new ArrayList<>();
        for (String h : new String[]{q.hint1, q.hint2, q.hint3}) {
            if (h != null && !h.trim().isEmpty()) hints.add(h.trim());
        }
        if (hints.isEmpty()) {
            StatementParser.Parts parts = StatementParser.parse(
                    exerciseList.get(exerciseIndex).statement);
            for (StatementParser.Item item : parts.requirements) {
                if (hints.size() < 3) {
                    hints.add(getString(R.string.ws_hint_requirement, item.text));
                }
            }
        }
        if (hintLevel >= hints.size()) {
            showFeedback(getString(R.string.ws_no_hint));
            return;
        }
        showFeedback(hints.get(hintLevel++));
    }

    private void step(int delta) {
        if (exerciseList.isEmpty()) return;
        saveDraft();
        List<Question> qs = questionMap.get(exerciseList.get(exerciseIndex).id);
        int next = questionIndex + delta;
        if (next >= 0 && next < qs.size()) {
            questionIndex = next;
        } else if (delta > 0 && exerciseIndex + 1 < exerciseList.size()) {
            exerciseIndex++;
            questionIndex = 0;
        } else if (delta < 0 && exerciseIndex > 0) {
            exerciseIndex--;
            questionIndex = questionMap.get(exerciseList.get(exerciseIndex).id).size() - 1;
        }
        showQuestion();
    }

    private void saveDraft() {
        Question q = currentQuestion();
        if (q == null) return;
        String answer = text(editAnswer);
        Attempt a = attemptMap.get(q.id);
        String old = a == null || a.answerText == null ? "" : a.answerText;
        if (answer.equals(old)) return;
        persist(q, answer,
                a == null || a.verdict == null ? AnswerChecker.NONE : a.verdict,
                a == null ? null : a.feedback);
    }

    private void persist(Question q, String answer, String verdict, String feedback) {
        Attempt a = attemptMap.get(q.id);
        if (a == null) {
            a = new Attempt();
            a.userId = userId;
            a.questionId = q.id;
            attemptMap.put(q.id, a);
        }
        a.answerText = answer;
        a.verdict = verdict;
        a.feedback = feedback;
        final long questionId = q.id;
        AppExecutors.io(() -> attemptRepo.save(userId, questionId, answer, verdict, feedback));
        renderList();
    }

    private void openCourse() {
        Question q = currentQuestion();
        if (q == null || q.sectionId == 0) return;
        Context app = getApplicationContext();
        long sectionId = q.sectionId;
        AppExecutors.run(() -> {
            AppDatabase db = AppDatabase.getInstance(app);
            CourseTarget target = new CourseTarget();
            target.section = db.courseSectionDao().getById(sectionId);
            if (target.section != null) {
                target.course = db.courseDao().getById(target.section.courseId);
            }
            return target;
        }, target -> {
            if (target.section != null && target.course != null) {
                PdfViewerActivity.start(this, target.course.pdfPath, target.course.bundled,
                        target.section.startPage, target.course.title);
            }
        });
    }

    private void showSolution() {
        Question q = currentQuestion();
        if (q == null || q.referenceAnswer == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.ws_show_solution)
                .setMessage(q.referenceAnswer)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
    private void askAi() {
        Question q = currentQuestion();
        if (q == null) return;
        Exercise e = exerciseList.get(exerciseIndex);
        String answer = text(editAnswer);
        String mode = answer.isEmpty() ? "plan" : "feedback";
        String statement = StatementParser.toPrompt(e.statement);
        if (questionMap.get(e.id).size() > 1) statement += "\n\nQUESTION: " + q.text;
        final String finalStatement = statement;
        final String hint = q.hint1 == null ? "" : q.hint1;
        final String reference = q.referenceAnswer;
        final long sectionId = q.sectionId;
        Context app = getApplicationContext();

        btnAi.setEnabled(false);
        showFeedback(getString(R.string.ws_ai_loading));
        AppExecutors.run(() -> {
            if (sectionId == 0) return "";
            CourseSection s = AppDatabase.getInstance(app).courseSectionDao().getById(sectionId);
            if (s == null || s.text == null) return "";
            return s.text.length() > 1500 ? s.text.substring(0, 1500) : s.text;
        }, excerpt -> AiCoach.ask(mode, finalStatement, excerpt, hint, reference, answer,
                Locale.getDefault().getLanguage(), new AiCoach.Callback() {
                    @Override public void onSuccess(AiCoach.Reply reply) {
                        btnAi.setEnabled(true);
                        showFeedback(reply.hasPlan()
                                ? PlanFormatter.format(WorkspaceActivity.this, reply)
                                : reply.text);
                    }
                    @Override public void onError() {
                        btnAi.setEnabled(true);
                        showFeedback(getString(R.string.ws_ai_error));
                    }
                }));
    }
    private void capturePhoto() {
        Question q = currentQuestion();
        if (q == null) return;
        File dir = new File(getFilesDir(), "photos");
        if (!dir.exists() && !dir.mkdirs()) return;
        pendingPhoto = new File(dir, "q" + q.id + "_" + System.currentTimeMillis() + ".jpg");
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider",
                pendingPhoto);
        takePhoto.launch(uri);
    }

    private void onPhotoTaken(File file) {
        Question q = currentQuestion();
        if (q == null) return;
        Attempt a = attemptMap.get(q.id);
        if (a == null) {
            a = new Attempt();
            a.userId = userId;
            a.questionId = q.id;
            attemptMap.put(q.id, a);
        }
        a.imagePath = file.getAbsolutePath();
        final long questionId = q.id;
        final String path = file.getAbsolutePath();
        AppExecutors.io(() -> attemptRepo.saveImage(userId, questionId, path));
        showPhoto(path);
    }

    private void showPhoto(String path) {
        if (path == null || path.isEmpty() || !new File(path).exists()) {
            imagePhoto.setVisibility(View.GONE);
            return;
        }
        AppExecutors.run(() -> {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            int sample = 1;
            while (bounds.outWidth / sample > 1200) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            return BitmapFactory.decodeFile(path, opts);
        }, (Bitmap bitmap) -> {
            if (bitmap == null) return;
            imagePhoto.setImageBitmap(bitmap);
            imagePhoto.setVisibility(View.VISIBLE);
        });
    }

    private void shareAnswer() {
        Question q = currentQuestion();
        if (q == null) return;
        Exercise e = exerciseList.get(exerciseIndex);
        String answer = text(editAnswer);
        Attempt a = attemptMap.get(q.id);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.exercise_label, e.number));
        if (!answer.isEmpty()) {
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, answer);
        } else if (a != null && a.imagePath != null && new File(a.imagePath).exists()) {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider",
                    new File(a.imagePath));
            send.setType("image/jpeg");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } else {
            Toast.makeText(this, R.string.ws_share_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
    }
}