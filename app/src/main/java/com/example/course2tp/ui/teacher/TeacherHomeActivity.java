package com.example.course2tp.ui.teacher;

import android.widget.Toast;

import com.example.course2tp.R;
import com.example.course2tp.core.AppExecutors;
import com.example.course2tp.data.model.Subject;
import com.example.course2tp.ui.common.AbstractHomeActivity;
import com.example.course2tp.ui.common.CardItem;
import com.example.course2tp.ui.common.InputDialog;
import android.content.Intent;
import com.example.course2tp.core.Extras;
import com.example.course2tp.ui.common.SubjectActivity;
import java.util.ArrayList;
import java.util.List;

public class TeacherHomeActivity extends AbstractHomeActivity {

    @Override
    protected List<CardItem> loadItems() {
        List<CardItem> items = new ArrayList<>();
        for (Subject s : subjects.getForTeacher(userId)) {
            items.add(new CardItem(s.id, s.name, getString(R.string.subject_code, s.joinCode)));
        }
        return items;
    }

    @Override protected int fabLabel() { return R.string.fab_new_subject; }
    @Override protected int welcomeRes() { return R.string.welcome_teacher; }
    @Override protected int emptyRes() { return R.string.empty_teacher; }

    @Override
    protected void onAddClicked() {
        InputDialog.show(this, R.string.dialog_new_subject_title, R.string.subject_name_hint,
                name -> AppExecutors.run(() -> subjects.create(userId, name), s -> reload()));
    }

    @Override
    protected void onSubjectClicked(CardItem item) {
        Intent intent = new Intent(this, SubjectActivity.class);
        intent.putExtra(Extras.SUBJECT_ID, item.id);
        startActivity(intent);
    }
}