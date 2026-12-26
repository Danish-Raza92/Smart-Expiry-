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

public class ExpiringSoonActivity extends AppCompatActivity {

    private LinearLayout containerExpiringItems;
    private TextView tvExpiringEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_expiring_soon);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.expiring_soon_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        containerExpiringItems = findViewById(R.id.container_expiring_items);
        tvExpiringEmpty = findViewById(R.id.tv_expiring_empty);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpiringItems();
    }

    private void loadExpiringItems() {
        if (containerExpiringItems == null) return;
        containerExpiringItems.removeAllViews();

        SessionManager sessionManager = new SessionManager(this);
        String userEmail = sessionManager.getUserEmail();

        DatabaseHelper db = new DatabaseHelper(this);
        List<ExpiryItem> allItems = db.getItemsForUser(userEmail);

        int count = 0;
        LayoutInflater inflater = LayoutInflater.from(this);

        for (ExpiryItem item : allItems) {
            if (item.isExpired() || item.isExpiringSoon()) {
                count++;
                View cardView = inflater.inflate(R.layout.item_product_card, containerExpiringItems, false);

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
                } else {
                    tvStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_orange_dark));
                    imgIcon.setImageResource(R.drawable.ic_expiring_soon);
                }

                containerExpiringItems.addView(cardView);
            }
        }

        if (count == 0) {
            if (tvExpiringEmpty != null) tvExpiringEmpty.setVisibility(View.VISIBLE);
        } else {
            if (tvExpiringEmpty != null) tvExpiringEmpty.setVisibility(View.GONE);
        }
    }
}
