package com.example.course2tp.ui.common;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.course2tp.R;
import com.example.course2tp.core.AppExecutors;
import com.example.course2tp.core.BaseActivity;
import com.example.course2tp.core.Session;
import com.example.course2tp.data.repo.AuthRepository;
import com.example.course2tp.data.repo.SubjectRepository;
import com.example.course2tp.ui.Navigation;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;

public abstract class AbstractHomeActivity extends BaseActivity {

    protected long userId;
    protected SubjectRepository subjects;
    private CardAdapter adapter;
    private TextView textEmpty;

    @Override
    protected boolean isRootScreen() {
        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userId = Session.userId(this);
        if (userId == -1) {
            Navigation.logout(this);
            return;
        }
        setContentView(R.layout.activity_home);
        padSystemBars(findViewById(R.id.content));

        subjects = new SubjectRepository(this);
        textEmpty = findViewById(R.id.textEmpty);
        textEmpty.setText(emptyRes());
        ((TextView) findViewById(R.id.textSection)).setText(R.string.your_subjects);

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CardAdapter(this::onSubjectClicked);
        list.setAdapter(adapter);

        ExtendedFloatingActionButton fab = findViewById(R.id.fab);
        fab.setText(fabLabel());
        fab.setOnClickListener(v -> onAddClicked());

        TextView welcome = findViewById(R.id.textWelcome);
        AppExecutors.run(() -> new AuthRepository(this).getUser(userId), user -> {
            if (user != null) welcome.setText(getString(welcomeRes(), user.name));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) reload();
    }

    protected void reload() {
        AppExecutors.run(this::loadItems, items -> {
            adapter.submit(items);
            textEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            Navigation.logout(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    protected abstract List<CardItem> loadItems();
    @StringRes protected abstract int fabLabel();
    @StringRes protected abstract int welcomeRes();
    @StringRes protected abstract int emptyRes();
    protected abstract void onAddClicked();
    protected abstract void onSubjectClicked(CardItem item);
}