package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    private ImageView ivProduct, ivHeart;
    private TextView tvName, tvShort, tvPrice, tvRating, tvReviews,
            tvDesc, tvDelivery, tvDiscount;
    private Button btnAddToCart, btnBuyNow;
    private RecyclerView rvRecommended;

    private long lastClickTsAddToCart = 0L;
    private long lastClickTsBuyNow = 0L;
    private static final long CLICK_DEBOUNCE_MS = 600L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
            return insets;
        });

        initViews();

        // ---------------------------
        // IMPORTANT FIX (SAFE RECEIVING)
        // ---------------------------
        Product p = (Product) getIntent().getSerializableExtra("product");

        if (p == null) {
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        populateUI(p);
        setupHeart(p);
        setupButtons(p);
        setupRecommendedSection();
    }

    private void initViews() {
        ivProduct   = findViewById(R.id.iv_detail_product);
        ivHeart     = findViewById(R.id.iv_heart);
        tvName      = findViewById(R.id.tv_detail_name);
        tvShort     = findViewById(R.id.tv_detail_short);
        tvPrice     = findViewById(R.id.tv_detail_price);
        tvRating    = findViewById(R.id.tv_detail_rating);
        tvReviews   = findViewById(R.id.tv_detail_reviews);
        tvDesc      = findViewById(R.id.tv_detail_desc);
        tvDelivery  = findViewById(R.id.tv_detail_delivery);
        tvDiscount  = findViewById(R.id.tv_detail_discount);
        btnAddToCart= findViewById(R.id.btn_add_to_cart);
        btnBuyNow   = findViewById(R.id.btn_buy_now);
        rvRecommended = findViewById(R.id.rv_recommended);
    }

    private void populateUI(Product p) {
        Glide.with(this)
                .load(p.getImageUrl())
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.warning)
                .into(ivProduct);

        tvName.setText(p.getName());
        tvShort.setText(p.getShortDesc());

        int finalPrice = p.getFinalPrice();
        if (p.getDiscountPercent() > 0) {
            tvPrice.setText(String.format(Locale.ENGLISH,
                    "₹%d  %d%% off", finalPrice, p.getDiscountPercent()));
            tvDiscount.setText(String.format(Locale.ENGLISH,
                    "You save ₹%d", p.getPrice() - finalPrice));
            tvDiscount.setVisibility(View.VISIBLE);
        } else {
            tvPrice.setText("₹" + finalPrice);
            tvDiscount.setVisibility(View.GONE);
        }

        tvRating.setText(String.format(Locale.ENGLISH, "%.1f", p.getRating()));
        tvReviews.setText(String.format(Locale.ENGLISH, "(%d reviews)", p.getReviewCount()));
        tvDesc.setText(p.getLongDesc());
        tvDelivery.setText("Delivery: " + p.getDelivery());
    }

    // -----------------------------------------------------------------
    // Wishlist Heart
    // -----------------------------------------------------------------
    private void setupHeart(Product p) {
        if (ivHeart == null) return;

        boolean inWishlist = WishlistManager.getInstance(this).contains(p);
        ivHeart.setImageResource(
                inWishlist ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline
        );

        ivHeart.setOnClickListener(v -> {
            if (WishlistManager.getInstance(this).contains(p)) {
                WishlistManager.getInstance(this).remove(p);
                ivHeart.setImageResource(R.drawable.ic_heart_outline);
                Toast.makeText(this, "Removed from wishlist", Toast.LENGTH_SHORT).show();
            } else {
                WishlistManager.getInstance(this).add(p);
                ivHeart.setImageResource(R.drawable.ic_heart_filled);
                Toast.makeText(this, "Added to wishlist", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupButtons(Product p) {
        btnAddToCart.setOnClickListener(v -> {
            if (SystemClock.elapsedRealtime() - lastClickTsAddToCart < CLICK_DEBOUNCE_MS) return;
            lastClickTsAddToCart = SystemClock.elapsedRealtime();

            animateTap(v);
            CartManager.getInstance(this).addProduct(p);
            Toast.makeText(this, p.getName() + " added to cart", Toast.LENGTH_SHORT).show();
        });

        btnBuyNow.setOnClickListener(v -> {
            if (SystemClock.elapsedRealtime() - lastClickTsBuyNow < CLICK_DEBOUNCE_MS) return;
            lastClickTsBuyNow = SystemClock.elapsedRealtime();

            animateTap(v);
            CartManager.getInstance(this).addProduct(p);

            if (areDetailsSaved()) {
                goToOrderSummary(p, null);
            } else {
                Intent i = new Intent(this, ShopNowActivity.class);
                i.putExtra("product", p);
                i.putExtra("next_screen", "order_summary");
                startActivity(i);
            }
        });
    }

    private boolean areDetailsSaved() {
        return getSharedPreferences("UserProfilePrefs", MODE_PRIVATE)
                .getBoolean("details_saved", true);
    }

    private void goToOrderSummary(Product product, String size) {
        Intent intent = new Intent(this, OrderSummaryActivity.class);
        intent.putExtra("product", product);
        if (size != null) intent.putExtra("size", size);
        startActivity(intent);
    }

    private void animateTap(View v) {
        v.animate()
                .scaleX(0.97f)
                .scaleY(0.97f)
                .setDuration(80)
                .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(80))
                .start();
    }

    // Recommended Section
    private void setupRecommendedSection() {
        rvRecommended.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        List<Product> recommendedList = new ArrayList<>();
        recommendedList.add(new Product("r1", "Wireless Earbuds", "Crisp sound quality", 1299, 4.5f, 120,
                "High-quality wireless earbuds with long battery life.",
                "https://picsum.photos/400?1", 10, "2–3 days", "Electronics"));
        recommendedList.add(new Product("r2", "Smart Watch", "Track your fitness", 1599, 4.2f, 88,
                "Feature-packed smartwatch with heart rate monitor and step counter.",
                "https://picsum.photos/400?2", 15, "2–4 days", "Electronics"));
        recommendedList.add(new Product("r3", "Bluetooth Speaker", "Powerful sound", 899, 4.6f, 150,
                "Compact speaker with rich bass and long battery life.",
                "https://picsum.photos/400?3", 20, "3–5 days", "Audio"));
        recommendedList.add(new Product("r4", "Gaming Mouse", "Precision clicks", 699, 4.4f, 73,
                "Ergonomic gaming mouse with RGB lights and fast response.",
                "https://picsum.photos/400?4", 5, "1–2 days", "Accessories"));

        RecommendedAdapter adapter = new RecommendedAdapter(this, recommendedList,
                product -> {

                    // ----------------------------------------------------
                    // IMPORTANT FIX
                    // Prevent stacked ProductDetail screens causing
                    // old data to show (HRX issue)
                    // ----------------------------------------------------
                    Intent i = new Intent(ProductDetailActivity.this, ProductDetailActivity.class);
                    i.putExtra("product", product);
                    startActivity(i);
                    finish();   // <-- FIXED (prevents wrong product opening)
                });

        rvRecommended.setAdapter(adapter);
        new LinearSnapHelper().attachToRecyclerView(rvRecommended);
    }
}
