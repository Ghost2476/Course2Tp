package com.example.course2tp.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.example.course2tp.R;
import com.example.course2tp.core.AppExecutors;
import com.example.course2tp.core.BaseActivity;
import com.example.course2tp.core.Session;
import com.example.course2tp.data.repo.AuthRepository;
import com.example.course2tp.ui.Navigation;
import com.example.course2tp.ui.common.AboutActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends BaseActivity {

    private TextInputEditText editEmail;
    private TextInputEditText editPassword;
    private MaterialButton btnLogin;
    private AuthRepository auth;

    @Override
    protected boolean isRootScreen() {
        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Session.isLoggedIn(this)) {
            Navigation.openHome(this, Session.role(this));
            return;
        }
        setContentView(R.layout.activity_login);
        padSystemBars(findViewById(R.id.content));

        auth = new AuthRepository(this);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnLogin);

        findViewById(R.id.btnGoSignUp).setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));
        findViewById(R.id.btnAbout).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }

    public void onLoginClick(View view) {
        String email = text(editEmail);
        String password = editPassword.getText() == null ? "" : editPassword.getText().toString();
        btnLogin.setEnabled(false);
        AppExecutors.run(() -> auth.login(email, password), user -> {
            btnLogin.setEnabled(true);
            if (user == null) {
                Snackbar.make(view, R.string.error_login, Snackbar.LENGTH_LONG).show();
                return;
            }
            Session.start(this, user);
            Navigation.openHome(this, user.role);
        }, error -> btnLogin.setEnabled(true));
    }
}