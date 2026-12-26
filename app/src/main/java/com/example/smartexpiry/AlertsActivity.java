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

import java.util.List;

public class AlertsActivity extends AppCompatActivity {

    private LinearLayout containerAlerts;
    private TextView tvAlertsEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_alerts);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.alerts_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        containerAlerts = findViewById(R.id.container_alerts);
        tvAlertsEmpty = findViewById(R.id.tv_alerts_empty);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAlerts();
    }

    private void loadAlerts() {
        if (containerAlerts == null) return;
        containerAlerts.removeAllViews();

        SessionManager sessionManager = new SessionManager(this);
        String userEmail = sessionManager.getUserEmail();

        DatabaseHelper db = new DatabaseHelper(this);
        List<ExpiryItem> allItems = db.getItemsForUser(userEmail);

        int count = 0;
        LayoutInflater inflater = LayoutInflater.from(this);

        for (ExpiryItem item : allItems) {
            if (item.isExpired() || item.isExpiringSoon()) {
                count++;
                View alertCard = inflater.inflate(R.layout.item_product_card, containerAlerts, false);

                TextView tvName = alertCard.findViewById(R.id.tv_item_name);
                TextView tvSub = alertCard.findViewById(R.id.tv_item_sub);
                TextView tvStatus = alertCard.findViewById(R.id.tv_item_status);
                ImageView imgIcon = alertCard.findViewById(R.id.img_item_icon);

                imgIcon.setImageResource(R.drawable.ic_notifications);

                if (item.isExpired()) {
                    tvName.setText("EXPIRED: " + item.getName());
                    tvSub.setText("Passed expiry date on " + item.getExpiryDate() + ". Please replace or discard.");
                    tvStatus.setText("🔴 Expired");
                } else {
                    tvName.setText("EXPIRING SOON: " + item.getName());
                    tvSub.setText("Expires on " + item.getExpiryDate() + ". Please use soon!");
                    tvStatus.setText("🟡 Expiring Soon");
                }

                containerAlerts.addView(alertCard);
            }
        }

        if (count == 0) {
            if (tvAlertsEmpty != null) tvAlertsEmpty.setVisibility(View.VISIBLE);
        } else {
            if (tvAlertsEmpty != null) tvAlertsEmpty.setVisibility(View.GONE);
        }
    }
}
