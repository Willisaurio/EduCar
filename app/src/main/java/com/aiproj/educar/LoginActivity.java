package com.aiproj.educar;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // ActionListeners
        Button btnLogin = findViewById(R.id.btnLogin), btnSignUp = findViewById(R.id.btnSignUp);
        btnLogin.setOnClickListener(v -> login());
        btnSignUp.setOnClickListener(v -> signUp());

    }

    public void login() {
        // TODO: Implement login functionality
        EditText etUsername = findViewById(R.id.etUsername), etPassword = findViewById(R.id.etPassword);
        String username = etUsername.getText().toString(), password = etPassword.getText().toString();
        UserDao dao = new UserDao();
        if (dao.authenticate(username, password)) {
            AppPreferences.setLogged(this, true);
            AppPreferences.setUser(this, username);
            finish();
        } else {

        }
    }

    public void signUp() {
        // TODO: Implement sign up functionality

    }

}
