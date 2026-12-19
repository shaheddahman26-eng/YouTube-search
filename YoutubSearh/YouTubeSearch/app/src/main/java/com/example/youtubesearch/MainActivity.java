package com.example.youtubesearch;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.youtubesearch.model.VideoItem;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity {

    private static final int MAX_RESULTS = 25;

    // Values for the bonus spinners (same order as the arrays in strings.xml)
    private static final String[] SORT_VALUES = {"relevance", "date", "viewCount", "rating"};
    private static final String[] DURATION_VALUES = {"any", "short", "medium", "long"};

    private EditText etSearch, etChannelId;
    private Button btnSearch;
    private Spinner spSort, spDuration, spDate;
    private ProgressBar progressBar;
    private TextView tvMessage;
    private RecyclerView recyclerView;

    private VideoAdapter adapter;
    private YouTubeApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etSearch = findViewById(R.id.etSearch);
        etChannelId = findViewById(R.id.etChannelId);
        btnSearch = findViewById(R.id.btnSearch);
        spSort = findViewById(R.id.spSort);
        spDuration = findViewById(R.id.spDuration);
        spDate = findViewById(R.id.spDate);
        progressBar = findViewById(R.id.progressBar);
        tvMessage = findViewById(R.id.tvMessage);
        recyclerView = findViewById(R.id.recyclerView);

        api = new YouTubeApi();

        adapter = new VideoAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Search with the button
        btnSearch.setOnClickListener(v -> startSearch());

        // Search with the Enter / Search key on the keyboard
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            boolean enterPressed = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_SEARCH || enterPressed) {
                startSearch();
                return true;
            }
            return false;
        });

        showMessage(getString(R.string.hint_start));
    }

    private void startSearch() {
        String query = etSearch.getText().toString().trim();

        // 1) Empty input
        if (query.isEmpty()) {
            etSearch.setError(getString(R.string.error_empty));
            showMessage(getString(R.string.error_empty));
            return;
        }

        // 2) No internet
        if (!isNetworkAvailable()) {
            showMessage(getString(R.string.error_no_internet));
            return;
        }

        hideKeyboard();
        showLoading();

        String order = SORT_VALUES[spSort.getSelectedItemPosition()];
        String duration = DURATION_VALUES[spDuration.getSelectedItemPosition()];
        String publishedAfter = getPublishedAfter(spDate.getSelectedItemPosition());
        String channelId = etChannelId.getText().toString().trim();

        api.search(query, MAX_RESULTS, order, duration, publishedAfter, channelId,
                new YouTubeApi.Callback() {
                    @Override
                    public void onSuccess(List<VideoItem> videos) {
                        if (isFinishing() || isDestroyed()) return;
                        progressBar.setVisibility(View.GONE);   // hide the loading
                        btnSearch.setEnabled(true);

                        // 3) No results
                        if (videos.isEmpty()) {
                            adapter.clear();
                            showMessage(getString(R.string.error_no_results, query));
                        } else {
                            tvMessage.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                            adapter.setVideos(videos);
                            recyclerView.scrollToPosition(0);
                        }
                    }

                    @Override
                    public void onError(String message) {
                        if (isFinishing() || isDestroyed()) return;
                        progressBar.setVisibility(View.GONE);   // hide the loading
                        btnSearch.setEnabled(true);
                        adapter.clear();
                        showMessage(message);
                    }
                });
    }

    // ------------------------ helpers ------------------------

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        tvMessage.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
        btnSearch.setEnabled(false);     // so the user can't press it many times
    }

    private void showMessage(String message) {
        recyclerView.setVisibility(View.GONE);
        tvMessage.setText(message);
        tvMessage.setVisibility(View.VISIBLE);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        View view = getCurrentFocus();
        if (imm != null && view != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        Network network = cm.getActiveNetwork();
        if (network == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    // Bonus: upload date filter -> the "publishedAfter" parameter (needs RFC 3339 format)
    // 0 = any time, 1 = today, 2 = this week, 3 = this month, 4 = this year
    private String getPublishedAfter(int position) {
        if (position == 0) return null;

        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        switch (position) {
            case 1: calendar.add(Calendar.DAY_OF_YEAR, -1); break;
            case 2: calendar.add(Calendar.DAY_OF_YEAR, -7); break;
            case 3: calendar.add(Calendar.MONTH, -1); break;
            case 4: calendar.add(Calendar.YEAR, -1); break;
        }
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(calendar.getTime());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        api.shutdown();
    }
}
