package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Objects;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvForgotPassword, tvSignUp;
    private ImageButton btnGoogle, btnApple, btnFacebook;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Handle edge insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.scrollRoot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvSignUp = findViewById(R.id.tvSignUp);
        btnGoogle = findViewById(R.id.btnGoogle);
        btnApple = findViewById(R.id.btnApple);
        btnFacebook = findViewById(R.id.btnFacebook);

        // Login Button
        btnLogin.setOnClickListener(v -> handleLogin());

        // Forgot Password
        tvForgotPassword.setOnClickListener(v -> {
            Toast.makeText(this, "Redirecting to Forgot Password", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
        });

        // Sign Up
        tvSignUp.setOnClickListener(v -> {
            Toast.makeText(this, "Redirecting to Registration", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Social Logins
        btnGoogle.setOnClickListener(v ->
                Toast.makeText(this, "Google Login Clicked", Toast.LENGTH_SHORT).show());
        btnApple.setOnClickListener(v ->
                Toast.makeText(this, "Apple Login Clicked", Toast.LENGTH_SHORT).show());
        btnFacebook.setOnClickListener(v ->
                Toast.makeText(this, "Facebook Login Clicked", Toast.LENGTH_SHORT).show());
    }

    private void handleLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        // === VALIDATION ===
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Invalid user Login/ Failed to Login in your Account", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        }

        // === UI: Show loading ===
        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        // === FIREBASE LOGIN ===
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        btnLogin.setEnabled(true);
                        btnLogin.setText("Login");

                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                Toast.makeText(LoginActivity.this,
                                        "Welcome back, " + user.getEmail() + "!",
                                        Toast.LENGTH_LONG).show();

                                // Redirect to Onboarding
                                Intent intent = new Intent(LoginActivity.this, OnboardingChooseProducts.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                                finish();
                            }
                        } else {
                            Toast.makeText(LoginActivity.this,
                                    "Invalid user Login/ Failed to Login in your Account",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}
