package com.example.smartexpiry;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;

public class AddItemActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilDate, tilCategory;
    private TextInputEditText etName, etDate, etCategory, etQuantity;
    private MaterialButton btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_item);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.add_item_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        initViews();
        setupDatePicker();

        btnSave.setOnClickListener(v -> handleSaveItem());
    }

    private void initViews() {
        tilName = findViewById(R.id.til_item_name);
        tilDate = findViewById(R.id.til_item_date);
        tilCategory = findViewById(R.id.til_item_category);

        etName = findViewById(R.id.et_item_name);
        etDate = findViewById(R.id.et_item_date);
        etCategory = findViewById(R.id.et_item_category);
        etQuantity = findViewById(R.id.et_item_quantity);

        btnSave = findViewById(R.id.btn_save_item);
    }

    private void setupDatePicker() {
        etDate.setOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = String.format(Locale.US, "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                    etDate.setText(formattedDate);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private void handleSaveItem() {
        tilName.setError(null);
        tilDate.setError(null);
        if (tilCategory != null) tilCategory.setError(null);

        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String date = etDate.getText() != null ? etDate.getText().toString().trim() : "";
        String category = etCategory.getText() != null ? etCategory.getText().toString().trim() : "";
        String qtyStr = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "1";

        if (TextUtils.isEmpty(name)) {
            tilName.setError("Item name is required");
            return;
        }

        if (TextUtils.isEmpty(date)) {
            tilDate.setError("Expiry date is required");
            return;
        }

        if (TextUtils.isEmpty(category)) {
            category = "General";
        }

        int quantity = 1;
        try {
            if (!TextUtils.isEmpty(qtyStr)) {
                quantity = Integer.parseInt(qtyStr);
            }
        } catch (NumberFormatException ignored) {
        }

        SessionManager sessionManager = new SessionManager(this);
        String userEmail = sessionManager.getUserEmail();

        DatabaseHelper db = new DatabaseHelper(this);
        ExpiryItem item = new ExpiryItem(userEmail, name, category, date, quantity);
        boolean saved = db.addItem(item);

        if (saved) {
            Toast.makeText(AddItemActivity.this, getString(R.string.msg_item_added), Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(AddItemActivity.this, "Failed to save item", Toast.LENGTH_SHORT).show();
        }
    }
}
