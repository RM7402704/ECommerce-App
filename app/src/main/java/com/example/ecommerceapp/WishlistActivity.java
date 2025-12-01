package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class WishlistActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter; // Using your adapter in wishlist mode
    private List<Product> wishlist = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);

        // Smooth animation
        View root = findViewById(R.id.root);
        root.setAlpha(0f);
        root.setTranslationY(120);
        root.animate()
                .alpha(1f)
                .translationY(0)
                .setDuration(450)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        // Edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.rv_wishlist);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new WishlistAdapter(this, wishlist, product -> {
            WishlistManager.getInstance(this).remove(product);
            loadWishlistFromPrefs();
            Toast.makeText(this, "Removed from wishlist", Toast.LENGTH_SHORT).show();
        });

        // Set listener for detail open
        adapter.setOnItemClickListener(new ProductAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Product p) {
                Intent i = new Intent(WishlistActivity.this, ProductDetailActivity.class);
                i.putExtra("product", p);
                startActivity(i);
            }

            @Override
            public void onShopNowClick(Product p) {
                // Ignore in wishlist
            }
        });

        recyclerView.setAdapter(adapter);

        loadWishlistFromPrefs();
        updateEmptyState();
    }

    private void loadWishlistFromPrefs() {
        wishlist.clear();
        wishlist.addAll(WishlistManager.getInstance(this).getAll());
        adapter.updateProducts(wishlist);
    }

    private void updateEmptyState() {
        TextView tvEmpty = findViewById(R.id.tv_empty_wishlist);
        if (wishlist.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText("Your wishlist is empty \n Start adding items you love ♥");
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }
}