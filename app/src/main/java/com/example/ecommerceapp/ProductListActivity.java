package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

public class ProductListActivity extends AppCompatActivity {

    private static final String TAG = "ProductList";

    private RecyclerView recyclerViewProducts;
    private EditText searchBar;
    private TextView tvItemCount;

    private ProductAdapter adapter;
    private final List<Product> all = new ArrayList<>();
    private final List<Product> filtered = new ArrayList<>();
    @Nullable private Timer debounceTimer;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_list);

        initViews();
        setupSearch();
        loadProductsFromFirebase(); // Adapter yahan banega
    }

    private void initViews() {
        View root = findViewById(R.id.main);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return insets;
            });
        }

        recyclerViewProducts = findViewById(R.id.recyclerViewProducts);
        searchBar = findViewById(R.id.search_bar);
        tvItemCount = findViewById(R.id.tv_item_count);

        if (recyclerViewProducts == null) {
            Toast.makeText(this, "Screen not ready.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Log.d(TAG, "initViews: Views ready");
    }

    private void setupSearch() {
        if (searchBar == null) return;

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s != null ? s.toString().trim() : "";
                debounceSearch(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void debounceSearch(String query) {
        if (debounceTimer != null) {
            debounceTimer.cancel();
        }
        debounceTimer = new Timer();
        debounceTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                runOnUiThread(() -> applyFilter(query));
            }
        }, 300);
    }

    private void loadProductsFromFirebase() {
        Log.d(TAG, "Fetching products from Firestore...");

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("products")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int size = queryDocumentSnapshots.size();
                    Log.d(TAG, "Firestore Success: " + size + " products loaded");

                    all.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        try {
                            Product p = doc.toObject(Product.class);
                            if (p != null) {
                                // CRITICAL FIX: Ensure essential fields are not null before logging/using
                                if (p.getId() != null) {
                                    all.add(p);
                                    Log.d(TAG, "Loaded: " + p.getName() + " | ₹" + p.getFinalPrice());
                                } else {
                                    Log.e(TAG, "Skipping product with null ID: " + doc.getId());
                                }
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Failed to parse product: " + doc.getId(), e);
                        }
                    }

                    String category = getIntent().getStringExtra("CATEGORY");
                    if (category == null || category.trim().isEmpty()) category = "All";

                    setupRecyclerAndFilter(category, ""); // ADAPTER YAHAN BANEGA
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Firestore failed: " + e.getMessage());
                    Toast.makeText(this, "No internet. Using sample data.", Toast.LENGTH_LONG).show();
                    all.addAll(buildSampleProducts());
                    setupRecyclerAndFilter("All", "");
                });
    }

    // ADAPTER DATA KE BAAD BANEGA
    private void setupRecyclerAndFilter(String category, String query) {
        if (adapter == null) {
            int span = computeSpan();
            GridLayoutManager lm = new GridLayoutManager(this, span);
            recyclerViewProducts.setLayoutManager(lm);
            recyclerViewProducts.setHasFixedSize(true);

            adapter = new ProductAdapter(this, new ArrayList<>(filtered), true);
            adapter.setOnItemClickListener(new ProductAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(Product p) {
                    openDetail(p);
                }

                @Override
                public void onShopNowClick(Product p) {
                    CartManager.getInstance(ProductListActivity.this).addProduct(p);
                    Toast.makeText(ProductListActivity.this, p.getName() + " added to cart", Toast.LENGTH_SHORT).show();
                }
            });
            recyclerViewProducts.setAdapter(adapter);
            Log.d(TAG, "Adapter created with span: " + span);
        }

        applyFilter(query);
        updateCountLabel();
    }

    private void applyFilter(String query) {
        String category = getIntent().getStringExtra("CATEGORY");
        if (category == null || category.trim().isEmpty()) category = "All";

        String nq = query.toLowerCase(Locale.getDefault());
        String normCat = normalize(category);

        filtered.clear();
        for (Product p : all) {
            String pCat = normalize(p.getCategory());

            boolean catMatch = normCat.equalsIgnoreCase("all") || pCat.equalsIgnoreCase(normCat);

            if (!catMatch) continue;

            boolean matches = nq.isEmpty() ||
                    containsIgnoreCase(p.getName(), nq) ||
                    containsIgnoreCase(p.getShortDesc(), nq) ||
                    containsIgnoreCase(p.getLongDesc(), nq);

            if (matches) filtered.add(p);
        }

        if (adapter != null) {
            adapter.updateProducts(filtered);
        }
        updateCountLabel();

        Log.d(TAG, "Filtered: " + filtered.size() + " items for '" + query + "' in '" + category + "'");
    }

    private String normalize(String s) {
        return s == null ? "" : s.replace("'", "").toLowerCase(Locale.getDefault()).trim();
    }

    private boolean containsIgnoreCase(String src, String q) {
        return src != null && src.toLowerCase(Locale.getDefault()).contains(q);
    }

    private void updateCountLabel() {
        if (tvItemCount == null) return;
        int count = filtered.size();
        tvItemCount.setText(count == 0 ? "No items found" : String.format(Locale.getDefault(), "%d Items", count));
    }

    private void openDetail(Product p) {
        if (p == null) return;
        Intent i = new Intent(this, ProductDetailActivity.class);
        i.putExtra("product", p);
        try {
            startActivity(i);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open product", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "openDetail failed", e);
        }
    }

    private int computeSpan() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        float widthDp = dm.widthPixels / dm.density;
        return Math.max(1, (int) (widthDp / 160));
    }

    private List<Product> buildSampleProducts() {
        List<Product> list = new ArrayList<>();
        list.add(new Product("1", "Sample Kurta", "Cotton", 1200, 4.5f, 100,
                "Comfortable cotton kurta", "", 20, "2 days", "Women's"));
        Log.d(TAG, "Using sample data (1 item)");
        return list;
    }

    @Override
    protected void onDestroy() {
        if (debounceTimer != null) {
            debounceTimer.cancel();
            debounceTimer = null;
        }
        super.onDestroy();
    }}