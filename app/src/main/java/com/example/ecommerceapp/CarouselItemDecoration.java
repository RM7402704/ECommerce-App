package com.example.ecommerceapp;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class CarouselItemDecoration extends RecyclerView.ItemDecoration {
    private final int space;
    public CarouselItemDecoration(int spacePx) { this.space = spacePx; }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                               @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        int pos = parent.getChildAdapterPosition(view);
        int last = (parent.getAdapter() == null ? 0 : parent.getAdapter().getItemCount() - 1);
        outRect.left = pos == 0 ? space : space / 2;
        outRect.right = pos == last ? space : space / 2;
    }
}
