package com.fixora.app;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.fixora.app.data.BackendServiceFactory;
import com.fixora.app.data.FirebaseConfigHelper;
import com.fixora.app.database.SampleDataSeeder;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1400L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable routeNext = this::navigateBasedOnSession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        if (FirebaseConfigHelper.isDemoMode(this)) {
            SampleDataSeeder.seedIfNeeded(this);
        }

        TextView tvMode = findViewById(R.id.tvBackendMode);
        if (tvMode != null) {
            tvMode.setText(FirebaseConfigHelper.getActiveBackendLabel(this));
        }

        View logoGroup = findViewById(R.id.splashLogoGroup);
        logoGroup.setAlpha(0f);
        logoGroup.setScaleX(0.9f);
        logoGroup.setScaleY(0.9f);
        logoGroup.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(500L)
                .start();

        handler.postDelayed(routeNext, SPLASH_DELAY_MS);
    }

    private void navigateBasedOnSession() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        boolean signedIn = BackendServiceFactory.getAuthService(this).isSignedIn();
        Class<?> target = signedIn ? MainActivity.class : LoginActivity.class;
        startActivity(new Intent(SplashActivity.this, target));
        applyFadeTransition();
        finish();
    }

    @SuppressWarnings("deprecation")
    private void applyFadeTransition() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(
                    OVERRIDE_TRANSITION_OPEN, android.R.anim.fade_in, android.R.anim.fade_out);
        } else {
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(routeNext);
        super.onDestroy();
    }
}
