package com.example.ecommerceapp;

import android.content.Intent;
import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.RotateAnimation;
import android.view.animation.TranslateAnimation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class ThankYouActivity extends AppCompatActivity {

    private static final int DEFAULT_DELAY_MS = 4000; // Let users enjoy the show!
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Ringtone notificationRingtone;
    private final Runnable redirectTask = this::goToHomeWithAnimation;

    private FrameLayout rootLayout;
    private ImageView ivSuccessCheck, coin1, coin2, coin3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thank_you);

        // Your original IDs (unchanged)
        TextView tvThankYou = findViewById(R.id.tv_thank_you);
        TextView tvDetails  = findViewById(R.id.tv_payment_details);
        TextView tvBack     = findViewById(R.id.tv_back_to_home);

        // Animation views
        rootLayout      = findViewById(android.R.id.content); // Root container
        ivSuccessCheck  = findViewById(R.id.iv_success_check);
        coin1           = findViewById(R.id.coin1);
        coin2           = findViewById(R.id.coin2);
        coin3           = findViewById(R.id.coin3);

        // Update text (your exact original logic)
        String method = getIntent().getStringExtra("PAYMENT_METHOD");
        int amount    = getIntent().getIntExtra("ORDER_AMOUNT", 0);

        if (tvThankYou != null) tvThankYou.setText("Payment Successful!");
        if (tvDetails  != null) tvDetails.setText(
                String.format("Paid ₹%,d via %s", amount, method != null ? method : "Unknown")
        );

        playDefaultNotificationSound();
        startEpicCelebration(); // Pure magic, no dependencies

        int delay = getIntent().getIntExtra("REDIRECT_DELAY_MS", DEFAULT_DELAY_MS);
        handler.postDelayed(redirectTask, delay);

        if (tvBack != null) {
            tvBack.setOnClickListener(v -> goToHomeWithAnimation());
        }
    }

    private void startEpicCelebration() {
        // 1. Pulsing success checkmark
        if (ivSuccessCheck != null) {
            Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse_glow);
            ivSuccessCheck.startAnimation(pulse);
        }

        // 2. Bouncing coins
        if (coin1 != null && coin2 != null && coin3 != null) {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.coin_bounce);
            coin1.setVisibility(View.VISIBLE);
            coin2.setVisibility(View.VISIBLE);
            coin3.setVisibility(View.VISIBLE);

            handler.postDelayed(() -> coin1.startAnimation(bounce), 600);
            handler.postDelayed(() -> coin2.startAnimation(bounce), 850);
            handler.postDelayed(() -> coin3.startAnimation(bounce), 1100);
        }

        // 3. Pure-View Confetti Explosion (No library!)
        launchConfetti();
    }

    private void launchConfetti() {
        Random random = new Random();
        int[] colors = {0xFF10B981, 0xFF34D399, 0xFFFFD700, 0xFFFF6B35, 0xFF86EFAC, 0xFFFFB800};

        for (int i = 0; i < 60; i++) { // 60 beautiful confetti pieces
            View confetti = new View(this);
            confetti.setBackgroundColor(colors[random.nextInt(colors.length)]);

            int size = random.nextInt(20) + 15; // 15–35 dp
            int dp = (int) (size * getResources().getDisplayMetrics().density);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp, dp);
            confetti.setLayoutParams(lp);
            rootLayout.addView(confetti);

            // Random start position (top of screen)
            float startX = random.nextFloat() * rootLayout.getWidth();
            confetti.setX(startX);
            confetti.setY(-100);

            // Random rotation
            confetti.setRotation(random.nextFloat() * 360);

            // Fall + fade + rotate animation
            TranslateAnimation fall = new TranslateAnimation(
                    0, random.nextFloat() * 200 - 100,
                    0, rootLayout.getHeight() + 200);
            fall.setDuration(3000 + random.nextInt(2000));
            fall.setInterpolator(new AccelerateDecelerateInterpolator());

            RotateAnimation rotate = new RotateAnimation(
                    0, random.nextFloat() * 720 - 360,
                    Animation.RELATIVE_TO_SELF, 0.5f,
                    Animation.RELATIVE_TO_SELF, 0.5f);
            rotate.setDuration(3000 + random.nextInt(2000));
            rotate.setRepeatCount(Animation.INFINITE);

            AlphaAnimation fade = new AlphaAnimation(1f, 0f);
            fade.setDuration(4000);
            fade.setStartOffset(1500);

            Animation.AnimationListener listener = new Animation.AnimationListener() {
                @Override public void onAnimationStart(Animation animation) {}
                @Override public void onAnimationRepeat(Animation animation) {}
                @Override public void onAnimationEnd(Animation animation) {
                    rootLayout.removeView(confetti);
                }
            };
            fade.setAnimationListener(listener);

            confetti.startAnimation(fall);
            confetti.startAnimation(rotate);
            confetti.startAnimation(fade);
        }
    }

    // ─────── Your original logic below (100% untouched) ───────
    private void playDefaultNotificationSound() {
        try {
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            if (uri != null) {
                notificationRingtone = RingtoneManager.getRingtone(getApplicationContext(), uri);
                if (notificationRingtone != null) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                        notificationRingtone.setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build());
                    }
                    notificationRingtone.play();
                }
            }
        } catch (Throwable ignored) {}
    }

    private void stopNotificationSound() {
        try {
            if (notificationRingtone != null && notificationRingtone.isPlaying()) {
                notificationRingtone.stop();
            }
        } catch (Throwable ignored) {}
        notificationRingtone = null;
    }

    private void goToHomeWithAnimation() {
        stopNotificationSound();
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.fade_out);
        finish();
    }

    @Override protected void onPause() { super.onPause(); stopNotificationSound(); }
    @Override protected void onDestroy() {
        handler.removeCallbacks(redirectTask);
        stopNotificationSound();
        super.onDestroy();
    }
}