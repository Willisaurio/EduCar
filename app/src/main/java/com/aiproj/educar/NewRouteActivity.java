package com.aiproj.educar;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class NewRouteActivity extends AppCompatActivity {

    private TextInputEditText etRouteId;
    private TextInputEditText etOrigin;
    private TextInputEditText etDestination;
    private TextInputEditText etDepartureTime;
    private TextInputEditText etArrivalTime;
    private TextInputEditText etPropertyOf;
    private TextInputEditText etCapacity;
    private MaterialButton btnCreateRoute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.new_route_activity);

        initViews();
        setupListeners();
    }

    private void initViews() {
        etRouteId = findViewById(R.id.etRouteId);
        etOrigin = findViewById(R.id.etOrigin);
        etDestination = findViewById(R.id.etDestination);
        etDepartureTime = findViewById(R.id.etDepartureTime);
        etArrivalTime = findViewById(R.id.etArrivalTime);
        etPropertyOf = findViewById(R.id.etPropertyOf);
        etCapacity = findViewById(R.id.etCapacity);
        btnCreateRoute = findViewById(R.id.btnCreateRoute);
    }

    private void setupListeners() {
        btnCreateRoute.setOnClickListener(v -> createRoute());
    }

    private void createRoute() {
        String idStr = getInputValue(etRouteId);
        String origin = getInputValue(etOrigin);
        String destination = getInputValue(etDestination);
        String departureTime = getInputValue(etDepartureTime);
        String arrivalTime = getInputValue(etArrivalTime);
        String propertyOf = getInputValue(etPropertyOf);
        String capacityStr = getInputValue(etCapacity);

        if (idStr.isEmpty() || origin.isEmpty() || destination.isEmpty()
                || departureTime.isEmpty() || arrivalTime.isEmpty()
                || propertyOf.isEmpty() || capacityStr.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos de la ruta.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Acción de crear ruta
        Toast.makeText(this, "Ruta creada exitosamente", Toast.LENGTH_SHORT).show();
    }

    private String getInputValue(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
}
