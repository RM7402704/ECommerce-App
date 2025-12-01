package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class OnboardingChooseProducts extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_onboarding_choose_products);

        // Optional: keep your edge-to-edge padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView btnSkip = findViewById(R.id.btnSkip);
        TextView btnNext = findViewById(R.id.btnNext);

        // Skip -> go straight to Home (MainActivity) and clear back stack
        btnSkip.setOnClickListener(v -> {
            Intent i = new Intent(OnboardingChooseProducts.this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        // Next -> go to the next onboarding screen
        btnNext.setOnClickListener(v -> {
            Intent i = new Intent(OnboardingChooseProducts.this,OnboardingMakePayment.class);
            startActivity(i);
        });
    }
}
