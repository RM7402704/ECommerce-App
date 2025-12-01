package com.example.ecommerceapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * CartManager — Singleton to manage cart state, quantity, and persistence.
 * Compatible with Firebase or dynamic data loading.
 * Uses SharedPreferences for local persistence.
 */
public class CartManager {

    private static CartManager INSTANCE;
    private static final String PREF_NAME = "CartPrefs";
    private static final String KEY_CART = "cart_data";

    private final List<Product> cart = new ArrayList<>();
    private final SharedPreferences sp;

    private CartManager(Context context) {
        sp = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        loadFromPrefs();
    }

    public static synchronized CartManager getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = new CartManager(context);
        }
        return INSTANCE;
    }

    // ==========================================================
    //                      PUBLIC API
    // ==========================================================

    /** Add a product (increment if it already exists) */
    public synchronized void addProduct(Product product) {
        if (product == null || TextUtils.isEmpty(product.getId())) return;

        for (Product existing : cart) {
            if (existing.getId().equals(product.getId())) {
                existing.setQuantity(existing.getQuantity() + 1);
                saveToPrefs();
                return;
            }
        }

        product.setQuantity(1);
        product.setDateAdded(System.currentTimeMillis());
        cart.add(product);
        saveToPrefs();
    }

    /** Update product details (for quantity changes or replacements) */
    public synchronized void updateProduct(Product updatedProduct) {
        if (updatedProduct == null || TextUtils.isEmpty(updatedProduct.getId())) return;

        for (int i = 0; i < cart.size(); i++) {
            Product existing = cart.get(i);
            if (existing.getId().equals(updatedProduct.getId())) {
                cart.set(i, updatedProduct);
                saveToPrefs();
                return;
            }
        }

        // If product not in cart, add it
        addProduct(updatedProduct);
    }

    /** Update quantity directly */
    public synchronized void updateQuantity(String productId, int newQty) {
        if (TextUtils.isEmpty(productId)) return;

        Iterator<Product> iterator = cart.iterator();
        while (iterator.hasNext()) {
            Product p = iterator.next();
            if (productId.equals(p.getId())) {
                if (newQty <= 0) {
                    iterator.remove();
                } else {
                    p.setQuantity(newQty);
                }
                saveToPrefs();
                return;
            }
        }
    }

    /** Remove a product completely */
    public synchronized void removeProduct(String productId) {
        if (TextUtils.isEmpty(productId)) return;

        Iterator<Product> iterator = cart.iterator();
        while (iterator.hasNext()) {
            Product p = iterator.next();
            if (productId.equals(p.getId())) {
                iterator.remove();
                break;
            }
        }
        saveToPrefs();
    }

    /** Return safe copy of the cart list */
    public synchronized List<Product> getCart() {
        return new ArrayList<>(cart);
    }

    /** Get total number of unique items */
    public synchronized int getCartSize() {
        return cart.size();
    }

    /** Calculate total cost of cart */
    public synchronized int getTotalPrice() {
        int total = 0;
        for (Product p : cart) {
            total += p.getFinalPrice() * Math.max(p.getQuantity(), 1);
        }
        return total;
    }

    /** Clear cart */
    public synchronized void clearCart() {
        cart.clear();
        sp.edit().remove(KEY_CART).apply();
    }

    // ==========================================================
    //                   SAVE / LOAD LOGIC
    // ==========================================================

    private synchronized void saveToPrefs() {
        StringBuilder sb = new StringBuilder();
        for (Product p : cart) {
            sb.append(escape(p.getId())).append('|')
                    .append(escape(p.getName())).append('|')
                    .append(escape(p.getShortDesc())).append('|')
                    .append(p.getPrice()).append('|')
                    .append(p.getRating()).append('|')
                    .append(p.getReviewCount()).append('|')
                    .append(escape(p.getLongDesc())).append('|')
                    .append(escape(p.getImageUrl())).append('|')
                    .append(p.getDiscountPercent()).append('|')
                    .append(escape(p.getDelivery())).append('|')
                    .append(escape(p.getCategory())).append('|')
                    .append(p.getQuantity()).append('|')
                    .append(p.getDateAdded())
                    .append('\n');
        }
        sp.edit().putString(KEY_CART, sb.toString()).apply();
    }

    private synchronized void loadFromPrefs() {
        String raw = sp.getString(KEY_CART, "");
        cart.clear();

        if (TextUtils.isEmpty(raw)) return;

        String[] lines = raw.split("\n");
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;

            Product p = parseLine(line);
            if (p != null) cart.add(p);
        }
    }

    // ==========================================================
    //                   PARSE / ENCODE HELPERS
    // ==========================================================

    private String escape(String s) {
        return s == null ? "" : s.replace("|", "\\|").replace("\n", "\\n");
    }

    private String unescape(String s) {
        return s == null ? "" : s.replace("\\|", "|").replace("\\n", "\n");
    }

    private Product parseLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 13) return null;

        try {
            int i = 0;
            String id = unescape(parts[i++]);
            String name = unescape(parts[i++]);
            String shortDesc = unescape(parts[i++]);
            int price = safeInt(parts[i++]);
            float rating = safeFloat(parts[i++]);
            int reviews = safeInt(parts[i++]);
            String longDesc = unescape(parts[i++]);
            String imageUrl = unescape(parts[i++]);
            int discount = safeInt(parts[i++]);
            String delivery = unescape(parts[i++]);
            String category = unescape(parts[i++]);
            int quantity = safeInt(parts[i++]);
            long dateAdded = safeLong(parts[i++]);

            Product p = new Product(id, name, shortDesc, price, rating, reviews,
                    longDesc, imageUrl, discount, delivery, category);
            p.setQuantity(Math.max(quantity, 1));
            p.setDateAdded(dateAdded);

            return p;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private int safeInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return 0;
        }
    }

    private long safeLong(String s) {
        try {
            return Long.parseLong(s);
        } catch (Exception e) {
            return 0L;
        }
    }

    private float safeFloat(String s) {
        try {
            return Float.parseFloat(s);
        } catch (Exception e) {
            return 0f;
        }
    }
}
