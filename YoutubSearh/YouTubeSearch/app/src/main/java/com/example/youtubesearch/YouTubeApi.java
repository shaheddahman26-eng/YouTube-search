package com.example.youtubesearch;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import com.example.youtubesearch.model.SearchResponse;
import com.example.youtubesearch.model.VideoItem;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class YouTubeApi {

    // ⚠️ Put the API key from the assignment here
    private static final String API_KEY = "AIzaSyAEk7F_bbhTFUWxwJXDn5fzxviwCJYk7EY";

    private static final String BASE_URL = "https://www.googleapis.com/youtube/v3/search";

    public interface Callback {
        void onSuccess(List<VideoItem> videos);
        void onError(String message);
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Gson gson = new Gson();

    public void search(String query, int maxResults, String order, String videoDuration,
                       String publishedAfter, String channelId, Callback callback) {

        // Invalid / missing API key (checked before sending anything)
        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            callback.onError("API key is missing. Please add it in YouTubeApi.java");
            return;
        }

        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                // Build the URL (Uri.Builder also encodes spaces and special characters for us)
                Uri.Builder builder = Uri.parse(BASE_URL).buildUpon()
                        .appendQueryParameter("part", "snippet")
                        .appendQueryParameter("type", "video")
                        .appendQueryParameter("q", query)
                        .appendQueryParameter("maxResults", String.valueOf(maxResults))
                        .appendQueryParameter("order", order)
                        .appendQueryParameter("key", API_KEY);

                // Optional filters (bonus)
                if (videoDuration != null && !videoDuration.equals("any")) {
                    builder.appendQueryParameter("videoDuration", videoDuration);
                }
                if (publishedAfter != null) {
                    builder.appendQueryParameter("publishedAfter", publishedAfter);
                }
                if (channelId != null && !channelId.isEmpty()) {
                    builder.appendQueryParameter("channelId", channelId);
                }

                URL url = new URL(builder.build().toString());
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int code = connection.getResponseCode();
                boolean ok = code >= 200 && code < 300;
                InputStream stream = ok ? connection.getInputStream() : connection.getErrorStream();
                String body = readStream(stream);

                if (!ok) {
                    postError(callback, buildErrorMessage(code, body));
                    return;
                }

                SearchResponse response = gson.fromJson(body, SearchResponse.class);
                List<VideoItem> videos = (response == null || response.getItems() == null)
                        ? new ArrayList<>() : response.getItems();
                postSuccess(callback, videos);

            } catch (UnknownHostException | SocketTimeoutException e) {
                postError(callback, "Network failure. Please check your internet connection.");
            } catch (IOException e) {
                postError(callback, "Network error: " + e.getMessage());
            } catch (Exception e) {
                postError(callback, "Something went wrong while reading the results.");
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    // Turn the HTTP error code + the JSON error from YouTube into a clear message
    private String buildErrorMessage(int code, String body) {
        String reason = "";
        String message = "";
        try {
            JsonObject root = JsonParser.parseString(body).getAsJsonObject();
            JsonObject error = root.getAsJsonObject("error");
            if (error.has("message")) message = error.get("message").getAsString();
            if (error.has("errors")) {
                reason = error.getAsJsonArray("errors").get(0).getAsJsonObject()
                        .get("reason").getAsString();
            }
        } catch (Exception ignored) {
            // body was not JSON, we just use the code
        }

        if (reason.equals("quotaExceeded")) {
            return "The API quota for today is finished. Try again tomorrow.";
        }
        if (reason.equals("keyInvalid") || message.toLowerCase().contains("api key not valid")
                || code == 400 && message.toLowerCase().contains("key")) {
            return "Invalid API key. Please check the key in YouTubeApi.java";
        }
        if (code == 403) {
            return "Access denied (403). The API key may be wrong or not allowed to use YouTube API.";
        }
        if (code == 400) {
            return "Bad request (400): " + message;
        }
        return "Server error (" + code + "). Please try again.";
    }

    private String readStream(InputStream stream) throws IOException {
        if (stream == null) return "";
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        return sb.toString();
    }

    private void postSuccess(Callback cb, List<VideoItem> videos) {
        mainHandler.post(() -> cb.onSuccess(videos));
    }

    private void postError(Callback cb, String message) {
        mainHandler.post(() -> cb.onError(message));
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}
