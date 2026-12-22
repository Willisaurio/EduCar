package com.aiproj.educar;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class SearchRouteActivity extends AppCompatActivity {

    private RouteAdapter adapter;
    private ArrayList<Route> allRoutesList = new ArrayList<>();
    private RouteDAO routeDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search_route);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        RecyclerView recyclerView = findViewById(R.id.rvRoutes);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            adapter = new RouteAdapter(allRoutesList, this::gotoRouteInfo);
            recyclerView.setAdapter(adapter);
        }

        routeDAO = new RouteDAO();
        performSearch();

        EditText etSearch = findViewById(R.id.etSearch);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    performSearch();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        EditText etTime = findViewById(R.id.etTime);
        if (etTime != null) {
            etTime.setOnClickListener(v -> {
                Calendar calendar = Calendar.getInstance();
                int hour = calendar.get(Calendar.HOUR_OF_DAY);
                int minute = calendar.get(Calendar.MINUTE);
                TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, selectedHour, selectedMinute) -> {
                    String formattedTime = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute);
                    etTime.setText(formattedTime);
                }, hour, minute, true);
                timePickerDialog.show();
            });

            etTime.setOnLongClickListener(v -> {
                etTime.setText("");
                return true;
            });

            etTime.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    performSearch();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void performSearch() {
        EditText etSearch = findViewById(R.id.etSearch);
        EditText etTime = findViewById(R.id.etTime);

        String searchQuery = etSearch != null && etSearch.getText() != null ? etSearch.getText().toString().trim() : "";
        String timeQuery = etTime != null && etTime.getText() != null ? etTime.getText().toString().trim() : "";

        new Thread(() -> {
            List<Route> resultList;
            if (searchQuery.isEmpty() && timeQuery.isEmpty()) {
                resultList = routeDAO.selectAll();
            } else if (!searchQuery.isEmpty() && timeQuery.isEmpty()) {
                resultList = routeDAO.selectByName(searchQuery);
            } else if (searchQuery.isEmpty()) {
                resultList = routeDAO.selectByTime(timeQuery);
            } else {
                resultList = routeDAO.selectByNameAndTime(searchQuery, timeQuery);
            }

            runOnUiThread(() -> {
                if (adapter != null) {
                    adapter.setRoutes(resultList);
                }
            });
        }).start();
    }

    /**
     * Action listener target method to navigate to future activity RouteInfoActivity.
     * Left empty for now as required.
     */
    public void gotoRouteInfo() {
        // Left empty for future implementation of RouteInfoActivity
    }

    /**
     * Overloaded gotoRouteInfo method accepting Route object.
     * Left empty for now as required.
     */
    public void gotoRouteInfo(Route route) {
        gotoRouteInfo();
    }
}
