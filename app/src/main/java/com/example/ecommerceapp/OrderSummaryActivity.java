package com.example.ecommerceapp;

import android.annotation.SuppressLint;
import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.Locale;

public class OrderSummaryActivity extends AppCompatActivity {

    private static final String TAG = "OrderSummaryActivity";

    public static final String EXTRA_AMOUNT_PAISE = "EXTRA_AMOUNT_PAISE";

    private Product product;
    private String size;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_summary);

        // Try to read Product in a robust way
        try {
            product = getIntent().getParcelableExtra("product");
        } catch (Exception e) {
            Log.w(TAG, "Parcelable read failed: " + e.getMessage());
            product = null;
        }

        if (product == null) {
            // Try Serializable
            try {
                Object ser = getIntent().getSerializableExtra("product");
                if (ser instanceof Product) product = (Product) ser;
            } catch (Exception e) {
                Log.w(TAG, "Serializable read failed: " + e.getMessage());
            }
        }

        size = getIntent().getStringExtra("size");

        if (product == null) {
            Toast.makeText(this, "Product data missing", Toast.LENGTH_LONG).show();
            Button btn = findViewById(R.id.btn_continue);
            if (btn != null) btn.setEnabled(false);
            return;
        }

        // Load UI
        ImageView iv = findViewById(R.id.iv_summary_product);
        Glide.with(this)
                .load(product.getImageUrl())
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.warning)
                .into(iv);

        ((TextView) findViewById(R.id.tv_summary_name)).setText(product.getName());
        ((TextView) findViewById(R.id.tv_summary_price)).setText("₹" + product.getFinalPrice());
        ((TextView) findViewById(R.id.tv_summary_size)).setText("Size: " + (size != null ? size : "M"));
        ((TextView) findViewById(R.id.tv_summary_delivery)).setText("Estimated Delivery: " + product.getDelivery());
        ((TextView) findViewById(R.id.tv_summary_total))
                .setText(String.format(Locale.ENGLISH, "Total Amount: ₹%d", product.getFinalPrice()));

        Button btnContinue = findViewById(R.id.btn_continue);
        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(OrderSummaryActivity.this, DoPaymentActivity.class);

            intent.putExtra("product", product);
            intent.putExtra("size", size);

            // ****** MOST IMPORTANT FIX ******
            intent.putExtra(EXTRA_AMOUNT_PAISE, product.getFinalPrice() * 100L);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                ActivityOptions opts = ActivityOptions.makeScaleUpAnimation(
                        v, v.getWidth() / 2, v.getHeight() / 2, 0, 0);
                startActivity(intent, opts.toBundle());
            } else {
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });
    }
}
