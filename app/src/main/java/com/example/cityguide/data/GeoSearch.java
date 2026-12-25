package com.example.cityguide.data;

import android.os.Handler;
import android.os.Looper;

import com.example.cityguide.BuildConfig;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// turns a typed address into coordinates using maptiler geocoding
public class GeoSearch {

    public static class Result {
        public final double latitude;
        public final double longitude;
        public final String label;

        public Result(double latitude, double longitude, String label) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.label = label;
        }
    }

    public interface Callback {
        void onResult(Result result); // result is null when nothing was found / an error occurred
    }

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    // run the search on a background thread, return result on the main thread
    public static void search(String query, Callback callback) {
        Handler main = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            Result result = doSearch(query);
            main.post(() -> callback.onResult(result));
        });
    }

    private static Result doSearch(String query) {
        HttpURLConnection conn = null;
        try {
            String encoded = URLEncoder.encode(query, "UTF-8");
            URL url = new URL("https://api.maptiler.com/geocoding/" + encoded
                    + ".json?limit=1&key=" + BuildConfig.MAPTILER_API_KEY);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "CityGuide/1.0 (Android)");

            if (conn.getResponseCode() != 200) {
                return null;
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }

            JSONObject root = new JSONObject(sb.toString());
            JSONArray features = root.optJSONArray("features");
            if (features == null || features.length() == 0) {
                return null;
            }
            JSONObject first = features.getJSONObject(0);
            JSONArray center = first.getJSONArray("center"); // [lng, lat]
            double lng = center.getDouble(0);
            double lat = center.getDouble(1);
            String label = first.optString("place_name", first.optString("text", query));
            return new Result(lat, lng, label);
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
