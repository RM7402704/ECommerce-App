package com.example.ecommerceapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.regex.Pattern;

public class ShopNowActivity extends AppCompatActivity {

    private ImageView profileImage, btnEditProfile;
    private EditText etEmail, etPassword, etPincode, etAddress, etCity, etState, etCountry,
            etAccountNumber, etAccountHolder, etIfsc;
    private TextView tvChangePassword;
    private Button btnAddAddress, btnChangeAddress, btnDeleteAddress, btnSave;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "UserProfilePrefs";

    private Product incomingProduct = null;
    private String nextScreenHint = null;

    /* ---------- Validation Patterns ---------- */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    );
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$"
    );
    private static final Pattern PINCODE_PATTERN = Pattern.compile(
            "^\\d{6}$"
    );
    private static final Pattern IFSC_PATTERN = Pattern.compile(
            "^[A-Z]{4}0[A-Z0-9]{6}$"
    );
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile(
            "^\\d{9,18}$"
    );
    private static final Pattern NAME_PATTERN = Pattern.compile(
            "^[A-Za-z '.-]{2,50}$"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_shop_now);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // Read incoming extras (product + next_screen) — try Serializable then Parcelable
        try { incomingProduct = (Product) getIntent().getSerializableExtra("product"); } catch (Exception ignored) {}
        if (incomingProduct == null) {
            try { incomingProduct = getIntent().getParcelableExtra("product"); } catch (Exception ignored) {}
        }
        nextScreenHint = getIntent().getStringExtra("next_screen");

        // If details already saved, redirect according to nextScreenHint (fixes the bug)
        if (areDetailsSaved()) {
            if ("order_summary".equalsIgnoreCase(nextScreenHint) && incomingProduct != null) {
                // send product along to OrderSummaryActivity
                Intent i = new Intent(this, OrderSummaryActivity.class);
                i.putExtra("product", incomingProduct);
                startActivity(i);
                finish();
                return;
            } else {
                // default: continue to DoPaymentActivity
                navigateToDoPayment();
                return;
            }
        }

        initializeViews();
        loadSavedData();
        setupClickListeners();
    }

    private void initializeViews() {
        profileImage      = findViewById(R.id.profile_image);
        btnEditProfile    = findViewById(R.id.btn_edit_profile);
        etEmail           = findViewById(R.id.et_email);
        etPassword        = findViewById(R.id.et_password);
        tvChangePassword  = findViewById(R.id.tv_change_password);
        etPincode         = findViewById(R.id.et_pincode);
        etAddress         = findViewById(R.id.et_address);
        etCity            = findViewById(R.id.et_city);
        etState           = findViewById(R.id.et_state);
        etCountry         = findViewById(R.id.et_country);
        etAccountNumber   = findViewById(R.id.et_account_number);
        etAccountHolder   = findViewById(R.id.et_account_holder);
        etIfsc            = findViewById(R.id.et_ifsc);
        btnAddAddress     = findViewById(R.id.btn_add_address);
        btnChangeAddress  = findViewById(R.id.btn_change_address);
        btnDeleteAddress  = findViewById(R.id.btn_delete_address);
        btnSave           = findViewById(R.id.btn_save);
    }

    private void loadSavedData() {
        etEmail.setText(sharedPreferences.getString("email", ""));
        etPassword.setText(sharedPreferences.getString("password", ""));
        etPincode.setText(sharedPreferences.getString("pincode", ""));
        etAddress.setText(sharedPreferences.getString("address", ""));
        etCity.setText(sharedPreferences.getString("city", ""));
        etState.setText(sharedPreferences.getString("state", ""));
        etCountry.setText(sharedPreferences.getString("country", ""));
        etAccountNumber.setText(sharedPreferences.getString("account_number", ""));
        etAccountHolder.setText(sharedPreferences.getString("account_holder", ""));
        etIfsc.setText(sharedPreferences.getString("ifsc", ""));
    }

    private void setupClickListeners() {
        btnEditProfile.setOnClickListener(v -> Toast.makeText(this, "Edit Profile Image", Toast.LENGTH_SHORT).show());
        tvChangePassword.setOnClickListener(v -> Toast.makeText(this, "Change Password", Toast.LENGTH_SHORT).show());
        btnAddAddress.setOnClickListener(v -> Toast.makeText(this, "Add Address", Toast.LENGTH_SHORT).show());
        btnChangeAddress.setOnClickListener(v -> Toast.makeText(this, "Change Address", Toast.LENGTH_SHORT).show());
        btnDeleteAddress.setOnClickListener(v -> Toast.makeText(this, "Delete Address", Toast.LENGTH_SHORT).show());

        btnSave.setOnClickListener(v -> {
            if (validateAllFields()) {
                saveDetails();
                Toast.makeText(this, "Details Saved!", Toast.LENGTH_SHORT).show();

                // After saving, route according to nextScreenHint
                if ("order_summary".equalsIgnoreCase(nextScreenHint) && incomingProduct != null) {
                    Intent i = new Intent(ShopNowActivity.this, OrderSummaryActivity.class);
                    i.putExtra("product", incomingProduct);
                    startActivity(i);
                    finish();
                } else {
                    navigateToDoPayment();
                }
            } else {
                showValidationErrors();
            }
        });
    }

    // =================== ALL VALIDATION METHODS (unchanged) ===================
    private boolean validateEmail() {
        String v = etEmail.getText().toString().trim();
        if (TextUtils.isEmpty(v)) { etEmail.setError("Email required"); return false; }
        if (!EMAIL_PATTERN.matcher(v).matches()) { etEmail.setError("Invalid email"); return false; }
        etEmail.setError(null); return true;
    }

    private boolean validatePassword() {
        String v = etPassword.getText().toString().trim();
        if (TextUtils.isEmpty(v)) { etPassword.setError("Password required"); return false; }
        if (!PASSWORD_PATTERN.matcher(v).matches()) { etPassword.setError("8+ chars: upper, lower, digit, special"); return false; }
        etPassword.setError(null); return true;
    }

    private boolean validatePincode() {
        String v = etPincode.getText().toString().trim();
        if (TextUtils.isEmpty(v)) { etPincode.setError("Pincode required"); return false; }
        if (!PINCODE_PATTERN.matcher(v).matches()) { etPincode.setError("6 digits only"); return false; }
        etPincode.setError(null); return true;
    }

    private boolean validateAddress() {
        String v = etAddress.getText().toString().trim();
        if (TextUtils.isEmpty(v)) { etAddress.setError("Address required"); return false; }
        etAddress.setError(null); return true;
    }

    private boolean validateCity() {
        String v = etCity.getText().toString().trim();
        if (TextUtils.isEmpty(v)) { etCity.setError("City required"); return false; }
        etCity.setError(null); return true;
    }

    private boolean validateState() {
        String v = etState.getText().toString().trim();
        if (TextUtils.isEmpty(v)) { etState.setError("State required"); return false; }
        etState.setError(null); return true;
    }

    private boolean validateCountry() {
        String v = etCountry.getText().toString().trim();
        if (TextUtils.isEmpty(v)) { etCountry.setError("Country required"); return false; }
        etCountry.setError(null); return true;
    }

    private boolean validateAccountNumber() {
        String v = etAccountNumber.getText().toString().trim();
        if (TextUtils.isEmpty(v)) { etAccountNumber.setError("Account number required"); return false; }
        if (!ACCOUNT_NUMBER_PATTERN.matcher(v).matches()) { etAccountNumber.setError("9-18 digits"); return false; }
        etAccountNumber.setError(null); return true;
    }

    private boolean validateAccountHolder() {
        String v = etAccountHolder.getText().toString().trim();
        if (TextUtils.isEmpty(v)) { etAccountHolder.setError("Holder name required"); return false; }
        if (!NAME_PATTERN.matcher(v).matches()) { etAccountHolder.setError("2-50 letters, space, ', -, ."); return false; }
        etAccountHolder.setError(null); return true;
    }

    private boolean validateIfsc() {
        String v = etIfsc.getText().toString().trim();
        if (TextUtils.isEmpty(v)) { etIfsc.setError("IFSC required"); return false; }
        if (!IFSC_PATTERN.matcher(v).matches()) { etIfsc.setError("e.g. ABCD0123456"); return false; }
        etIfsc.setError(null); return true;
    }

    // =================== COMBINED VALIDATION ===================
    private boolean validateAllFields() {
        return validateEmail() && validatePassword() &&
                validatePincode() && validateAddress() && validateCity() &&
                validateState() && validateCountry() &&
                validateAccountNumber() && validateAccountHolder() && validateIfsc();
    }

    private void showValidationErrors() {
        validateEmail(); validatePassword(); validatePincode(); validateAddress();
        validateCity(); validateState(); validateCountry(); validateAccountNumber();
        validateAccountHolder(); validateIfsc();
        Toast.makeText(this, "Please correct the errors in the form", Toast.LENGTH_SHORT).show();
    }

    // =================== SAVE & NAVIGATION ===================
    private void saveDetails() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("email", etEmail.getText().toString().trim());
        editor.putString("password", etPassword.getText().toString().trim());
        editor.putString("pincode", etPincode.getText().toString().trim());
        editor.putString("address", etAddress.getText().toString().trim());
        editor.putString("city", etCity.getText().toString().trim());
        editor.putString("state", etState.getText().toString().trim());
        editor.putString("country", etCountry.getText().toString().trim());
        editor.putString("account_number", etAccountNumber.getText().toString().trim());
        editor.putString("account_holder", etAccountHolder.getText().toString().trim());
        editor.putString("ifsc", etIfsc.getText().toString().trim());
        editor.putBoolean("details_saved", true);
        editor.apply();
    }

    private boolean areDetailsSaved() {
        return sharedPreferences.getBoolean("details_saved", false);
    }

    private void navigateToDoPayment() {
        startActivity(new Intent(this, DoPaymentActivity.class));
        finish();
    }
}
