package com.example.ecommerceapp;

import android.content.res.Resources;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.recycler_products);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        loadProducts();

        // FIXED: Add 'true' for Grid layout
        adapter = new ProductAdapter(this, productList, true);
        recyclerView.setAdapter(adapter);
    }

    private void loadProducts() {
        productList = new ArrayList<>();

        // FIXED: Convert R.drawable.demo1221 (int) to String URL
        String kurtaImageUrl = "android.resource://" + getPackageName() + "/" + R.drawable.demo1221;

        productList.add(new Product(
                "1", "Womens Trending Dress", "Men’s Running Shoes",
                5999, 4.5f, 230, "Lightweight and comfortable wear for womens.",
                kurtaImageUrl, 20, "2 Days", "Women's"
        ));

        // FIXED: Convert R.drawable.whiteshoes1234 to String
        String shoesImageUrl = "android.resource://" + getPackageName() + "/" + R.drawable.whiteshoes1234;

        productList.add(new Product(
                "2", "Adidas Ultraboost", "High Performance Sneakers",
                8999, 4.8f, 480, "Ultimate cushioning and responsiveness for long runs.",
                shoesImageUrl, 15, "3 Days", "Men's"
        ));

        // FIXED: Convert R.drawable.nikesneakers to String
        String nikeImageUrl = "android.resource://" + getPackageName() + "/" + R.drawable.nikesneakers;

        productList.add(new Product(
                "3", "Puma Smash V2", "Classic Casual Sneakers",
                3499, 4.2f, 150, "Simple, clean design for everyday comfort.",
                nikeImageUrl, 10, "1 Day", "Men's"
        ));
    }
}