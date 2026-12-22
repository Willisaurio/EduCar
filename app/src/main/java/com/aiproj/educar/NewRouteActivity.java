package com.aiproj.educar;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.Executors;

public class NewRouteActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.new_route_activity);

        // --- --- ACTION LISTENERS --- --- //
        findViewById(R.id.btnCreateRoute).setOnClickListener(v -> publishReview());

        setupTimePicker(findViewById(R.id.etDepartureTime));
        setupTimePicker(findViewById(R.id.etArrivalTime));

        // --- ---     --------     --- --- //
    }

    private void setupTimePicker(EditText editText) {
        if (editText != null) {
            editText.setOnClickListener(v -> {
                Calendar calendar = Calendar.getInstance();
                int hour = calendar.get(Calendar.HOUR_OF_DAY);
                int minute = calendar.get(Calendar.MINUTE);
                TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, selectedHour, selectedMinute) -> {
                    String formattedTime = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute);
                    editText.setText(formattedTime);
                }, hour, minute, true);
                timePickerDialog.show();
            });

            editText.setOnLongClickListener(v -> {
                editText.setText("");
                return true;
            });
        }
    }

    private void publishReview() {
        EditText etOrigin = findViewById(R.id.etOrigin);
        EditText etDestination = findViewById(R.id.etDestination);
        EditText etDepartureTime = findViewById(R.id.etDepartureTime);
        EditText etArrivalTime = findViewById(R.id.etArrivalTime);
        EditText etCapacity = findViewById(R.id.etCapacity);

        String origin = etOrigin.getText() != null ? etOrigin.getText().toString().trim() : "";
        String destination = etDestination.getText() != null ? etDestination.getText().toString().trim() : "";

        // Origin and destination are the only non-null mandatory fields
        if (origin.isEmpty() || destination.isEmpty()) {
            Utils.sayShort(this, getString(R.string.error_origin_destination_required));
            return;
        }

        String departmentTimeStr = etDepartureTime.getText() != null ? etDepartureTime.getText().toString().trim() : "";
        String departmentTime = departmentTimeStr.isEmpty() ? null : departmentTimeStr;

        String arrivalTimeStr = etArrivalTime.getText() != null ? etArrivalTime.getText().toString().trim() : "";
        String arrivalTime = arrivalTimeStr.isEmpty() ? null : arrivalTimeStr;

        String capacityStr = etCapacity.getText() != null ? etCapacity.getText().toString().trim() : "";
        Short capacity = null;
        if (!capacityStr.isEmpty()) {
            try {
                capacity = Short.parseShort(capacityStr);
            } catch (NumberFormatException e) {
                Utils.sayShort(this, "Invalid capacity number");
                return;
            }
        }

        String user = AppPreferences.getUser(this);
        String propertyOf = (user != null && !user.trim().isEmpty()) ? user.trim() : null;

        Route route = new Route(origin, destination, departmentTime, arrivalTime, propertyOf, capacity);

        Executors.newSingleThreadExecutor().execute(() -> {
            RouteDAO dao = new RouteDAO();
            boolean success = dao.insert(route);
            runOnUiThread(() -> {
                if (success) {
                    Utils.sayShort(NewRouteActivity.this, "Route created successfully");
                    finish();
                } else {
                    Utils.sayLong(NewRouteActivity.this, "Failed to create route");
                }
            });
        });
    }
}
