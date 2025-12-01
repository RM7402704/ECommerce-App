package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * ✅ Complete CartActivity - Updated for November 07, 2025
 * Dynamic cart items, live quantity updates, correct totals
 */
public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCartItems;
    private TextView tvCartTotal;
    private Button btnContinueShopping, btnCheckout;
    private ProgressBar progressBar;

    private CartAdapter cartAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        initViews();
        setupRecycler();
        loadCartItems();

        // Continue Shopping Button
        btnContinueShopping.setOnClickListener(v -> {
            startActivity(new Intent(CartActivity.this, HomeActivity.class));
            finish();
        });

        // Checkout Button
        btnCheckout.setOnClickListener(v -> {
            if (CartManager.getInstance(this).getCart().isEmpty()) {
                Toast.makeText(this, "Your cart is empty!", Toast.LENGTH_SHORT).show();
                return;
            }
            // TODO: Navigate to CheckoutActivity
            Toast.makeText(this, "Proceeding to checkout...", Toast.LENGTH_SHORT).show();
            // startActivity(new Intent(CartActivity.this, CheckoutActivity.class));
        });
    }

    private void initViews() {
        rvCartItems = findViewById(R.id.rv_cart_items);
        tvCartTotal = findViewById(R.id.tv_cart_total);
        btnContinueShopping = findViewById(R.id.btn_continue_shopping);
        btnCheckout = findViewById(R.id.btn_checkout);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupRecycler() {
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadCartItems() {
        progressBar.setVisibility(View.VISIBLE);

        List<Product> cartItems = CartManager.getInstance(this).getCart();
        progressBar.setVisibility(View.GONE);

        if (cartItems.isEmpty()) {
            tvCartTotal.setText("Total: ₹0");
            rvCartItems.setVisibility(View.GONE);
        } else {
            rvCartItems.setVisibility(View.VISIBLE);

            cartAdapter = new CartAdapter(cartItems, new CartAdapter.OnCartActionListener() {
                @Override
                public void onRemove(Product product) {
                    CartManager.getInstance(CartActivity.this).removeProduct(product.getId());
                    loadCartItems(); // Reload to refresh UI
                }

                @Override
                public void onQuantityChanged() {
                    updateTotal();
                }
            });
            rvCartItems.setAdapter(cartAdapter);
            updateTotal();
        }
    }

    private void updateTotal() {
        int total = CartManager.getInstance(this).getTotalPrice();
        tvCartTotal.setText("Total: ₹" + total);
    }

    // ===============================
    // ✅ Inner CartAdapter (Updated for Nov 07, 2025)
    // ===============================
    public static class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

        private final List<Product> cartList;
        private final OnCartActionListener listener;
        private final SimpleDateFormat dateFormat =
                new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

        public interface OnCartActionListener {
            void onRemove(Product product);
            void onQuantityChanged();
        }

        public CartAdapter(List<Product> cartList, OnCartActionListener listener) {
            this.cartList = cartList;
            this.listener = listener;
        }

        @NonNull
        @Override
        public CartViewHolder onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
            View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_cart, parent, false);
            return new CartViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
            Product product = cartList.get(position);
            holder.bind(product, listener, dateFormat);
        }

        @Override
        public int getItemCount() {
            return cartList.size();
        }

        // ✅ CartViewHolder - Matches EXACTLY with your item_cart.xml
        static class CartViewHolder extends RecyclerView.ViewHolder {
            private final TextView itemName, itemPrice, itemQty, itemDateAdded, itemDesc;
            private final android.widget.ImageView itemImage;
            private final android.widget.ImageButton btnRemove, btnPlus, btnMinus;

            public CartViewHolder(@NonNull View itemView) {
                super(itemView);
                // Exact IDs from your item_cart.xml
                itemImage = itemView.findViewById(R.id.item_image);
                itemName = itemView.findViewById(R.id.item_name);
                itemPrice = itemView.findViewById(R.id.item_price);
                itemQty = itemView.findViewById(R.id.item_qty);
                itemDateAdded = itemView.findViewById(R.id.item_date_added);
                itemDesc = itemView.findViewById(R.id.item_desc);
                btnRemove = itemView.findViewById(R.id.btn_remove);
                btnPlus = itemView.findViewById(R.id.btn_plus);
                btnMinus = itemView.findViewById(R.id.btn_minus);
            }

            void bind(Product product, OnCartActionListener listener, SimpleDateFormat df) {
                // Bind data
                itemName.setText(product.getName());
                itemDesc.setText(product.getShortDesc());
                itemQty.setText("Qty: " + product.getQuantity());
                itemPrice.setText("₹" + product.getFinalPrice());

                // Date formatting (current date: November 07, 2025)
                long dateAdded = product.getDateAdded();
                if (dateAdded > 0) {
                    itemDateAdded.setText("Added: " + df.format(new Date(dateAdded)));
                } else {
                    // Set current date if no date added (for new items)
                    itemDateAdded.setText("Added: " + df.format(new Date()));
                }

                // Load image with Glide
                Glide.with(itemView.getContext())
                        .load(product.getImageUrl())
                        .placeholder(R.drawable.placeholder_image)
                        .error(R.drawable.warning)
                        .into(itemImage);

                // Remove button
                btnRemove.setOnClickListener(v -> listener.onRemove(product));

                // Quantity controls
                btnPlus.setOnClickListener(v -> {
                    int newQty = product.getQuantity() + 1;
                    product.setQuantity(newQty);
                    CartManager.getInstance(v.getContext()).updateQuantity(product.getId(), newQty);

                    itemQty.setText("Qty: " + newQty);
                    itemPrice.setText("₹" + product.getFinalPrice());
                    listener.onQuantityChanged();
                });

                btnMinus.setOnClickListener(v -> {
                    int currentQty = product.getQuantity();
                    if (currentQty > 1) {
                        int newQty = currentQty - 1;
                        product.setQuantity(newQty);
                        CartManager.getInstance(v.getContext()).updateQuantity(product.getId(), newQty);

                        itemQty.setText("Qty: " + newQty);
                        itemPrice.setText("₹" + product.getFinalPrice());
                        listener.onQuantityChanged();
                    } else {
                        listener.onRemove(product);
                    }
                });
            }
        }
    }
}