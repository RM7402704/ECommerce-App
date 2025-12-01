package com.example.ecommerceapp;

import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;

import java.util.List;

public class WishlistAdapter extends ProductAdapter {

    public interface OnRemoveListener {
        void onRemove(Product product);
    }

    private final OnRemoveListener removeListener;

    public WishlistAdapter(Context context, List<Product> products, OnRemoveListener listener) {
        super(context, products, false, true); // isGrid=false, isWishlist=true
        this.removeListener = listener;
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        super.onBindViewHolder(holder, position);

        // Add remove click (since ivRemove visible in isWishlist mode)
        Product p = getItem(position);
        if (holder.ivRemove != null && p != null) {
            holder.ivRemove.setOnClickListener(v -> removeListener.onRemove(p));
        }
    }
}