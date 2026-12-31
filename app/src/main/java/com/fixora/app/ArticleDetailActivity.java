package com.fixora.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fixora.app.data.BackendServiceFactory;
import com.fixora.app.database.FixoraDatabaseHelper;
import com.fixora.app.models.LearningMaterial;
import com.fixora.app.models.SavedMaterial;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.FixoraDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;
import java.util.UUID;

public class ArticleDetailActivity extends AppCompatActivity {

    public static final String EXTRA_MATERIAL_ID = "extra_material_id";

    private FixoraDatabaseHelper dbHelper;
    private LearningMaterial material;
    private User currentUser;
    private View root;
    private ImageView ivBookmark;
    private MaterialButton btnSaveCta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_article_detail);

        root = findViewById(R.id.articleDetailRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnArticleBack).setOnClickListener(v -> finish());
        ivBookmark = findViewById(R.id.ivArticleBookmark);
        btnSaveCta = findViewById(R.id.btnArticleSaveCta);

        dbHelper = FixoraDatabaseHelper.getInstance(this);
        currentUser = BackendServiceFactory.getAuthService(this).getCurrentUser();

        String materialId = getIntent().getStringExtra(EXTRA_MATERIAL_ID);
        if (materialId == null || materialId.isEmpty()) {
            finish();
            return;
        }

        material = dbHelper.getLearningMaterialById(materialId);
        if (material == null) {
            FixoraDialog.showError(
                    this,
                    getString(R.string.article_screen_title),
                    getString(R.string.article_not_found),
                    getString(R.string.action_ok),
                    this::finish);
            return;
        }

        dbHelper.incrementMaterialViewCount(material.getId());
        material.incrementViewCount();

        renderArticle();
        updateBookmarkUi();

        View.OnClickListener toggle = v -> toggleBookmark();
        findViewById(R.id.btnArticleBookmark).setOnClickListener(toggle);
        btnSaveCta.setOnClickListener(toggle);
    }

    private void renderArticle() {
        ImageView ivIllustration = findViewById(R.id.ivArticleIllustration);
        TextView tvType = findViewById(R.id.tvArticleType);
        TextView tvCategory = findViewById(R.id.tvArticleCategory);
        TextView tvMeta = findViewById(R.id.tvArticleMeta);
        TextView tvTitle = findViewById(R.id.tvArticleTitle);
        TextView tvSummary = findViewById(R.id.tvArticleSummary);
        TextView tvBody = findViewById(R.id.tvArticleBody);
        MaterialCardView cardExample = findViewById(R.id.cardArticleExample);
        TextView tvExample = findViewById(R.id.tvArticleExample);

        ivIllustration.setImageResource(resolveTopicIcon(material));
        tvType.setText(material.getMaterialType());
        tvCategory.setText(material.getCategoryName());
        tvMeta.setText(material.getFormattedReadTime() + " · "
                + getString(R.string.article_views_format, material.getViewCount()));
        tvTitle.setText(material.getTitle());
        tvSummary.setText(material.getSummary());

        String fullContent = material.getContent();
        int splitIdx = fullContent.indexOf("\n\nExample:\n");
        if (splitIdx >= 0) {
            tvBody.setText(fullContent.substring(0, splitIdx).trim());
            tvExample.setText(fullContent.substring(splitIdx + "\n\nExample:\n".length()).trim());
            cardExample.setVisibility(View.VISIBLE);
        } else {
            tvBody.setText(fullContent);
            cardExample.setVisibility(View.GONE);
        }
    }

    private void toggleBookmark() {
        if (currentUser == null) {
            Snackbar.make(root, getString(R.string.login_subtitle), Snackbar.LENGTH_SHORT).show();
            return;
        }
        String userId = currentUser.getId();
        if (dbHelper.isMaterialSaved(userId, material.getId())) {
            dbHelper.removeSavedMaterial(userId, material.getId());
            Snackbar.make(root, R.string.bookmark_removed, Snackbar.LENGTH_SHORT).show();
        } else {
            String id = "sav_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            dbHelper.saveMaterial(new SavedMaterial(id, userId, material, ""));
            Snackbar.make(root, R.string.bookmark_saved, Snackbar.LENGTH_SHORT).show();
        }
        updateBookmarkUi();
    }

    private void updateBookmarkUi() {
        boolean saved = currentUser != null
                && dbHelper.isMaterialSaved(currentUser.getId(), material.getId());
        ivBookmark.setImageTintList(ContextCompat.getColorStateList(
                this, saved ? R.color.brand_primary : R.color.text_hint));
        btnSaveCta.setText(saved ? R.string.article_saved_button : R.string.article_save_button);
    }

    private int resolveTopicIcon(@NonNull LearningMaterial m) {
        String key = (m.getCategoryName() + " " + m.getTitle()).toLowerCase(Locale.ROOT);
        if (key.contains("right") || key.contains("fire") || key.contains("safety")) {
            return R.drawable.ic_shield;
        }
        if (key.contains("complaint") || key.contains("write")) {
            return R.drawable.ic_edit;
        }
        if (key.contains("electric") || key.contains("breaker")) {
            return R.drawable.ic_bolt;
        }
        if (key.contains("leak") || key.contains("drain") || key.contains("plumb")) {
            return R.drawable.ic_water_drop;
        }
        if (key.contains("ac")) {
            return R.drawable.ic_ac_unit;
        }
        return R.drawable.ic_learn;
    }
}
