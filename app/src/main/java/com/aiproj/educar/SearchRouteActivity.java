package com.aiproj.educar;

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
import java.util.List;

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
        loadRoutesFromDatabase();

        EditText etSearch = findViewById(R.id.etSearch);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterRoutes(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void loadRoutesFromDatabase() {
        new Thread(() -> {
            List<Route> routesFromDb = routeDAO.selectAll();
            allRoutesList = new ArrayList<>(routesFromDb);
            runOnUiThread(() -> {
                if (adapter != null) {
                    adapter.setRoutes(allRoutesList);
                }
            });
        }).start();
    }

    private void filterRoutes(String query) {
        if (query == null || query.trim().isEmpty()) {
            if (adapter != null) {
                adapter.setRoutes(allRoutesList);
            }
            return;
        }

        String lowerQuery = query.toLowerCase().trim();
        ArrayList<Route> filteredList = new ArrayList<>();
        for (Route route : allRoutesList) {
            boolean matchesOrigin = route.getOrigin() != null && route.getOrigin().toLowerCase().contains(lowerQuery);
            boolean matchesDestination = route.getDestination() != null && route.getDestination().toLowerCase().contains(lowerQuery);
            if (matchesOrigin || matchesDestination) {
                filteredList.add(route);
            }
        }

        if (adapter != null) {
            adapter.setRoutes(filteredList);
        }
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
