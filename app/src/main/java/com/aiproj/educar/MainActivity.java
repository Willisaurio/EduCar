package com.aiproj.educar;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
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
            // TODO: Launch login screen when ready
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        }

        // Add the toolbar and its menu
        Toolbar toolbar  = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Add ActionListeners
        findViewById(R.id.btn_search).setOnClickListener(v -> gotoSearch());
        findViewById(R.id.btn_publish).setOnClickListener(v -> gotoPublish());



    } // END onCreate

    private void gotoSearch() {
        if(!AppPreferences.isLogged(this)){
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            // TODO uncomment when search activity is ready
//        }  else {
//        Intent intent = new Intent(this, SearchActivity.class);
//        startActivity(intent);
        }
    }

    private void gotoPublish() {
        if(!AppPreferences.isLogged(this)){
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            // TODO uncomment when publish activity is ready
//        } else {
//        Intent intent = new Intent(this, PublishActivity.class);
//        startActivity(intent);
        }
    }




}