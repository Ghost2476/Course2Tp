package com.example.course2tp.ui.common;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.Context;
import android.util.Log;

import com.example.course2tp.importer.ImportReport;
import com.example.course2tp.importer.ImportService;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.example.course2tp.ui.student.WorkspaceActivity;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.course2tp.R;
import com.example.course2tp.core.AppExecutors;
import com.example.course2tp.core.BaseActivity;
import com.example.course2tp.core.Extras;
import com.example.course2tp.core.Session;
import com.example.course2tp.data.model.CourseDocument;
import com.example.course2tp.data.model.PracticalWork;
import com.example.course2tp.data.model.Subject;
import com.example.course2tp.data.model.User;
import com.example.course2tp.data.repo.DocumentRepository;
import com.example.course2tp.data.repo.SubjectRepository;
import com.example.course2tp.pdf.DocumentStore;
import com.example.course2tp.pdf.PdfViewerActivity;
import com.example.course2tp.ui.teacher.ReviewTpActivity;

import java.util.ArrayList;
import java.util.List;

public class SubjectActivity extends BaseActivity {

    private static final int KIND_COURSE = 1;
    private static final int KIND_TP = 2;

    private long subjectId;
    private boolean teacher;
    private SubjectRepository subjects;
    private DocumentRepository docs;
    private CardList cards;
    private TextView textEmpty;

    private final ActivityResultLauncher<String[]> pickCourse =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(),
                    uri -> onPicked(uri, true));
    private final ActivityResultLauncher<String[]> pickTp =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(),
                    uri -> onPicked(uri, false));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject);
        padSystemBars(findViewById(R.id.content));

        subjectId = getIntent().getLongExtra(Extras.SUBJECT_ID, -1);
        teacher = User.ROLE_TEACHER.equals(Session.role(this));
        subjects = new SubjectRepository(this);
        docs = new DocumentRepository(this);

        textEmpty = findViewById(R.id.textEmpty);
        textEmpty.setText(teacher ? R.string.empty_documents_teacher
                : R.string.empty_documents_student);
        ((TextView) findViewById(R.id.textSection)).setText(R.string.section_documents);

        cards = new CardList(findViewById(R.id.list), this::onDocumentClicked);
        if (teacher) cards.setOnItemLongClick(this::confirmDelete);

        View codeCard = findViewById(R.id.codeCard);
        View buttonRow = findViewById(R.id.buttonRow);
        codeCard.setVisibility(teacher ? View.VISIBLE : View.GONE);
        buttonRow.setVisibility(teacher ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnAddCourse).setOnClickListener(v ->
                pickCourse.launch(new String[]{"application/pdf"}));
        findViewById(R.id.btnAddTp).setOnClickListener(v ->
                pickTp.launch(new String[]{"application/pdf"}));

        AppExecutors.run(() -> subjects.getSubject(subjectId), this::showSubject);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (cards != null) reload();
    }

    private void showSubject(Subject subject) {
        if (subject == null) {
            finish();
            return;
        }
        setTitle(subject.name);
        ((TextView) findViewById(R.id.textSubjectTitle)).setText(subject.name);
        if (teacher) {
            ((TextView) findViewById(R.id.textCode)).setText(subject.joinCode);
            findViewById(R.id.btnShareCode).setOnClickListener(v -> shareCode(subject));
        }
    }

    private void shareCode(Subject subject) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_code_subject, subject.name));
        send.putExtra(Intent.EXTRA_TEXT,
                getString(R.string.share_code_text, subject.name, subject.joinCode));
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
    }

    private void onPicked(Uri uri, boolean course) {
        if (uri == null) return;
        View progress = findViewById(R.id.progress);
        progress.setVisibility(View.VISIBLE);
        AppExecutors.run(() -> {
            Context app = getApplicationContext();
            String path = DocumentStore.importPdf(app, uri);
            String title = DocumentStore.displayName(app, uri);
            long id = course ? docs.addCourse(subjectId, title, path, false)
                    : docs.addWork(subjectId, title, path, false);
            try {
                return course ? ImportService.importCourse(app, id)
                        : ImportService.importTp(app, id, "");
            } catch (Exception e) {
                Log.e("Import", "Parsing failed", e);
                return ImportReport.failure();
            }
        }, report -> {
            progress.setVisibility(View.GONE);
            ImportMessages.showResult(this, ImportMessages.describe(this, report, course));
            reload();
        }, error -> {
            progress.setVisibility(View.GONE);
            ImportMessages.showResult(this, getString(R.string.import_failed));
        });
    }



    private void confirmDelete(CardItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_document_title)
                .setMessage(getString(R.string.delete_document_message, item.title))
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        AppExecutors.run(() -> {
                            if (item.kind == KIND_COURSE) docs.deleteCourse(item.id);
                            else docs.deleteWork(item.id);
                            return true;
                        }, done -> reload()))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void reload() {
        AppExecutors.run(this::loadItems, items -> {
            cards.submit(items);
            textEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private List<CardItem> loadItems() {
        List<CardItem> items = new ArrayList<>();
        for (CourseDocument c : docs.getCourses(subjectId)) {
            items.add(new CardItem(c.id, c.title, getString(R.string.type_course), KIND_COURSE));
        }
        for (PracticalWork w : docs.getWorks(subjectId)) {
            items.add(new CardItem(w.id, w.title, getString(R.string.type_tp), KIND_TP));
        }
        return items;
    }

    private void onDocumentClicked(CardItem item) {
        if (item.kind == KIND_COURSE) {
            AppExecutors.run(() -> docs.getCourse(item.id), c -> {
                if (c != null) PdfViewerActivity.start(this, c.pdfPath, c.bundled, 1, c.title);
            });
        } else if (teacher) {
            Intent intent = new Intent(this, ReviewTpActivity.class);
            intent.putExtra(Extras.WORK_ID, item.id);
            startActivity(intent);
        } else {
            Intent intent = new Intent(this, WorkspaceActivity.class);
            intent.putExtra(Extras.WORK_ID, item.id);
            startActivity(intent);
        }
    }
}