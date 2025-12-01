package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Splash extends AppCompatActivity {

    private static final int SPLASH_DELAY = 3000; // 3 seconds
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        new Handler().postDelayed(() -> {
            FirebaseUser currentUser = mAuth.getCurrentUser();

            if (currentUser != null) {
                // ✅ User already logged in → Go to Home screen
                Intent intent = new Intent(Splash.this, HomeActivity.class);
                startActivity(intent);
            } else {
                // ❌ User not logged in → Go to Get Started / Login screen
                Intent intent = new Intent(Splash.this, GetStartedActivity.class);
                startActivity(intent);
            }

            finish(); // close splash activity

        }, SPLASH_DELAY);
    }
}
