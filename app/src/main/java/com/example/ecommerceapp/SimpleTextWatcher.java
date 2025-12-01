// SimpleTextWatcher.java
package com.example.ecommerceapp;

import android.text.Editable;
import android.text.TextWatcher;

import androidx.annotation.Nullable;

import java.util.function.Consumer;

public class SimpleTextWatcher implements TextWatcher {
    private final Consumer<String> onChanged;
    public SimpleTextWatcher(Consumer<String> onChanged) { this.onChanged = onChanged; }
    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
    @Override public void afterTextChanged(@Nullable Editable s) { onChanged.accept(s == null ? "" : s.toString()); }
}
