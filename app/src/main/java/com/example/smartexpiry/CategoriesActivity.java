package com.example.smartexpiry;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategoriesActivity extends AppCompatActivity {

    private LinearLayout containerCategories;
    private TextView tvCategoriesEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_categories);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.categories_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        containerCategories = findViewById(R.id.container_categories);
        tvCategoriesEmpty = findViewById(R.id.tv_categories_empty);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategories();
    }

    private void loadCategories() {
        if (containerCategories == null) return;
        containerCategories.removeAllViews();

        SessionManager sessionManager = new SessionManager(this);
        String userEmail = sessionManager.getUserEmail();

        DatabaseHelper db = new DatabaseHelper(this);
        List<ExpiryItem> items = db.getItemsForUser(userEmail);

        if (items.isEmpty()) {
            if (tvCategoriesEmpty != null) tvCategoriesEmpty.setVisibility(View.VISIBLE);
            return;
        }

        if (tvCategoriesEmpty != null) tvCategoriesEmpty.setVisibility(View.GONE);

        Map<String, Integer> categoryCounts = new HashMap<>();
        for (ExpiryItem item : items) {
            String cat = item.getCategory() != null ? item.getCategory() : "General";
            int currentCount = categoryCounts.containsKey(cat) ? categoryCounts.get(cat) : 0;
            categoryCounts.put(cat, currentCount + 1);
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
            View cardView = inflater.inflate(R.layout.item_category_card, containerCategories, false);

            TextView tvCategoryName = cardView.findViewById(R.id.tv_category_name);
            TextView tvCategoryCount = cardView.findViewById(R.id.tv_category_count);

            tvCategoryName.setText(entry.getKey());
            tvCategoryCount.setText(entry.getValue() + " Items Tracked");

            containerCategories.addView(cardView);
        }
    }
}
