package com.example.ecommerceapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.VH> {

    private final Context ctx;
    private final List<Product> items = new ArrayList<>();

    public SearchAdapter(Context ctx) {
        this.ctx = ctx;
    }

    public void setItems(List<Product> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    public void addItems(List<Product> list) {
        int start = items.size();
        items.addAll(list);
        notifyItemRangeInserted(start, list.size());
    }

    public Product getItem(int pos) {
        return items.get(pos);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_search_result, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Product p = items.get(position);
        holder.tvName.setText(p.getName());
        holder.tvPrice.setText("₹" + p.getFinalPrice());
        String meta = String.format("%.1f ★ • %s", p.getRating(), p.getCategory() == null ? "-" : p.getCategory());
        holder.tvMeta.setText(meta);

        Glide.with(ctx)
                .load(p.getImageUrl())
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.warning)
                .into(holder.ivImage);

        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(ctx, ProductDetailActivity.class);
            i.putExtra("product", p);
            ctx.startActivity(i);
        });

        holder.ivFav.setOnClickListener(v -> {
            // quick UI feedback only; you may integrate WishlistManager
            holder.ivFav.setImageResource(R.drawable.ic_heart_filled);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivImage, ivFav;
        TextView tvName, tvPrice, tvMeta;

        VH(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_item_image);
            ivFav = itemView.findViewById(R.id.iv_item_fav);
            tvName = itemView.findViewById(R.id.tv_item_name);
            tvPrice = itemView.findViewById(R.id.tv_item_price);
            tvMeta = itemView.findViewById(R.id.tv_item_meta);
        }
    }
}
