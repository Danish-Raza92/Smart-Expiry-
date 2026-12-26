package com.example.smartexpiry;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends AppCompatActivity {

    private MaterialButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profile_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        SessionManager sessionManager = new SessionManager(this);
        DatabaseHelper db = new DatabaseHelper(this);

        TextView tvName = findViewById(R.id.tv_profile_name);
        TextView tvEmail = findViewById(R.id.tv_profile_email);
        TextView tvTracked = findViewById(R.id.tv_items_tracked);

        String userEmail = sessionManager.getUserEmail();
        String userName = sessionManager.getUserName();
        int itemCount = db.getItemCountForUser(userEmail);

        if (tvName != null) tvName.setText(userName);
        if (tvEmail != null) tvEmail.setText(userEmail);
        if (tvTracked != null) tvTracked.setText(itemCount + " Active Items");

        // Initialize Views
        btnLogout = findViewById(R.id.btn_logout);

        // Handle Logout Event
        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Toast.makeText(ProfileActivity.this, getString(R.string.msg_logged_out), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
