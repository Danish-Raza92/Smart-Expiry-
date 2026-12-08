package com.example.smartexpiry;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilNewPassword, tilConfirmNewPassword;
    private TextInputEditText etNewPassword, etConfirmNewPassword;
    private MaterialButton btnUpdatePassword;
    private TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reset_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reset_password_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Views
        initViews();

        // Setup Event Listeners
        setupClickListeners();
    }

    private void initViews() {
        tilNewPassword = findViewById(R.id.til_new_password);
        tilConfirmNewPassword = findViewById(R.id.til_confirm_new_password);
        etNewPassword = findViewById(R.id.et_new_password);
        etConfirmNewPassword = findViewById(R.id.et_confirm_new_password);
        btnUpdatePassword = findViewById(R.id.btn_update_password);
        tvBackToLogin = findViewById(R.id.tv_reset_back_login);
    }

    private void setupClickListeners() {
        // Update Password Button Click Handler
        btnUpdatePassword.setOnClickListener(v -> handlePasswordReset());

        // Back to Login Link Click (Explicit Intent)
        tvBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void handlePasswordReset() {
        // Clear Error States
        tilNewPassword.setError(null);
        tilConfirmNewPassword.setError(null);

        String newPassword = etNewPassword.getText() != null ? etNewPassword.getText().toString().trim() : "";
        String confirmNewPassword = etConfirmNewPassword.getText() != null ? etConfirmNewPassword.getText().toString().trim() : "";

        boolean isValid = true;

        // New Password Validation
        if (TextUtils.isEmpty(newPassword)) {
            tilNewPassword.setError(getString(R.string.err_password_empty));
            isValid = false;
        } else if (newPassword.length() < 6) {
            tilNewPassword.setError(getString(R.string.err_password_short));
            isValid = false;
        }

        // Confirm New Password Validation
        if (TextUtils.isEmpty(confirmNewPassword)) {
            tilConfirmNewPassword.setError(getString(R.string.err_confirm_password_empty));
            isValid = false;
        } else if (!confirmNewPassword.equals(newPassword)) {
            tilConfirmNewPassword.setError(getString(R.string.err_password_mismatch));
            isValid = false;
        }

        // If Validation Succeeds
        if (isValid) {
            Toast.makeText(this, getString(R.string.msg_password_reset_success), Toast.LENGTH_LONG).show();
            // Navigate back to LoginActivity using Explicit Intent
            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
    }
}
