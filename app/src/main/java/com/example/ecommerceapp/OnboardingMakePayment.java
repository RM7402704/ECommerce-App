package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.activity.EdgeToEdge;

public class OnboardingMakePayment extends AppCompatActivity {

    private static final String TAG = "OnboardingMakePayment";
    private TextView btnNext;
    private TextView btnSkip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_onboarding_make_payment);

        // keep edge-to-edge padding handling (optional, copied from your original)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // find views
        btnNext = findViewById(R.id.btnNext);
        btnSkip = findViewById(R.id.btnSkip);

        // defensive check to avoid NullPointerException and help debugging
        if (btnNext == null || btnSkip == null) {
            String msg = "Required view not found in layout (btnNext or btnSkip). Check your XML ids and layout resource name.";
            Log.e(TAG, msg);
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            return;
        }

        // 1) Next -> move to next onboarding screen
        btnNext.setOnClickListener(v -> {
            Intent intent = new Intent(OnboardingMakePayment.this, OnboardingGetYourOrder.class);
            startActivity(intent);
        });

        // 2) Skip -> move to MainActivity and clear back stack
        btnSkip.setOnClickListener(v -> {
            Intent intent = new Intent(OnboardingMakePayment.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
