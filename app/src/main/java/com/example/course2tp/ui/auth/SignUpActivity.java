package com.example.course2tp.ui.auth;

import android.os.Bundle;
import android.view.View;

import com.example.course2tp.R;
import com.example.course2tp.core.AppExecutors;
import com.example.course2tp.core.BaseActivity;
import com.example.course2tp.core.Session;
import com.example.course2tp.data.model.User;
import com.example.course2tp.data.repo.AuthRepository;
import com.example.course2tp.ui.Navigation;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

public class SignUpActivity extends BaseActivity {

    private static final class Result {
        final int code;
        final User user;
        Result(int code, User user) {
            this.code = code;
            this.user = user;
        }
    }

    private TextInputEditText editName;
    private TextInputEditText editEmail;
    private TextInputEditText editPassword;
    private MaterialButtonToggleGroup roleGroup;
    private MaterialButton btnSignUp;
    private AuthRepository auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        setTitle(R.string.signup_title);
        padSystemBars(findViewById(R.id.content));

        auth = new AuthRepository(this);
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        roleGroup = findViewById(R.id.roleGroup);
        btnSignUp = findViewById(R.id.btnSignUp);
        btnSignUp.setOnClickListener(this::submit);
    }

    private void submit(View view) {
        String name = text(editName);
        String email = text(editEmail);
        String password = editPassword.getText() == null ? "" : editPassword.getText().toString();
        String role = roleGroup.getCheckedButtonId() == R.id.btnRoleTeacher
                ? User.ROLE_TEACHER : User.ROLE_STUDENT;

        btnSignUp.setEnabled(false);
        AppExecutors.run(() -> {
            int code = auth.signUp(name, email, password, role);
            User user = code == AuthRepository.OK ? auth.login(email, password) : null;
            return new Result(code, user);
        }, result -> {
            btnSignUp.setEnabled(true);
            if (result.code == AuthRepository.EMAIL_TAKEN) {
                Snackbar.make(view, R.string.error_email_taken, Snackbar.LENGTH_LONG).show();
            } else if (result.code != AuthRepository.OK || result.user == null) {
                Snackbar.make(view, R.string.error_invalid_signup, Snackbar.LENGTH_LONG).show();
            } else {
                Session.start(this, result.user);
                Navigation.openHome(this, result.user.role);
            }
        }, error -> btnSignUp.setEnabled(true));
    }
}