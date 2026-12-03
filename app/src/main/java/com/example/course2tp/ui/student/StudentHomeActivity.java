package com.example.course2tp.ui.student;

import android.widget.Toast;

import com.example.course2tp.R;
import com.example.course2tp.core.AppExecutors;
import com.example.course2tp.data.model.Subject;
import com.example.course2tp.data.model.User;
import com.example.course2tp.data.repo.AuthRepository;
import com.example.course2tp.data.repo.SubjectRepository;
import com.example.course2tp.ui.common.AbstractHomeActivity;
import com.example.course2tp.ui.common.CardItem;
import com.example.course2tp.ui.common.InputDialog;

import android.content.Intent;
import com.example.course2tp.core.Extras;
import com.example.course2tp.ui.common.SubjectActivity;

import java.util.ArrayList;
import java.util.List;

public class StudentHomeActivity extends AbstractHomeActivity {

    @Override
    protected List<CardItem> loadItems() {
        AuthRepository auth = new AuthRepository(this);
        List<CardItem> items = new ArrayList<>();
        for (Subject s : subjects.getForStudent(userId)) {
            User teacher = auth.getUser(s.teacherId);
            String by = teacher == null ? "" : getString(R.string.subject_by, teacher.name);
            items.add(new CardItem(s.id, s.name, by));
        }
        return items;
    }

    @Override protected int fabLabel() { return R.string.fab_join; }
    @Override protected int welcomeRes() { return R.string.welcome_student; }
    @Override protected int emptyRes() { return R.string.empty_student; }

    @Override
    protected void onAddClicked() {
        InputDialog.show(this, R.string.dialog_join_title, R.string.join_code_hint,
                code -> AppExecutors.run(() -> subjects.join(userId, code), result -> {
                    int message = result == SubjectRepository.JOIN_OK ? R.string.join_ok
                            : result == SubjectRepository.JOIN_ALREADY ? R.string.join_already
                            : R.string.join_unknown;
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    reload();
                }));
    }

    @Override
    protected void onSubjectClicked(CardItem item) {
        Intent intent = new Intent(this, SubjectActivity.class);
        intent.putExtra(Extras.SUBJECT_ID, item.id);
        startActivity(intent);
    }
}