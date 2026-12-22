package com.aiproj.educar;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for managing 'routes' records in the Supabase database.
 * <p>
 * NOTE: All network operations are synchronous and must be invoked on a background thread.
 */
@SuppressWarnings("ALL")
public class RouteDAO {

    private static final String TAG = "RouteDAO";

    private static final String SUPABASE_URL = "https://bhmwecedimacvsffaxdk.supabase.co";
    private static final String SUPABASE_KEY = "sb_publishable_MbMgiCCG2HytlVoLZbYy6g_nRQyxejl";
    private static final String TABLE_NAME = "routes";

    /**
     * Inserts a new Route record into the 'routes' table in Supabase.
     * Rejects the transaction if origin or destination are empty or null.
     * Sets optional fields to JSON null if they are null or empty strings.
     *
     * @param route Route object containing origin, destination, department_time, arrival_time, property_of, capacity
     * @return true if insertion succeeded, false if rejected or failed
     */
    public boolean insert(Route route) {
        if (route == null
                || route.getOrigin() == null || route.getOrigin().trim().isEmpty()
                || route.getDestination() == null || route.getDestination().trim().isEmpty()) {
            Log.w(TAG, "Insert transaction rejected: origin and destination cannot be null or empty.");
            return false;
        }

        try {
            String targetUrl = SUPABASE_URL + "/rest/v1/" + TABLE_NAME;
            HttpURLConnection conn = createConnection(targetUrl, "POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Prefer", "return=minimal");
            conn.setDoOutput(true);

            JSONObject jsonPayload = new JSONObject();
            jsonPayload.put("origin", route.getOrigin().trim());
            jsonPayload.put("destination", route.getDestination().trim());

            if (route.getDepartmentTime() != null && !route.getDepartmentTime().trim().isEmpty()) {
                jsonPayload.put("department_time", route.getDepartmentTime().trim());
            } else {
                jsonPayload.put("department_time", JSONObject.NULL);
            }

            if (route.getArrivalTime() != null && !route.getArrivalTime().trim().isEmpty()) {
                jsonPayload.put("arrival_time", route.getArrivalTime().trim());
            } else {
                jsonPayload.put("arrival_time", JSONObject.NULL);
            }

            if (route.getPropertyOf() != null && !route.getPropertyOf().trim().isEmpty()) {
                jsonPayload.put("property_of", route.getPropertyOf().trim());
            } else {
                jsonPayload.put("property_of", JSONObject.NULL);
            }

            if (route.getCapacity() != null) {
                jsonPayload.put("capacity", route.getCapacity());
            } else {
                jsonPayload.put("capacity", JSONObject.NULL);
            }

            byte[] input = jsonPayload.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            conn.disconnect();

            return responseCode == HttpURLConnection.HTTP_CREATED || responseCode == HttpURLConnection.HTTP_OK;
        } catch (Exception e) {
            Log.e(TAG, "Error inserting route", e);
        }
        return false;
    }

    /**
     * Retrieves all Route records from the 'routes' table in Supabase.
     *
     * @return List of Route objects retrieved from the database
     */
    public List<Route> selectAll() {
        List<Route> routes = new ArrayList<>();
        try {
            String queryUrl = SUPABASE_URL + "/rest/v1/" + TABLE_NAME + "?select=*";
            HttpURLConnection conn = createConnection(queryUrl, "GET");

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                String response = readStream(conn.getInputStream());
                conn.disconnect();
                routes = parseRoutesJson(response);
            } else {
                conn.disconnect();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error selecting all routes", e);
        }
        return routes;
    }

    /**
     * Retrieves Route records filtered by the owner's username ('property_of' field).
     *
     * @param propertyOf Foreign key user identifier / username
     * @return List of Route objects belonging to the user
     */
    public List<Route> selectByPropertyOf(String propertyOf) {
        List<Route> routes = new ArrayList<>();
        if (propertyOf == null || propertyOf.trim().isEmpty()) {
            return routes;
        }
        try {
            String queryUrl = SUPABASE_URL + "/rest/v1/" + TABLE_NAME
                    + "?property_of=eq." + URLEncoder.encode(propertyOf, StandardCharsets.UTF_8.name())
                    + "&select=*";
            HttpURLConnection conn = createConnection(queryUrl, "GET");

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                String response = readStream(conn.getInputStream());
                conn.disconnect();
                routes = parseRoutesJson(response);
            } else {
                conn.disconnect();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error selecting routes by property_of", e);
        }
        return routes;
    }

    /**
     * Retrieves a single Route record by its unique database ID.
     *
     * @param id The auto-generated database primary key
     * @return Route object if found, or null otherwise
     */
    public Route selectById(long id) {
        try {
            String queryUrl = SUPABASE_URL + "/rest/v1/" + TABLE_NAME
                    + "?id=eq." + id
                    + "&select=*";
            HttpURLConnection conn = createConnection(queryUrl, "GET");

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                String response = readStream(conn.getInputStream());
                conn.disconnect();
                List<Route> routes = parseRoutesJson(response);
                if (!routes.isEmpty()) {
                    return routes.get(0);
                }
            } else {
                conn.disconnect();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error selecting route by id", e);
        }
        return null;
    }

