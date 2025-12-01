package com.example.ecommerceapp;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.speech.RecognizerIntent;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private TextView timerText;
    private CountDownTimer countDownTimer;
    private RecyclerView rvTrending;
    private ProductAdapter trendingAdapter;
    private List<Product> fullProducts;

    // ---------- Promo carousel structures ----------
    private static final int REQ_VOICE = 2001;

    private static class PromoSlide {
        final String headline;
        final String sub;
        final int imageRes;
        PromoSlide(String h, String s, int r) { headline = h; sub = s; imageRes = r; }
    }

    private List<PromoSlide> promoSlides;
    private int currentSlide = 0;

    private LinearLayout promoCard;
    private TextView tvHeadline;
    private TextView tvSub;
    private ImageView promoImage;
    private List<View> dots = new ArrayList<>();

    // ---------- Debounce for bottom-nav taps ----------
    private long lastNavClickAt = 0L;
    private void startActivitySafelyDebounced(Class<?> cls) {
        long now = System.currentTimeMillis();
        if (now - lastNavClickAt < 500) return;
        lastNavClickAt = now;
        startActivitySafely(cls);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        View root = findViewById(R.id.main);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return insets;
            });
        }

        // TOP BAR
        click(R.id.menuIcon, v -> showCategoryMenu(v));
        click(R.id.logoImage, v -> showToast("Already on Home"));
        click(R.id.bellIcon, v -> showToast("Notifications Coming Soon!"));
        click(R.id.searchContainer, v -> startActivitySafely(SearchActivity.class));

        // Stories
        findViewById(R.id.storiesRow).post(() -> {
            setupStories();
            enableSmoothStoriesScroll();
        });

        // Sort/Filter, countdown, view-all
        click(R.id.pillSort, this::showSortMenu);
        click(R.id.pillFilter, this::showFilterMenu);

        timerText = findViewById(R.id.timerText);
        startDealCountdown(22, 59, 20);

        click(R.id.btnViewAllDeals, v -> openAllProducts());
        click(R.id.btnViewAllNew, v -> openAllProducts());
        click(R.id.btnViewAllTrending, v -> openAllProducts());

        // Hard-coded cards
        click(R.id.cardKurta, v -> openProductDetail(createProduct(
                "3", "Women Printed Kurta", "Printed Kurta for Women", 1150, 4.3f, 617,
                "Comfortable printed kurta for casual wear.", getDrawableUrl(R.drawable.kurta), 20, "2-3 days", "Women's")));

        click(R.id.cardShoes, v -> openProductDetail(createProduct(
                "4", "HRX by Hrithik Shoes", "Sports Shoes for Men", 2499, 4.6f, 967,
                "High-performance sports shoes by HRX.", getDrawableUrl(R.drawable.image15), 15, "1-2 days", "Men's")));

        click(R.id.cardNikeSneakers, v -> openProductDetail(createProduct(
                "5", "Nike Sneakers", "Casual Sneakers", 1500, 4.5f, 23000,
                "Stylish Nike sneakers for everyday use.", getDrawableUrl(R.drawable.nikesneakers), 10, "3-4 days", "Men's")));

        click(R.id.cardHrxShoes, v -> openProductDetail(createProduct(
                "6", "HRX Active Shoes", "Running Shoes", 999, 4.3f, 45000,
                "Affordable running shoes from HRX.", getDrawableUrl(R.drawable.whiteshoes1234), 25, "2 days", "Men's")));

        // Banners
        click(R.id.ctaShopNow, v -> openList("Hot Sale"));
        click(R.id.promoImage, v -> openList("50-40% OFF"));
        click(R.id.ctaShopNowHot, v -> openList("Hot Sale"));
        click(R.id.hotSaleImage, v -> openList("Hot Sale"));
        click(R.id.ctaShopNowLuxury, v -> openList("50% OFF"));
        click(R.id.luxuryPromoImage, v -> openList("50% OFF"));

        click(R.id.tileOffers, v -> showToast("Special Offers"));
        click(R.id.tileFootwear, v -> showToast("Footwear Collection"));

        setupBottomNavigation();
        setupTrendingProducts();
        setupPromoCarousel();
        addMicToSearchBar();
    }

    private void openList(String category) {
        Intent intent = new Intent(this, ProductListActivity.class);
        intent.putExtra("CATEGORY", category);
        startActivitySafely(intent);
    }

    private void openAllProducts() {
        Intent intent = new Intent(this, ProductListActivity.class);
        intent.putExtra("CATEGORY", "All");
        intent.putExtra("SHOW_ALL", true);
        startActivitySafely(intent);
    }

    private void openProductDetail(Product p) {
        if (p == null) return;
        Intent intent = new Intent(this, ProductDetailActivity.class);
        intent.putExtra("product", p);
        startActivitySafely(intent);
    }

    private String getDrawableUrl(int drawableRes) {
        return "android.resource://" + getPackageName() + "/" + drawableRes;
    }

    private Product createProduct(String id, String name, String shortDesc, int price, float rating, int reviews,
                                  String longDesc, String imageUrl, int discount, String delivery, String category) {
        return new Product(id, name, shortDesc, price, rating, reviews, longDesc, imageUrl, discount, delivery, category);
    }

    // --------------------------------------------------------------------
    // TRENDING PRODUCTS
    // --------------------------------------------------------------------
    private void setupTrendingProducts() {
        rvTrending = findViewById(R.id.trendingScroller);
        if (rvTrending == null) return;

        rvTrending.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvTrending.setHasFixedSize(true);

        fullProducts = getAllHomeScreenProducts();
        trendingAdapter = new ProductAdapter(this, new ArrayList<>(fullProducts), false);

        trendingAdapter.setOnItemClickListener(new ProductAdapter.OnItemClickListener() {
            @Override public void onItemClick(Product p) { openProductDetail(p); }
            @Override public void onShopNowClick(Product p) {
                CartManager.getInstance(HomeActivity.this).addProduct(p);
                showToast(p.getName() + " added!");
            }
        });

        rvTrending.setAdapter(trendingAdapter);
    }

    private List<Product> getAllHomeScreenProducts() {
        List<Product> list = new ArrayList<>();
        list.add(createProduct("3", "Women Printed Kurta", "Printed Kurta for Women", 1150, 4.3f, 617,
                "Comfortable printed kurta for casual wear.", getDrawableUrl(R.drawable.kurta), 20, "2-3 days", "Women's"));
        list.add(createProduct("4", "HRX by Hrithik Shoes", "Sports Shoes for Men", 2499, 4.6f, 967,
                "High-performance sports shoes by HRX.", getDrawableUrl(R.drawable.image15), 15, "1-2 days", "Men's"));
        list.add(createProduct("5", "Nike Sneakers", "Casual Sneakers", 1500, 4.5f, 23000,
                "Stylish Nike sneakers for everyday use.", getDrawableUrl(R.drawable.nikesneakers), 10, "3-4 days", "Men's"));
        list.add(createProduct("6", "HRX Active Shoes", "Running Shoes", 999, 4.3f, 45000,
                "Affordable running shoes from HRX.", getDrawableUrl(R.drawable.whiteshoes1234), 25, "2 days", "Men's"));
        list.add(createProduct("7", "Titan Watch", "Analog Watch", 2199, 4.5f, 1200,
                "Premium analog watch.", getDrawableUrl(R.drawable.mask7group), 10, "2 days", "Accessories"));
        list.add(createProduct("8", "Labbin White Shoes", "Casual Sneakers", 2499, 4.4f, 800,
                "Stylish white shoes.", getDrawableUrl(R.drawable.whiteshoes1234), 20, "3 days", "Men's"));
        list.add(createProduct("9", "Leather Sling Bag", "Crossbody Bag", 1299, 4.6f, 600,
                "Genuine leather bag.", getDrawableUrl(R.drawable.mens3333), 15, "1 day", "Accessories"));
        list.add(createProduct("10", "Kids Cotton T-Shirt", "Printed T-Shirt", 399, 4.7f, 3200,
                "Super soft cotton tee for kids.", getDrawableUrl(R.drawable.kids_tshirt), 30, "2 days", "Kids"));
        list.add(createProduct("11", "Beauty Blender Set", "Makeup Sponge", 599, 4.8f, 5600,
                "Professional makeup blender.", getDrawableUrl(R.drawable.beauty_blender), 40, "1 day", "Beauty"));
        list.add(createProduct("12", "Men's Formal Shirt", "Slim Fit Shirt", 1299, 4.4f, 1800,
                "Crisp formal shirt.", getDrawableUrl(R.drawable.formal_shirt), 25, "3 days", "Men's"));
        return list;
    }

    private void showCategoryMenu(View v) {
        PopupMenu menu = new PopupMenu(this, v);
        menu.getMenu().add("All"); menu.getMenu().add("Men's"); menu.getMenu().add("Women's");
        menu.getMenu().add("Kids"); menu.getMenu().add("Beauty"); menu.getMenu().add("Electronics");
        menu.setOnMenuItemClickListener(item -> {
            openList(item.getTitle().toString());
            return true;
        });
        menu.show();
    }

    private void showSortMenu(View v) {
        PopupMenu menu = new PopupMenu(this, v);
        menu.getMenu().add(0, 1, 0, "Price: Low to High");
        menu.getMenu().add(0, 2, 0, "Price: High to Low");
        menu.getMenu().add(0, 3, 0, "Popularity");
        menu.getMenu().add(0, 4, 0, "Newest First");
        menu.setOnMenuItemClickListener(this::applySort);
        menu.show();
    }

    private boolean applySort(MenuItem item) {
        if (trendingAdapter == null || fullProducts.isEmpty()) return true;
        List<Product> sorted = new ArrayList<>(fullProducts);
        switch (item.getItemId()) {
            case 1: sorted.sort(Comparator.comparingInt(Product::getFinalPrice)); break;
            case 2: sorted.sort(Comparator.comparingInt(Product::getFinalPrice).reversed()); break;
            case 3: sorted.sort(Comparator.comparingDouble(Product::getRating).reversed()); break;
            case 4: sorted.sort(Comparator.comparing(Product::getId, Comparator.reverseOrder())); break;
        }
        trendingAdapter.updateProducts(sorted);
        showToast("Sorted!");
        return true;
    }

    private void showFilterMenu(View v) {
        PopupMenu menu = new PopupMenu(this, v, Gravity.END);
        menu.getMenu().add("4 Star & Up");
        menu.getMenu().add("Price < ₹2000");
        menu.getMenu().add("Brand: HRX");
        menu.setOnMenuItemClickListener(item -> {
            if (trendingAdapter == null || fullProducts.isEmpty()) return true;
            List<Product> filtered = new ArrayList<>(fullProducts);
            String f = item.getTitle().toString();
            if (f.contains("4 Star")) filtered.removeIf(p -> p.getRating() < 4.0f);
            else if (f.contains("2000")) filtered.removeIf(p -> p.getFinalPrice() >= 2000);
            else if (f.contains("HRX")) filtered.removeIf(p -> !p.getName().toLowerCase().contains("hrx"));
            trendingAdapter.updateProducts(filtered);
            showToast("Filtered: " + f);
            return true;
        });
        menu.show();
    }

    private void setupStories() {
        LinearLayout row = findViewById(R.id.storiesRow);
        if (row == null) return;
        for (int i = 0; i < row.getChildCount(); i++) {
            View story = row.getChildAt(i);
            String tag = (String) story.getTag();
            if (tag != null) story.setOnClickListener(v -> openList(tag));
        }
    }

    private void enableSmoothStoriesScroll() {
        LinearLayout row = findViewById(R.id.storiesRow);
        if (row == null) return;
        View parent = (View) row.getParent();
        if (parent instanceof HorizontalScrollView) {
            HorizontalScrollView hsv = (HorizontalScrollView) parent;
            hsv.setSmoothScrollingEnabled(true);
            hsv.setHorizontalFadingEdgeEnabled(true);
            hsv.setFadingEdgeLength(dp(24));
        }
    }

    private void startDealCountdown(int h, int m, int s) {
        long ms = (h * 3600L + m * 60L + s) * 1000L;
        if (countDownTimer != null) countDownTimer.cancel();
        countDownTimer = new CountDownTimer(ms, 1000) {
            public void onTick(long millis) {
                long hh = millis / 3600000, mm = (millis % 3600000) / 60000, ss = (millis % 60000) / 1000;
                if (timerText != null)
                    timerText.setText(String.format(Locale.getDefault(), "%02dh %02dm %02ds remaining", hh, mm, ss));
            }
            public void onFinish() {
                if (timerText != null) timerText.setText("Deal Ended!");
            }
        }.start();
    }

    // --------------------------------------------------------------------
    // BOTTOM NAVIGATION – FIXED: SETTINGS ICON NOW OPENS SettingsActivity
    // --------------------------------------------------------------------
    private void setupBottomNavigation() {
        LinearLayout nav = findViewById(R.id.bottom_navigation);
        if (nav == null || nav.getChildCount() < 2) return;
        LinearLayout row = (LinearLayout) nav.getChildAt(1);
        if (row.getChildCount() < 5) return;

        row.getChildAt(0).setOnClickListener(v -> showToast("Already on Home"));

        row.getChildAt(1).setOnClickListener(v -> {
            try {
                startActivitySafelyDebounced(WishlistActivity.class);
            } catch (Exception e) {
                showToast("Wishlist screen not ready yet");
            }
        });

        row.getChildAt(2).setOnClickListener(v -> startActivitySafely(CartActivity.class));

        row.getChildAt(3).setOnClickListener(v -> startActivitySafelyDebounced(SearchActivity.class));

        // YE LINE FIXED HAI — Settings icon ab SettingsActivity kholega
        row.getChildAt(4).setOnClickListener(v -> {
            startActivitySafelyDebounced(SettingsActivity.class);
        });
    }

    private void click(int id, View.OnClickListener l) {
        View v = findViewById(id);
        if (v != null) v.setOnClickListener(l);
    }

    private void startActivitySafely(Class<?> cls) {
        Intent i = new Intent(this, cls);
        startActivitySafely(i);
    }

    private void startActivitySafely(Intent i) {
        if (i == null) return;
        try {
            startActivity(i);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        } catch (Exception e) {
            showToast("Screen not ready yet.");
        }
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    // --------------------------------------------------------------------
    // PROMO CAROUSEL
    // --------------------------------------------------------------------
    private void setupPromoCarousel() {
        promoSlides = Arrays.asList(
                new PromoSlide("50-40% OFF", "Now in (product) All colours", R.drawable.demo11321),
                new PromoSlide("Mega Offer", "Fresh arrivals — limited time", R.drawable.imgimage10),
                new PromoSlide("Steal Deals", "Top brands at half price", R.drawable.nikesneakers)
        );

        promoImage = findViewById(R.id.promoImage);
        if (promoImage == null) return;

        View parent = (View) promoImage.getParent();
        if (!(parent instanceof LinearLayout)) return;
        promoCard = (LinearLayout) parent;

        View leftCol = promoCard.getChildAt(0);
        if (leftCol instanceof LinearLayout) {
            LinearLayout col = (LinearLayout) leftCol;
            tvHeadline = safeText(col, 0);
            tvSub = safeText(col, 1);
        }

        LinearLayout content = findViewById(R.id.content);
        if (content != null) {
            int idx = indexOfChild(content, promoCard);
            if (idx >= 0 && idx + 1 < content.getChildCount()) {
                View maybeDots = content.getChildAt(idx + 1);
                if (maybeDots instanceof LinearLayout) {
                    LinearLayout dotsRow = (LinearLayout) maybeDots;
                    if (dotsRow.getChildCount() >= 5) {
                        dots = Arrays.asList(
                                dotsRow.getChildAt(0),
                                dotsRow.getChildAt(2),
                                dotsRow.getChildAt(4)
                        );
                    }
                }
            }
        }

        renderSlide(currentSlide, false, true);

        final GestureDetector detector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            private final float flingThreshold = 600f;
            private final float moveThreshold = 120f;

            @Override public boolean onDown(MotionEvent e) { return true; }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                if (vx < -flingThreshold && currentSlide < promoSlides.size() - 1) {
                    currentSlide += 1;
                    renderSlide(currentSlide, true, true);
                    return true;
                } else if (vx > flingThreshold && currentSlide > 0) {
                    currentSlide -= 1;
                    renderSlide(currentSlide, true, false);
                    return true;
                }
                return false;
            }

            @Override
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float dx, float dy) {
                if (e1 == null || e2 == null) return false;
                float deltaX = e2.getX() - e1.getX();
                if (deltaX < -moveThreshold && currentSlide < promoSlides.size() - 1) {
                    currentSlide += 1;
                    renderSlide(currentSlide, true, true);
                    return true;
                } else if (deltaX > moveThreshold && currentSlide > 0) {
                    currentSlide -= 1;
                    renderSlide(currentSlide, true, false);
                    return true;
                }
                return false;
            }
        });

        promoCard.setOnTouchListener((v, ev) -> {
            detector.onTouchEvent(ev);
            return true;
        });

        promoCard.postDelayed(new Runnable() {
            @Override public void run() {
                if (!promoCard.isShown()) {
                    promoCard.postDelayed(this, 3500);
                    return;
                }
                int next = (currentSlide == promoSlides.size() - 1) ? 0 : currentSlide + 1;
                boolean toLeft = next > currentSlide;
                currentSlide = next;
                renderSlide(currentSlide, true, toLeft);
                promoCard.postDelayed(this, 3500);
            }
        }, 3500);
    }

    private void renderSlide(int index, boolean animate, boolean slideLeft) {
        if (promoCard == null || tvHeadline == null || tvSub == null || promoImage == null) return;
        PromoSlide slide = promoSlides.get(index);

        Runnable apply = () -> {
            tvHeadline.setText(slide.headline);
            tvSub.setText(slide.sub);
            promoImage.setImageResource(slide.imageRes);
            for (int i = 0; i < dots.size(); i++) {
                View d = dots.get(i);
                if (d != null) d.setBackgroundResource(i == index ? R.drawable.bg_dot_active : R.drawable.bg_dot_inactive);
            }
        };

        if (!animate) {
            apply.run();
            return;
        }

        int width = Math.max(promoCard.getWidth(), getResources().getDisplayMetrics().widthPixels);
        float out = slideLeft ? -0.15f * width : 0.15f * width;
        float in = -out;

        promoCard.animate().cancel();
        promoCard.animate()
                .translationX(out)
                .alpha(0f)
                .setDuration(160L)
                .withEndAction(() -> {
                    apply.run();
                    promoCard.setTranslationX(in);
                    promoCard.animate()
                            .translationX(0f)
                            .alpha(1f)
                            .setDuration(220L)
                            .setInterpolator(new AccelerateDecelerateInterpolator())
                            .start();
                })
                .start();
    }

    private TextView safeText(LinearLayout parent, int index) {
        if (parent == null || index < 0 || index >= parent.getChildCount()) return null;
        View v = parent.getChildAt(index);
        return (v instanceof TextView) ? (TextView) v : null;
    }

    private int indexOfChild(ViewGroup parent, View child) {
        if (parent == null || child == null) return -1;
        for (int i = 0; i < parent.getChildCount(); i++) if (parent.getChildAt(i) == child) return i;
        return -1;
    }

    // --------------------------------------------------------------------
    // VOICE SEARCH – FIXED
    // --------------------------------------------------------------------
    private void addMicToSearchBar() {
        LinearLayout searchContainer = findViewById(R.id.searchContainer);
        if (searchContainer == null) return;

        ImageView mic = new ImageView(this);
        mic.setId(View.generateViewId());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(36), dp(36));
        lp.leftMargin = dp(8);
        mic.setLayoutParams(lp);
        mic.setScaleType(ImageView.ScaleType.CENTER);
        mic.setImageResource(android.R.drawable.ic_btn_speak_now);
        mic.setImageTintList(ColorStateList.valueOf(0xFF9AA0A6));

        TypedValue out = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, out, true);
        mic.setBackgroundResource(out.resourceId);
        mic.setContentDescription("Voice search");

        searchContainer.addView(mic);

        mic.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
                intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to search");
                startActivityForResult(intent, REQ_VOICE);
            } catch (Exception e) {
                showToast("Voice input not available");
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_VOICE && resultCode == Activity.RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            String spoken = (results != null && !results.isEmpty()) ? results.get(0) : null;
            if (spoken != null && !spoken.trim().isEmpty()) {
                LinearLayout searchContainer = findViewById(R.id.searchContainer);
                if (searchContainer != null && searchContainer.getChildCount() >= 2) {
                    View maybeText = searchContainer.getChildAt(1);
                    if (maybeText instanceof TextView) {
                        ((TextView) maybeText).setText(spoken);
                    }
                }
            }
        }
    }

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) countDownTimer.cancel();
        super.onDestroy();
    }
}