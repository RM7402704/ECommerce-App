package com.example.ecommerceapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SearchActivity extends AppCompatActivity {

    private static final long DEBOUNCE_MS = 500L;
    private static final String PREFS = "search_prefs";
    private static final String KEY_RECENT = "recent_searches";

    // I HAD KEPT MY API HERE ( SerpApi KEY):-
    private static final String SERPAPI_KEY = "c8c26b291c73f2fdd4661a3a644e5c796fa4c766d2934186d597b30dc5c133fa"; // ← यहाँ अपनी key डालो

    private EditText etSearch;
    private ImageView btnClear, btnFilter;
    private RecyclerView rvResults, rvRecommended;
    private LinearLayout layoutChips;
    private HorizontalScrollView hsvRecent;
    private TextView tvRecommendedTitle;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    private SearchAdapter adapter;
    private SearchAdapter recAdapter;

    private String filterCategory = null;
    private int filterMinPrice = -1;
    private float filterMinRating = 0f;

    // ====================== सारे Methods पहले define कर दिए ======================

    private void initViews() {
        etSearch = findViewById(R.id.et_search);
        btnClear = findViewById(R.id.btn_clear);
        btnFilter = findViewById(R.id.btn_filter);
        rvResults = findViewById(R.id.rv_search_results);
        rvRecommended = findViewById(R.id.rv_recommended);
        layoutChips = findViewById(R.id.layout_chips);
        hsvRecent = findViewById(R.id.hsv_recent);
        tvRecommendedTitle = findViewById(R.id.tv_recommended_title);
    }

    private void setupRecyclerViews() {
        adapter = new SearchAdapter(this);
        rvResults.setLayoutManager(new LinearLayoutManager(this));
        rvResults.setAdapter(adapter);

        recAdapter = new SearchAdapter(this);
        rvRecommended.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvRecommended.setAdapter(recAdapter);
    }

    private void setupButtons() {
        btnClear.setOnClickListener(v -> {
            etSearch.setText("");
            btnClear.setVisibility(View.GONE);
            showRecommendedState();
        });

        btnFilter.setOnClickListener(v -> {
            Toast.makeText(this, "Filter coming soon!", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupSearchBox() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                btnClear.setVisibility(TextUtils.isEmpty(query) ? View.GONE : View.VISIBLE);

                if (searchRunnable != null) handler.removeCallbacks(searchRunnable);

                searchRunnable = () -> {
                    if (TextUtils.isEmpty(query)) {
                        showRecommendedState();
                    } else {
                        saveRecentSearch(query);
                        performLiveGoogleSearch(query);
                    }
                };
                handler.postDelayed(searchRunnable, DEBOUNCE_MS);
            }
        });
    }

    private void performLiveGoogleSearch(String keyword) {
        if (TextUtils.isEmpty(keyword)) return;

        adapter.setItems(new ArrayList<>());
        showLoadingState();

        new Thread(() -> {
            try {
                String encoded = URLEncoder.encode(keyword, "UTF-8");
                String urlStr = "https://serpapi.com/search.json?engine=google&q=" + encoded +
                        "&tbm=shop&hl=en&gl=in&api_key=" + SERPAPI_KEY;

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);

                int code = conn.getResponseCode();
                if (code != 200) {
                    runOnUiThread(() -> Toast.makeText(this, "API Error: " + code, Toast.LENGTH_SHORT).show());
                    return;
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) response.append(line);
                reader.close();

                List<Product> products = parseGoogleShoppingResults(response.toString());
                runOnUiThread(() -> displayResults(products));

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Check internet or API key", Toast.LENGTH_LONG).show();
                    showRecommendedState();
                });
            }
        }).start();
    }

    private List<Product> parseGoogleShoppingResults(String json) {
        List<Product> list = new ArrayList<>();
        try {
            JSONObject root = new JSONObject(json);
            JSONArray items = root.optJSONArray("shopping_results");
            if (items == null) return list;

            for (int i = 0; i < Math.min(items.length(), 30); i++) {
                JSONObject item = items.getJSONObject(i);

                String title = item.optString("title", "Product");
                String priceStr = item.optString("price", "₹0");
                String thumbnail = item.optString("thumbnail", "");
                String source = item.optString("source", "Online Store");

                // Price clean
                String cleanPrice = priceStr.replaceAll("[^0-9]", "");
                int price = cleanPrice.isEmpty() ? 999 : Integer.parseInt(cleanPrice);

                Product p = new Product(title, price, thumbnail);
                p.setId("live_" + System.currentTimeMillis() + "_" + i);
                p.setCategory(source);
                p.setDelivery("Free Delivery Available");

                list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private void showLoadingState() {
        hsvRecent.setVisibility(View.GONE);
        rvRecommended.setVisibility(View.GONE);
        tvRecommendedTitle.setVisibility(View.GONE);
    }

    private void displayResults(List<Product> list) {
        adapter.setItems(list);
        if (list.isEmpty()) {
            Toast.makeText(this, "No products found", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadRecommendedSafely() {
        List<Product> dummy = new ArrayList<>();
        dummy.add(new Product("iPhone 16 Pro", 129999, "https://via.placeholder.com/300/0000FF"));
        dummy.add(new Product("Samsung Galaxy S24", 79999, "https://via.placeholder.com/300/FF0000"));
        dummy.add(new Product("OnePlus 13", 69999, "https://via.placeholder.com/300/00FF00"));
        dummy.add(new Product("MacBook Air M3", 114999, "https://via.placeholder.com/300/FFFF00"));
        recAdapter.setItems(dummy);
    }

    private void showRecommendedState() {
        loadRecentSearches();
        hsvRecent.setVisibility(layoutChips.getChildCount() > 0 ? View.VISIBLE : View.GONE);
        rvRecommended.setVisibility(View.VISIBLE);
        tvRecommendedTitle.setVisibility(View.VISIBLE);
        tvRecommendedTitle.setText("Trending Products");
        adapter.setItems(new ArrayList<>());
        loadRecommendedSafely();
    }

    private void loadRecentSearches() {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        Set<String> set = sp.getStringSet(KEY_RECENT, new HashSet<>());
        layoutChips.removeAllViews();
        if (set.isEmpty()) {
            hsvRecent.setVisibility(View.GONE);
            return;
        }
        hsvRecent.setVisibility(View.VISIBLE);
        for (String s : set) layoutChips.addView(createChip(s));
    }

    private View createChip(String text) {
        TextView chip = new TextView(this);
        chip.setText(text);
        chip.setTextSize(14f);
        chip.setPadding(32, 16, 32, 16);
        chip.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);
        chip.setTextColor(0xFF111111);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(12, 8, 12, 8);
        chip.setLayoutParams(lp);
        chip.setOnClickListener(v -> {
            etSearch.setText(text);
            etSearch.setSelection(text.length());
            performLiveGoogleSearch(text);
        });
        return chip;
    }

    private void saveRecentSearch(String q) {
        if (TextUtils.isEmpty(q)) return;
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        Set<String> set = new HashSet<>(sp.getStringSet(KEY_RECENT, new HashSet<>()));
        set.remove(q);
        set.add(q);
        sp.edit().putStringSet(KEY_RECENT, set).apply();
        loadRecentSearches();
    }

    // ====================== onCreate() सबसे आखिर में ======================
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        initViews();
        setupRecyclerViews();
        loadRecentSearches();
        loadRecommendedSafely();
        setupSearchBox();
        setupButtons();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (searchRunnable != null) handler.removeCallbacks(searchRunnable);
    }
}