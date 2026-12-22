package com.aiproj.educar;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Check if user is logged in
        if (!AppPreferences.isLogged(this)) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        }

        // Add the toolbar and its menu
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Add ActionListeners
        findViewById(R.id.btn_search).setOnClickListener(v -> gotoSearch());
        findViewById(R.id.btn_publish).setOnClickListener(v -> gotoPublish());

        updateGreeting();

    } // END onCreate

    @Override
    protected void onResume() {
        super.onResume();
        updateGreeting();
    }

    private void updateGreeting() {
        TextView tvGreeting = findViewById(R.id.tvGreeting);
        if (tvGreeting != null) {
            String userName = AppPreferences.getUser(this);
            if (userName == null || userName.trim().isEmpty()) {
                userName = "user";
            }
            tvGreeting.setText(getString(R.string.greeting, userName));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            gotoSettings();
            return true;
        } else if (id == R.id.action_logout) {
            AppPreferences.setLogged(this, false);
            AppPreferences.setUser(this, null);
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void gotoSearch() {
        if (!AppPreferences.isLogged(this)) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        } else {
            Intent intent = new Intent(this, SearchRouteActivity.class);
            startActivity(intent);
        }
    }

    private void gotoPublish() {
        if (!AppPreferences.isLogged(this)) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        } else {
            Intent intent = new Intent(this, NewRouteActivity.class);
            startActivity(intent);
        }
    }

    private void gotoSettings(){
        if (!AppPreferences.isLogged(this)) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        } else {
            //TODO uncomment when settings activity is ready
//            Intent intent = new Intent(this, SettingsActivity.class);
//            startActivity(intent);
            // TODO remove when settings activity is ready
            Utils.sayShort(this, "SETTINGS NOT IMPLEMENTED");
        }
    }
}
