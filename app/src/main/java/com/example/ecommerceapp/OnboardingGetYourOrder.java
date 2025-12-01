package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class OnboardingGetYourOrder extends AppCompatActivity {

    private TextView btnSkip, btnPrev, btnGetStarted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding_get_your_order);

        // Initialize buttons
        btnSkip = findViewById(R.id.btnSkip);
        btnPrev = findViewById(R.id.btnPrev);
        btnGetStarted = findViewById(R.id.btnGetStarted);

        // Handle clicks safely
        btnGetStarted.setOnClickListener(v -> {
            Log.d("OnboardingGetYourOrder", "Get Started clicked");
            goHome();
        });
        btnSkip.setOnClickListener(v -> {
            Log.d("OnboardingGetYourOrder", "Skip clicked");
            goHome();
        });
        btnPrev.setOnClickListener(v -> {
            Log.d("OnboardingGetYourOrder", "Previous clicked");
            finish();
        });
    }

    private void goHome() {
        // Apply fade out animation to the current activity
        View rootView = findViewById(android.R.id.content);
        Animation fadeOut = AnimationUtils.loadAnimation(this, R.anim.fade_out);
        fadeOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {}

            @Override
            public void onAnimationEnd(Animation animation) {
                // Start HomeActivity after fade out
                Intent intent = new Intent(OnboardingGetYourOrder.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                overridePendingTransition(0, 0); // Disable default transition
                finish();
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });
        rootView.startAnimation(fadeOut);
    }
}