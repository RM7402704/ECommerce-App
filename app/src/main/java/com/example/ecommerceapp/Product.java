package com.example.ecommerceapp;

import androidx.annotation.Keep;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

import java.io.Serializable;
import java.util.Objects;

/**
 * Product model — compatible with Firebase Firestore & Serializable for Intents.
 * Includes dynamic cart-related fields: quantity & dateAdded.
 */
@Keep
@IgnoreExtraProperties
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    // =========================
    // Firestore fields
    // =========================
    private String id;
    private String name;
    private String shortDesc;
    private int price;
    private float rating;
    private int reviewCount;
    private String longDesc;
    private String imageUrl;
    private int discountPercent;
    private String delivery;
    private String category;

    // =========================
    // Local (cart) fields
    // =========================
    private int quantity = 1;
    private long dateAdded = 0L; // Epoch millis for when added to cart

    // =========================
    // Constructors
    // =========================

    // Empty constructor required by Firestore
    public Product() {
        this.id = "";
    }

    // Full constructor
    public Product(String id, String name, String shortDesc, int price, float rating, int reviewCount,
                   String longDesc, String imageUrl, int discountPercent, String delivery, String category) {
        this.id = id;
        this.name = name;
        this.shortDesc = shortDesc;
        this.price = price;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.longDesc = longDesc;
        this.imageUrl = imageUrl;
        this.discountPercent = discountPercent;
        this.delivery = delivery;
        this.category = category;
    }

    // ✅ Added lightweight constructor for local or recommended items
    public Product(String name, int price, String imageUrl) {
        this.id = String.valueOf(System.currentTimeMillis());
        this.name = name;
        this.shortDesc = "";
        this.price = price;
        this.rating = 4.5f;
        this.reviewCount = 0;
        this.longDesc = "";
        this.imageUrl = imageUrl;
        this.discountPercent = 0;
        this.delivery = "2–3 days";
        this.category = "General";
    }

    // =========================
    // Getters & Setters
    // =========================
    public String getId() { return id; }
    public String getName() { return name; }
    public String getShortDesc() { return shortDesc; }
    public int getPrice() { return price; }

    @PropertyName("rating")
    public float getRating() { return rating; }

    public int getReviewCount() { return reviewCount; }
    public String getLongDesc() { return longDesc; }
    public String getImageUrl() { return imageUrl; }
    public int getDiscountPercent() { return discountPercent; }
    public String getDelivery() { return delivery; }
    public String getCategory() { return category; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setShortDesc(String shortDesc) { this.shortDesc = shortDesc; }
    public void setPrice(int price) { this.price = price; }

    @PropertyName("rating")
    public void setRating(float rating) { this.rating = rating; }

    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
    public void setLongDesc(String longDesc) { this.longDesc = longDesc; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setDiscountPercent(int discountPercent) { this.discountPercent = discountPercent; }
    public void setDelivery(String delivery) { this.delivery = delivery; }
    public void setCategory(String category) { this.category = category; }

    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(1, quantity);
    }

    public long getDateAdded() { return dateAdded; }

    public void setDateAdded(long dateAdded) {
        this.dateAdded = dateAdded;
    }

    // =========================
    // Helper / Derived Methods
    // =========================
    public int getDiscountedUnitPrice() {
        if (discountPercent <= 0) return price;
        return Math.round(price * (100 - discountPercent) / 100.0f);
    }

    public int getFinalPrice() {
        return getDiscountedUnitPrice() * Math.max(1, quantity);
    }

    public String getFormattedPrice() {
        return "₹" + getFinalPrice();
    }

    public String getDiscountLabel() {
        if (discountPercent <= 0) return "";
        return discountPercent + "% OFF";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Product)) return false;
        Product other = (Product) obj;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", discountPercent=" + discountPercent +
                ", quantity=" + quantity +
                ", dateAdded=" + dateAdded +
                '}';
    }
}
