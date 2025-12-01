package com.example.ecommerceapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final Context context;
    private final List<Product> products = new ArrayList<>();
    private OnItemClickListener listener;
    private final boolean isGrid;
    private final boolean isWishlist; // NEW: for wishlist mode

    public interface OnItemClickListener {
        void onItemClick(Product p);
        void onShopNowClick(Product p);
    }

    public ProductAdapter(Context context, List<Product> initialProducts, boolean isGrid, boolean isWishlist) {
        this.context = context.getApplicationContext();
        this.isGrid = isGrid;
        this.isWishlist = isWishlist;
        updateProducts(initialProducts);
    }

    // Convenience constructor without isWishlist (default false)
    public ProductAdapter(Context context, List<Product> initialProducts, boolean isGrid) {
        this(context, initialProducts, isGrid, false);
    }

    public void setOnItemClickListener(OnItemClickListener l) {
        this.listener = l;
    }

    public void updateProducts(List<Product> newList) {
        products.clear();
        if (newList != null && !newList.isEmpty()) {
            products.addAll(newList);
        }
        notifyDataSetChanged();
    }

    // NEW: Get item at position
    public Product getItem(int position) {
        if (position < 0 || position >= products.size()) return null;
        return products.get(position);
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = isGrid ? R.layout.item_product_grid : R.layout.item_product_horizontal;
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        if (position < 0 || position >= products.size()) return;

        Product p = products.get(position);
        if (p == null) return;

        // Name & Subtitle
        holder.name.setText(p.getName() != null ? p.getName() : "Unknown");
        holder.subtitle.setText(p.getShortDesc() != null ? p.getShortDesc() : "");

        // Price
        holder.price.setText(String.format(Locale.getDefault(), "₹%,d", p.getFinalPrice()));

        // Rating
        holder.rating.setText(String.format(Locale.getDefault(), "%.1f (%d)",
                p.getRating(), p.getReviewCount()));

        // Image with Glide
        String imageUrl = p.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty() && context != null) {
            Glide.with(context)
                    .load(imageUrl)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.warning)
                    .into(holder.image);
        } else {
            holder.image.setImageResource(R.drawable.placeholder_image);
        }

        // Discount Badge
        int discount = p.getDiscountPercent();
        if (holder.discountBadge != null) {
            if (discount > 0) {
                holder.discountBadge.setText(discount + "% OFF");
                holder.discountBadge.setVisibility(View.VISIBLE);
            } else {
                holder.discountBadge.setVisibility(View.GONE);
            }
        }

        // Shop Now Button (only in list mode)
        if (holder.shopNow != null) {
            if (!isGrid) {
                holder.shopNow.setVisibility(View.VISIBLE);
                holder.shopNow.setOnClickListener(v -> {
                    if (listener != null) listener.onShopNowClick(p);
                });
            } else {
                holder.shopNow.setVisibility(View.GONE);
                holder.shopNow.setOnClickListener(null);
            }
        }

        // NEW: Remove button (only if isWishlist)
        if (holder.ivRemove != null) {
            holder.ivRemove.setVisibility(isWishlist ? View.VISIBLE : View.GONE);
            // Click will be handled in WishlistAdapter
        }

        // Item Click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(p);
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    @Override
    public void onDetachedFromRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onDetachedFromRecyclerView(recyclerView);
        Glide.with(context).clear(recyclerView);
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView image, ivRemove; // NEW: ivRemove
        TextView name, subtitle, price, rating, discountBadge, shopNow;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.img_product);
            name = itemView.findViewById(R.id.tv_name);
            subtitle = itemView.findViewById(R.id.tv_subtitle);
            price = itemView.findViewById(R.id.tv_price);
            rating = itemView.findViewById(R.id.tv_rating);
            discountBadge = itemView.findViewById(R.id.tv_discount);
            shopNow = itemView.findViewById(R.id.btn_shop_now);
            ivRemove = itemView.findViewById(R.id.iv_remove); // NEW
        }
    }
}