package com.example.smartexpiry;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class AllItemsActivity extends AppCompatActivity {

    private LinearLayout containerItems;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_all_items);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.all_items_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        containerItems = findViewById(R.id.container_items);
        tvEmptyState = findViewById(R.id.tv_empty_state);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadItems();
    }

    private void loadItems() {
        if (containerItems == null) return;
        containerItems.removeAllViews();

        SessionManager sessionManager = new SessionManager(this);
        String userEmail = sessionManager.getUserEmail();

        DatabaseHelper db = new DatabaseHelper(this);
        List<ExpiryItem> items = db.getItemsForUser(userEmail);

        if (items.isEmpty()) {
            if (tvEmptyState != null) tvEmptyState.setVisibility(View.VISIBLE);
            return;
        }

        if (tvEmptyState != null) tvEmptyState.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (ExpiryItem item : items) {
            View cardView = inflater.inflate(R.layout.item_product_card, containerItems, false);

            TextView tvName = cardView.findViewById(R.id.tv_item_name);
            TextView tvSub = cardView.findViewById(R.id.tv_item_sub);
            TextView tvStatus = cardView.findViewById(R.id.tv_item_status);
            ImageView imgIcon = cardView.findViewById(R.id.img_item_icon);

            tvName.setText(item.getName() + " (Qty: " + item.getQuantity() + ")");
            tvSub.setText("Category: " + item.getCategory() + " | Expiry: " + item.getExpiryDate());

            String statusLabel = item.getStatusLabel();
            tvStatus.setText(statusLabel);

            if (item.isExpired()) {
                tvStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
                imgIcon.setImageResource(R.drawable.ic_expiring_soon);
            } else if (item.isExpiringSoon()) {
                tvStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_orange_dark));
                imgIcon.setImageResource(R.drawable.ic_expiring_soon);
            } else {
                tvStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
                imgIcon.setImageResource(R.drawable.ic_all_items);
            }

            containerItems.addView(cardView);
        }
    }
}
