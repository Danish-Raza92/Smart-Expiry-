package com.example.smartexpiry;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScannerActivity extends AppCompatActivity {

    private PreviewView previewView;
    private TextView tvCameraStatus;
    private TextInputEditText etSearchQuery;
    private MaterialButton btnSearch;
    private MaterialCardView cardScanResult;
    private TextView tvResultBadge, tvResultProductName, tvResultProductDetails, tvResultAdvice;

    private ExecutorService cameraExecutor;
    private BarcodeScanner barcodeScanner;
    private boolean isProcessingFrame = false;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startCamera();
                } else {
                    if (tvCameraStatus != null) {
                        tvCameraStatus.setText("Camera permission denied. Type Product ID manually.");
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scanner);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.scanner_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        initViews();
        cameraExecutor = Executors.newSingleThreadExecutor();
        barcodeScanner = BarcodeScanning.getClient();

        btnSearch.setOnClickListener(v -> {
            String query = etSearchQuery.getText() != null ? etSearchQuery.getText().toString().trim() : "";
            if (TextUtils.isEmpty(query)) {
                Toast.makeText(ScannerActivity.this, "Please enter Product ID, Barcode or Name", Toast.LENGTH_SHORT).show();
                return;
            }
            lookupProduct(query);
        });

        checkCameraPermission();
    }

    private void initViews() {
        previewView = findViewById(R.id.preview_view);
        tvCameraStatus = findViewById(R.id.tv_camera_status);
        etSearchQuery = findViewById(R.id.et_search_query);
        btnSearch = findViewById(R.id.btn_search);
        cardScanResult = findViewById(R.id.card_scan_result);

        tvResultBadge = findViewById(R.id.tv_result_status_badge);
        tvResultProductName = findViewById(R.id.tv_result_product_name);
        tvResultProductDetails = findViewById(R.id.tv_result_product_details);
        tvResultAdvice = findViewById(R.id.tv_result_advice);
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                bindCameraPreview(cameraProvider);
            } catch (ExecutionException | InterruptedException e) {
                if (tvCameraStatus != null) {
                    tvCameraStatus.setText("Camera initialization error.");
                }
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void bindCameraPreview(@NonNull ProcessCameraProvider cameraProvider) {
        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(previewView.getSurfaceProvider());

        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        imageAnalysis.setAnalyzer(cameraExecutor, this::processImageFrame);

        CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

        try {
            cameraProvider.unbindAll();
            cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);
            if (tvCameraStatus != null) {
                tvCameraStatus.setText("Point camera at barcode");
            }
        } catch (Exception e) {
            if (tvCameraStatus != null) {
                tvCameraStatus.setText("Camera preview failed.");
            }
        }
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void processImageFrame(ImageProxy imageProxy) {
        if (isProcessingFrame) {
            imageProxy.close();
            return;
        }

        if (imageProxy.getImage() == null) {
            imageProxy.close();
            return;
        }

        InputImage inputImage = InputImage.fromMediaImage(
                imageProxy.getImage(),
                imageProxy.getImageInfo().getRotationDegrees()
        );

        isProcessingFrame = true;

        barcodeScanner.process(inputImage)
                .addOnSuccessListener(barcodes -> {
                    if (barcodes != null && !barcodes.isEmpty()) {
                        for (Barcode barcode : barcodes) {
                            String rawValue = barcode.getRawValue();
                            if (!TextUtils.isEmpty(rawValue)) {
                                runOnUiThread(() -> {
                                    etSearchQuery.setText(rawValue);
                                    if (tvCameraStatus != null) {
                                        tvCameraStatus.setText("Scanned: " + rawValue);
                                    }
                                    lookupProduct(rawValue);
                                });
                                break;
                            }
                        }
                    }
                })
                .addOnCompleteListener(task -> {
                    imageProxy.close();
                    previewView.postDelayed(() -> isProcessingFrame = false, 1500);
                });
    }

    private void lookupProduct(String query) {
        SessionManager sessionManager = new SessionManager(this);
        String userEmail = sessionManager.getUserEmail();

        DatabaseHelper db = new DatabaseHelper(this);
        ExpiryItem item = db.findItemByQuery(userEmail, query);

        cardScanResult.setVisibility(View.VISIBLE);

        if (item == null) {
            tvResultBadge.setText("❌ PRODUCT NOT FOUND");
            tvResultBadge.setBackgroundColor(Color.parseColor("#757575"));
            tvResultProductName.setText("No Match Found");
            tvResultProductDetails.setText("Queried Code/ID: " + query);
            tvResultAdvice.setText("No product matching '" + query + "' was found in your account. Please add it via 'Add Item'.");
            return;
        }

        tvResultProductName.setText(item.getName() + " (Qty: " + item.getQuantity() + ")");
        tvResultProductDetails.setText("ID/Barcode: " + item.getBarcode() + " | Category: " + item.getCategory() + " | Expiry: " + item.getExpiryDate());

        if (item.isExpired()) {
            tvResultBadge.setText("🔴 EXPIRED");
            tvResultBadge.setBackgroundColor(Color.parseColor("#D32F2F"));
            tvResultAdvice.setText("⚠️ WARNING: This product has passed its expiry date (" + item.getExpiryDate() + "). DO NOT CONSUME OR USE!");
        } else if (item.isExpiringSoon()) {
            tvResultBadge.setText("🟡 EXPIRING SOON");
            tvResultBadge.setBackgroundColor(Color.parseColor("#F57C00"));
            tvResultAdvice.setText("⚠️ ATTENTION: This product expires in 7 days or less (" + item.getExpiryDate() + "). Please use soon!");
        } else {
            tvResultBadge.setText("🟢 FRESH & SAFE");
            tvResultBadge.setBackgroundColor(Color.parseColor("#388E3C"));
            tvResultAdvice.setText("✅ GOOD: This product is fresh and safe to use. Expires on " + item.getExpiryDate() + ".");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
        if (barcodeScanner != null) {
            barcodeScanner.close();
        }
    }
}
