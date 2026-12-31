package com.fixora.app;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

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

        bindDesignActions(root);
    }

    private void bindDesignActions(View root) {
        findViewById(R.id.btnNotifications).setOnClickListener(
                v -> showMessage(root, getString(R.string.msg_notifications_clicked)));
        findViewById(R.id.searchBar).setOnClickListener(
                v -> showMessage(root, getString(R.string.msg_search_clicked)));
        findViewById(R.id.btnBookPro).setOnClickListener(
                v -> showMessage(root, getString(R.string.msg_book_clicked)));
        findViewById(R.id.btnExploreServices).setOnClickListener(
                v -> showMessage(root, getString(R.string.msg_explore_clicked)));
        findViewById(R.id.btnFeaturedBook).setOnClickListener(
                v -> showMessage(root, getString(R.string.msg_book_clicked)));
        findViewById(R.id.tvSeeAll).setOnClickListener(
                v -> showMessage(root, getString(R.string.msg_category_selected, getString(R.string.section_services))));
        findViewById(R.id.cardFeatured).setOnClickListener(
                v -> showMessage(root, getString(R.string.msg_category_selected, getString(R.string.featured_title))));

        bindCategory(root, R.id.cardElectrical, R.string.cat_electrical);
        bindCategory(root, R.id.cardPlumbing, R.string.cat_plumbing);
        bindCategory(root, R.id.cardAc, R.string.cat_ac);
        bindCategory(root, R.id.cardCleaning, R.string.cat_cleaning);
        bindCategory(root, R.id.cardPainting, R.string.cat_painting);
        bindCategory(root, R.id.cardHandyman, R.string.cat_handyman);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getTitle() != null) {
                showMessage(root, getString(R.string.msg_nav_selected, item.getTitle()));
            }
            return true;
        });
    }

    private void bindCategory(View root, int viewId, int labelResId) {
        findViewById(viewId).setOnClickListener(
                v -> showMessage(root, getString(R.string.msg_category_selected, getString(labelResId))));
    }

    private void showMessage(View anchor, String message) {
        Snackbar.make(anchor, message, Snackbar.LENGTH_SHORT).show();
    }
}
