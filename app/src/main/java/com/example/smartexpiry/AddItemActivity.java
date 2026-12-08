package com.example.smartexpiry;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddItemActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilDate;
    private TextInputEditText etName, etDate;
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

        tilName = findViewById(R.id.til_item_name);
        tilDate = findViewById(R.id.til_item_date);
        etName = findViewById(R.id.et_item_name);
        etDate = findViewById(R.id.et_item_date);
        btnSave = findViewById(R.id.btn_save_item);

        btnSave.setOnClickListener(v -> {
            tilName.setError(null);
            tilDate.setError(null);

            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String date = etDate.getText() != null ? etDate.getText().toString().trim() : "";

            if (TextUtils.isEmpty(name)) {
                tilName.setError("Item name is required");
                return;
            }

            if (TextUtils.isEmpty(date)) {
                tilDate.setError("Expiry date is required");
                return;
            }

            Toast.makeText(AddItemActivity.this, getString(R.string.msg_item_added), Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
