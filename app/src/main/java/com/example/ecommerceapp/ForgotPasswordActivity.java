package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Forgot Password – sends password reset email via Firebase Auth.
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnSubmit;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        // ---------- Edge-to-edge ----------
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(android.R.id.content),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });

        // ---------- Firebase ----------
        mAuth = FirebaseAuth.getInstance();

        // ---------- Views ----------
        etEmail = findViewById(R.id.editEmail);
        btnSubmit = findViewById(R.id.btnSubmit);

        // ---------- Click ----------
        btnSubmit.setOnClickListener(v -> handleForgotPassword());
    }

    private void handleForgotPassword() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

        // ---- 1. Client-side validation ----
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Please enter your email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        // ---- 2. UI: Show loading ----
        btnSubmit.setEnabled(false);
        btnSubmit.setText("Sending...");

        // ---- 3. Send Firebase Reset Email ----
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(this, new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        // Restore button
                        btnSubmit.setEnabled(true);
                        btnSubmit.setText("Send Reset Link");

                        if (task.isSuccessful()) {
                            // SUCCESS
                            Toast.makeText(
                                    ForgotPasswordActivity.this,
                                    "Password reset link sent to " + email,
                                    Toast.LENGTH_LONG
                            ).show();

                            // Redirect to Login
                            Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                            finish();
                        } else {
                            // FAILURE
                            String error = "Failed to send reset link.";
                            if (task.getException() != null) {
                                error = task.getException().getMessage();
                            }

                            // Common Firebase errors
                            if (error.contains("There is no user record")) {
                                error = "No account found with this email.";
                            } else if (error.contains("network")) {
                                error = "No internet connection.";
                            }

                            Toast.makeText(ForgotPasswordActivity.this, error, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}