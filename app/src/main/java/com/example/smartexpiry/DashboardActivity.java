package com.example.smartexpiry;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

public class DashboardActivity extends AppCompatActivity {

    private MaterialCardView cardAllItems, cardExpiringSoon, cardAddItem, cardCategories, cardNotifications, cardProfile;
    private ImageView btnHeaderProfile;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.dashboard_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);
        TextView tvWelcome = findViewById(R.id.tv_dash_welcome);
        if (tvWelcome != null) {
            tvWelcome.setText("Hello, " + sessionManager.getUserName() + "!");
        }

        // Initialize Views
        initViews();

        // Setup Event Handling
        setupClickListeners();
    }

    private void initViews() {
        btnHeaderProfile = findViewById(R.id.btn_header_profile);
        cardAllItems = findViewById(R.id.card_all_items);
        cardExpiringSoon = findViewById(R.id.card_expiring_soon);
        cardAddItem = findViewById(R.id.card_add_item);
        cardCategories = findViewById(R.id.card_categories);
        cardNotifications = findViewById(R.id.card_notifications);
        cardProfile = findViewById(R.id.card_profile);
    }

    private void setupClickListeners() {
        // All Items Card -> Open AllItemsActivity
        cardAllItems.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, AllItemsActivity.class)));

        // Expiring Soon Card -> Open ExpiringSoonActivity
        cardExpiringSoon.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, ExpiringSoonActivity.class)));

        // Add Item Card -> Open AddItemActivity
        cardAddItem.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, AddItemActivity.class)));

        // Categories Card -> Open CategoriesActivity
        cardCategories.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, CategoriesActivity.class)));

        // Alerts Card -> Open AlertsActivity
        cardNotifications.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, AlertsActivity.class)));

        // Profile Card & Header Profile -> Open ProfileActivity
        cardProfile.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, ProfileActivity.class)));
        btnHeaderProfile.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, ProfileActivity.class)));
    }
}
