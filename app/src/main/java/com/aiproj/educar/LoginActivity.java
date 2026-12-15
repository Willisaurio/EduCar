package com.aiproj.educar;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Intercept back button press to require logging in
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Utils.sayShort(LoginActivity.this, getString(R.string.login_required));
            }
        });

        // ActionListeners
        Button btnLogin = findViewById(R.id.btnLogin), btnSignUp = findViewById(R.id.btnSignUp);
        btnLogin.setOnClickListener(v -> login());
        btnSignUp.setOnClickListener(v -> signUp());

    } // END onCreate

    public void login() {
        EditText etUsername = findViewById(R.id.etUsername), etPassword = findViewById(R.id.etPassword);
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Utils.sayShort(this, getResources().getString(R.string.login_failed));
            return;
        }

        String cleanUser = username.toLowerCase();

        Executors.newSingleThreadExecutor().execute(() -> {
            UserDao dao = new UserDao();
            boolean success = dao.authenticate(cleanUser, password);
            runOnUiThread(() -> {
                if (success) {
                    AppPreferences.setLogged(LoginActivity.this, true);
                    AppPreferences.setUser(LoginActivity.this, cleanUser);
                    finish();
                } else {
                    Utils.sayLong(LoginActivity.this, getResources().getString(R.string.login_failed));
                }
            });
        });
    }

    public void signUp() {
        EditText etUsername = findViewById(R.id.etUsername), etPassword = findViewById(R.id.etPassword);
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Utils.sayShort(this, getResources().getString(R.string.sign_up_failed));
            return;
        }

        String cleanUser = username.toLowerCase();

        Executors.newSingleThreadExecutor().execute(() -> {
            UserDao dao = new UserDao();
            if (!dao.isUserAvailable(cleanUser)) {
                runOnUiThread(() -> Utils.sayShort(LoginActivity.this, getResources().getString(R.string.username_taken)));
                return;
            }

            boolean success = dao.register(cleanUser, password);
            runOnUiThread(() -> {
                if (success) {
                    AppPreferences.setLogged(LoginActivity.this, true);
                    AppPreferences.setUser(LoginActivity.this, cleanUser);
                    finish();
                } else {
                    Utils.sayLong(LoginActivity.this, getResources().getString(R.string.sign_up_failed));
                }
            });
        });
    }

}
