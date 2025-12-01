package com.example.ecommerceapp;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class WishlistManager {
    private static final String PREF_NAME = "wishlist_prefs";
    private static final String KEY_WISHLIST = "wishlist_json";

    private static WishlistManager instance;
    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    private WishlistManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized WishlistManager getInstance(Context context) {
        if (instance == null) {
            instance = new WishlistManager(context);
        }
        return instance;
    }

    public void add(Product p) {
        List<Product> list = getAll();
        if (!list.contains(p)) {
            list.add(p);
            save(list);
        }
    }

    public void remove(Product p) {
        List<Product> list = getAll();
        list.remove(p);
        save(list);
    }

    public List<Product> getAll() {
        String json = prefs.getString(KEY_WISHLIST, null);
        if (json == null) return new ArrayList<>();

        Type type = new TypeToken<List<Product>>(){}.getType();
        return gson.fromJson(json, type);
    }

    public boolean contains(Product p) {
        return getAll().contains(p);
    }

    private void save(List<Product> list) {
        String json = gson.toJson(list);
        prefs.edit().putString(KEY_WISHLIST, json).apply();
    }
}