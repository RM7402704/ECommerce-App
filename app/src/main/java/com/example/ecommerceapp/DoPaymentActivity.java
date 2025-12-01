package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

public class DoPaymentActivity extends AppCompatActivity {

    private static final String EXTRA_AMOUNT_PAISE = "EXTRA_AMOUNT_PAISE";

    private static final String EXTRA_THANKYOU_AMOUNT_RUPEES = "ORDER_AMOUNT";
    private static final String EXTRA_THANKYOU_AMOUNT_PAISE = "ORDER_AMOUNT_PAISE";
    private static final String EXTRA_THANKYOU_METHOD = "PAYMENT_METHOD";

    private RadioGroup rgPaymentOptions;
    private RadioButton rbCod, rbUpi, rbGpay, rbCard, rbNetbanking;
    private View layoutCardForm;
    private EditText etCardNumber, etExpiry, etCvv, etNameOnCard;
    private Button btnPayNow;
    private TextView tvAmountValue;

    private String selectedMethod = "";
    private int lastCheckedId = -1;
    private boolean isChangingProgrammatically = false;

    private long resolvedAmountPaise = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_do_payment);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupRadioGroupWithToggle();

        // ****** IMPORTANT *******
        resolvedAmountPaise = getIntent().getLongExtra(EXTRA_AMOUNT_PAISE, 0L);

        renderAmountPaise(resolvedAmountPaise);
        setupPayButton();
    }

    private void initViews() {
        rgPaymentOptions = findViewById(R.id.rg_payment_options);

        rbCod = findViewById(R.id.rb_cod);
        rbUpi = findViewById(R.id.rb_upi);
        rbGpay = findViewById(R.id.rb_gpay);
        rbCard = findViewById(R.id.rb_card);
        rbNetbanking = findViewById(R.id.rb_netbanking);

        layoutCardForm = findViewById(R.id.layout_card_form);
        etCardNumber = findViewById(R.id.et_card_number);
        etExpiry = findViewById(R.id.et_expiry);
        etCvv = findViewById(R.id.et_cvv);
        etNameOnCard = findViewById(R.id.et_name_on_card);

        btnPayNow = findViewById(R.id.btn_pay_now);
        tvAmountValue = findViewById(R.id.tv_amount_value);
    }

    private void setupRadioGroupWithToggle() {
        setCheckedWithUpdate(rbCod.getId(), true);

        rgPaymentOptions.setOnCheckedChangeListener((group, checkedId) -> {
            if (isChangingProgrammatically) return;

            if (checkedId == -1) {
                lastCheckedId = -1;
                selectedMethod = "";
                layoutCardForm.setVisibility(View.GONE);
                btnPayNow.setEnabled(false);
                return;
            }

            lastCheckedId = checkedId;
            btnPayNow.setEnabled(true);

            if (checkedId == R.id.rb_card) {
                layoutCardForm.setVisibility(View.VISIBLE);
                selectedMethod = "Credit / Debit Card";
            } else {
                layoutCardForm.setVisibility(View.GONE);
                if (checkedId == R.id.rb_cod) selectedMethod = "Cash on Delivery";
                else if (checkedId == R.id.rb_upi) selectedMethod = "UPI / BHIM";
                else if (checkedId == R.id.rb_gpay) selectedMethod = "Google Pay";
                else if (checkedId == R.id.rb_netbanking) selectedMethod = "Netbanking / Wallets";
            }
        });

        View.OnClickListener toggleListener = v -> {
            RadioButton rb = (RadioButton) v;
            int id = rb.getId();
            if (lastCheckedId == id && rb.isChecked()) {
                setCheckedWithUpdate(-1, false);
            } else {
                setCheckedWithUpdate(id, true);
            }
        };

        rbCod.setOnClickListener(toggleListener);
        rbUpi.setOnClickListener(toggleListener);
        rbGpay.setOnClickListener(toggleListener);
        rbCard.setOnClickListener(toggleListener);
        rbNetbanking.setOnClickListener(toggleListener);
    }

    private void setCheckedWithUpdate(int id, boolean check) {
        isChangingProgrammatically = true;
        try {
            if (id == -1 || !check) {
                rgPaymentOptions.clearCheck();
                lastCheckedId = -1;
                selectedMethod = "";
                layoutCardForm.setVisibility(View.GONE);
                btnPayNow.setEnabled(false);
            } else {
                rgPaymentOptions.check(id);
                lastCheckedId = id;
                btnPayNow.setEnabled(true);

                if (id == R.id.rb_card) {
                    layoutCardForm.setVisibility(View.VISIBLE);
                    selectedMethod = "Credit / Debit Card";
                } else {
                    layoutCardForm.setVisibility(View.GONE);

                    if (id == R.id.rb_cod) selectedMethod = "Cash on Delivery";
                    else if (id == R.id.rb_upi) selectedMethod = "UPI / BHIM";
                    else if (id == R.id.rb_gpay) selectedMethod = "Google Pay";
                    else if (id == R.id.rb_netbanking) selectedMethod = "Netbanking / Wallets";
                }
            }
        } finally {
            isChangingProgrammatically = false;
        }
    }

    private void renderAmountPaise(long paise) {
        if (paise < 0) paise = 0;

        long rupeesPart = paise / 100L;
        long paisePart = paise % 100L;

        NumberFormat nf = NumberFormat.getInstance(new Locale("en", "IN"));
        if (nf instanceof DecimalFormat) ((DecimalFormat) nf).applyPattern("#,##,##0");

        String formatted = nf.format(rupeesPart) + "." + String.format("%02d", paisePart);

        tvAmountValue.setText("₹ " + formatted);
    }

    private void setupPayButton() {
        btnPayNow.setOnClickListener(v -> {
            int selectedId = rgPaymentOptions.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedId == R.id.rb_card && !validateCardDetails()) return;

            long paidPaise = resolvedAmountPaise;
            int paidRupees = (int) (paidPaise / 100L);

            Toast.makeText(this, "Payment Successful via " + selectedMethod, Toast.LENGTH_LONG).show();

            CartManager.getInstance(this).clearCart();

            Intent intent = new Intent(this, ThankYouActivity.class);
            intent.putExtra(EXTRA_THANKYOU_METHOD, selectedMethod);
            intent.putExtra(EXTRA_THANKYOU_AMOUNT_RUPEES, paidRupees);
            intent.putExtra(EXTRA_THANKYOU_AMOUNT_PAISE, paidPaise);
            startActivity(intent);
            finish();
        });
    }

    private boolean validateCardDetails() {
        String card = etCardNumber.getText().toString().trim();
        String expiry = etExpiry.getText().toString().trim();
        String cvv = etCvv.getText().toString().trim();
        String name = etNameOnCard.getText().toString().trim();

        if (card.isEmpty() || card.length() < 13) {
            etCardNumber.setError("Valid card number required");
            return false;
        }
        if (!expiry.matches("(0[1-9]|1[0-2])\\/[0-9]{2}")) {
            etExpiry.setError("MM/YY format");
            return false;
        }
        if (cvv.length() != 3) {
            etCvv.setError("3 digits");
            return false;
        }
        if (name.isEmpty()) {
            etNameOnCard.setError("Name required");
            return false;
        }
        return true;
    }
}
