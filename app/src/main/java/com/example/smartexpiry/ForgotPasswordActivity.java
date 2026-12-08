package com.example.smartexpiry;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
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

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private MaterialButton btnSendLink, btnProceedReset;
    private TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.forgot_password_root), (v, insets) -> {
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
        tilEmail = findViewById(R.id.til_forgot_email);
        etEmail = findViewById(R.id.et_forgot_email);
        btnSendLink = findViewById(R.id.btn_send_link);
        btnProceedReset = findViewById(R.id.btn_proceed_reset);
        tvBackToLogin = findViewById(R.id.tv_back_to_login);
    }

    private void setupClickListeners() {
        // Send Recovery Link Button Click
        btnSendLink.setOnClickListener(v -> handlePasswordRecovery());

        // Proceed directly to Reset Password Screen
        btnProceedReset.setOnClickListener(v -> navigateToResetPassword());

        // Back to Login Click (Explicit Intent)
        tvBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void handlePasswordRecovery() {
        tilEmail.setError(null);
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError(getString(R.string.err_email_empty));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            return;
        }

        // Simulated recovery initiation
        Toast.makeText(this, getString(R.string.msg_reset_link_sent), Toast.LENGTH_LONG).show();

        // Navigate to Reset Password Activity with explicit Intent
        navigateToResetPassword();
    }

    private void navigateToResetPassword() {
        Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
        startActivity(intent);
    }
}
