package com.aiproj.educar;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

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

    } // END onCreate

    public void login() {
        EditText etUsername = findViewById(R.id.etUsername), etPassword = findViewById(R.id.etPassword);
        String username = etUsername.getText().toString(), password = etPassword.getText().toString();
        UserDao dao = new UserDao();
        if (dao.authenticate(username, password)) {
            AppPreferences.setLogged(this, true);
            AppPreferences.setUser(this, username);
            finish();
        } else {
            Utils.sayLong(this, getResources().getString(R.string.login_failed));
        }
    }

    public void signUp() {
        EditText etUsername = findViewById(R.id.etUsername), etPassword = findViewById(R.id.etPassword);
        String username = etUsername.getText().toString(), password = etPassword.getText().toString();
        UserDao dao = new UserDao();
        if (dao.isUserAvailable(username)){
            Utils.sayShort(this, getResources().getString(R.string.username_taken));
        }
        if (dao.register(username, password)) {
            AppPreferences.setLogged(this, true);
            AppPreferences.setUser(this, username);
            finish();
        } else {
            Utils.sayLong(this, getResources().getString(R.string.sign_up_failed));
        }
    }

}
