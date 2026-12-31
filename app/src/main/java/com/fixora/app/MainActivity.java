package com.fixora.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.fixora.app.data.BackendServiceFactory;
import com.fixora.app.data.contracts.AuthService;
import com.fixora.app.database.SampleDataSeeder;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.FixoraDialog;
import com.fixora.app.ui.fragments.ComplaintsFragment;
import com.fixora.app.ui.fragments.HomeFragment;
import com.fixora.app.ui.fragments.LearnFragment;
import com.fixora.app.ui.fragments.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_SELECTED_TAB = "selected_tab";

    private AuthService authService;
    private BottomNavigationView bottomNav;
    private int currentTabId = R.id.nav_home;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SampleDataSeeder.seedIfNeeded(this);
        authService = BackendServiceFactory.getAuthService(this);
        bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home || itemId == R.id.nav_complaints
                    || itemId == R.id.nav_learn || itemId == R.id.nav_profile) {
                currentTabId = itemId;
                showFragment(createFragmentForTab(itemId));
                return true;
            }
            return false;
        });

        int initialTab = savedInstanceState != null
                ? savedInstanceState.getInt(KEY_SELECTED_TAB, R.id.nav_home)
                : R.id.nav_home;
        currentTabId = initialTab;
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(initialTab);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB, currentTabId);
    }

    public void switchToTab(int menuItemId) {
        if (bottomNav != null && bottomNav.getSelectedItemId() != menuItemId) {
            bottomNav.setSelectedItemId(menuItemId);
        }
    }

    public void confirmLogout() {
        User currentUser = authService.getCurrentUser();
        String label = currentUser != null ? currentUser.getEmail() : "guest";
        FixoraDialog.showConfirm(
                this,
                getString(R.string.logout_title),
                getString(R.string.logout_body, label),
                getString(R.string.action_sign_out),
                getString(R.string.action_cancel),
                true,
                () -> {
                    authService.signOut();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
    }

    private void showFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    @NonNull
    private Fragment createFragmentForTab(int tabId) {
        if (tabId == R.id.nav_complaints) {
            return new ComplaintsFragment();
        } else if (tabId == R.id.nav_learn) {
            return new LearnFragment();
        } else if (tabId == R.id.nav_profile) {
            return new ProfileFragment();
        }
        return new HomeFragment();
    }
}