    /**
     * Retrieves Route records where origin or destination matches the name (case-insensitive search).
     *
     * @param name Search query string for origin or destination
     * @return List of matching Route objects
     */
    public List<Route> selectByName(String name) {
        List<Route> routes = new ArrayList<>();
        if (name == null || name.trim().isEmpty()) {
            return selectAll();
        }
        try {
            String cleanName = name.trim();
            String encodedName = URLEncoder.encode("*" + cleanName + "*", StandardCharsets.UTF_8.name());
            String queryUrl = SUPABASE_URL + "/rest/v1/" + TABLE_NAME
                    + "?or=(origin.ilike." + encodedName + ",destination.ilike." + encodedName + ")"
                    + "&select=*";
            HttpURLConnection conn = createConnection(queryUrl, "GET");

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                String response = readStream(conn.getInputStream());
                conn.disconnect();
                routes = parseRoutesJson(response);
            } else {
                conn.disconnect();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error selecting routes by name", e);
        }
        return routes;
    }

    /**
     * Retrieves Route records whose departure time is within a 10 minute threshold
     * (+/- 10 minutes) of the specified time.
     *
     * @param time Selected time string (e.g. "08:30")
     * @return List of matching Route objects
     */
    public List<Route> selectByTime(String time) {
        List<Route> routes = new ArrayList<>();
        if (time == null || time.trim().isEmpty()) {
            return selectAll();
        }
        try {
            String[] range = calculateTimeRange(time);
            if (range == null) {
                return selectAll();
            }
            String startTime = range[0];
            String endTime = range[1];

            String queryUrl = SUPABASE_URL + "/rest/v1/" + TABLE_NAME
                    + "?department_time=gte." + URLEncoder.encode(startTime, StandardCharsets.UTF_8.name())
                    + "&department_time=lte." + URLEncoder.encode(endTime, StandardCharsets.UTF_8.name())
                    + "&select=*";
            HttpURLConnection conn = createConnection(queryUrl, "GET");

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                String response = readStream(conn.getInputStream());
                conn.disconnect();
                routes = parseRoutesJson(response);
            } else {
                conn.disconnect();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error selecting routes by time", e);
        }
        return routes;
    }

    /**
     * Retrieves Route records matching both the name search and the time threshold (+/- 10 minutes).
     *
     * @param name Search query string for origin or destination
     * @param time Selected time string (e.g. "08:30")
     * @return List of matching Route objects
     */
    public List<Route> selectByNameAndTime(String name, String time) {
        List<Route> routes = new ArrayList<>();
        if ((name == null || name.trim().isEmpty()) && (time == null || time.trim().isEmpty())) {
            return selectAll();
        }
        if (name == null || name.trim().isEmpty()) {
            return selectByTime(time);
        }
        if (time == null || time.trim().isEmpty()) {
            return selectByName(name);
        }
        try {
            String cleanName = name.trim();
            String encodedName = URLEncoder.encode("*" + cleanName + "*", StandardCharsets.UTF_8.name());

            String[] range = calculateTimeRange(time);
            if (range == null) {
                return selectByName(name);
            }
            String startTime = range[0];
            String endTime = range[1];

            String queryUrl = SUPABASE_URL + "/rest/v1/" + TABLE_NAME
                    + "?or=(origin.ilike." + encodedName + ",destination.ilike." + encodedName + ")"
                    + "&department_time=gte." + URLEncoder.encode(startTime, StandardCharsets.UTF_8.name())
                    + "&department_time=lte." + URLEncoder.encode(endTime, StandardCharsets.UTF_8.name())
                    + "&select=*";
            HttpURLConnection conn = createConnection(queryUrl, "GET");

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                String response = readStream(conn.getInputStream());
                conn.disconnect();
                routes = parseRoutesJson(response);
            } else {
                conn.disconnect();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error selecting routes by name and time", e);
        }
        return routes;
    }

    private String[] calculateTimeRange(String timeStr) {
        if (timeStr == null || timeStr.trim().isEmpty()) {
            return null;
        }
        try {
            String cleanTime = timeStr.trim();
            String[] parts = cleanTime.split(":");
            if (parts.length < 2) {
                return null;
            }
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);

            int totalMinutes = hours * 60 + minutes;
            int startMinutes = totalMinutes - 10;
            int endMinutes = totalMinutes + 10;

            if (startMinutes < 0) startMinutes = 0;
            if (endMinutes > 1439) endMinutes = 1439; // 23:59

            String startTime = String.format("%02d:%02d:00", startMinutes / 60, startMinutes % 60);
            String endTime = String.format("%02d:%02d:00", endMinutes / 60, endMinutes % 60);

            return new String[]{startTime, endTime};
        } catch (Exception e) {
            Log.e(TAG, "Error calculating time range for " + timeStr, e);
            return null;
        }
    }

    private List<Route> parseRoutesJson(String jsonResponse) {
        List<Route> routes = new ArrayList<>();
        if (jsonResponse == null || jsonResponse.trim().isEmpty()) {
            return routes;
        }
        try {
            JSONArray jsonArray = new JSONArray(jsonResponse);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);

                long id = obj.optLong("id", 0);
                String origin = obj.optString("origin", "");
                String destination = obj.optString("destination", "");
                String departmentTime = obj.isNull("department_time") ? null : obj.optString("department_time");
                String arrivalTime = obj.isNull("arrival_time") ? null : obj.optString("arrival_time");
                String propertyOf = obj.isNull("property_of") ? null : obj.optString("property_of");
                Short capacity = obj.isNull("capacity") ? null : (short) obj.optInt("capacity");

                Route route = new Route(id, origin, destination, departmentTime, arrivalTime, propertyOf, capacity);
                routes.add(route);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing routes JSON", e);
        }
        return routes;
    }

    private HttpURLConnection createConnection(String urlString, String method) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setRequestProperty("apikey", SUPABASE_KEY);
        conn.setRequestProperty("Authorization", "Bearer " + SUPABASE_KEY);
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        return conn;
    }

    private String readStream(InputStream is) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        return sb.toString();
    }
}
