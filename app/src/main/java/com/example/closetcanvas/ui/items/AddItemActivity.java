package com.example.closetcanvas.ui.items;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.exifinterface.media.ExifInterface;

import com.example.closetcanvas.R;
import com.example.closetcanvas.data.ClosetRepository;
import com.example.closetcanvas.data.entity.ClothingItem;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation;
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenter;
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class AddItemActivity extends AppCompatActivity {

    private static final String TAG = "AddItemActivity";
    public static final String EXTRA_HOME_ID = "EXTRA_HOME_ID";

    private ImageView ivPreview;
    private TextInputEditText etItemName;
    private MaterialAutoCompleteTextView actvCategory;
    private View layoutLoading;
    private MaterialButton btnToggleBg;

    private ClosetRepository repository;
    private int homeId = -1;
    private String savedImagePath = null;

    private Bitmap originalBitmap = null;
    private Bitmap cutoutBitmap = null;
    private boolean isCutoutActive = false;

    private SubjectSegmenter subjectSegmenter;
    private ActivityResultLauncher<String> getContentLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        homeId = getIntent().getIntExtra(EXTRA_HOME_ID, -1);
        repository = ClosetRepository.getInstance(this);

        ivPreview = findViewById(R.id.iv_preview);
        etItemName = findViewById(R.id.et_item_name);
        actvCategory = findViewById(R.id.actv_category);
        layoutLoading = findViewById(R.id.layout_loading);
        btnToggleBg = findViewById(R.id.btn_toggle_bg);

        SubjectSegmenterOptions options = new SubjectSegmenterOptions.Builder()
                .enableForegroundBitmap()
                .build();
        subjectSegmenter = SubjectSegmentation.getClient(options);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        btnToggleBg.setOnClickListener(v -> toggleCutoutMode());

        getContentLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        processSelectedImage(uri);
                    }
                }
        );

        View.OnClickListener pickPhotoListener = v -> getContentLauncher.launch("image/*");
        findViewById(R.id.card_image_picker).setOnClickListener(pickPhotoListener);
        findViewById(R.id.fab_select_photo).setOnClickListener(pickPhotoListener);

        setupCategoryDropdown();

        findViewById(R.id.btn_save_item).setOnClickListener(v -> saveItem());
    }

    private void setupCategoryDropdown() {
        List<String> categories = new ArrayList<>();
        try {
            String[] entries = getAssets().list("wardrobe");
            if (entries != null) {
                for (String entry : entries) {
                    if (!entry.contains(".")) {
                        categories.add(entry);
                    }
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Error listing wardrobe assets", e);
        }

        if (categories.isEmpty()) {
            categories.add("Tops");
            categories.add("Bottoms");
            categories.add("Shoes");
            categories.add("Dresses");
            categories.add("Accessories");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        actvCategory.setAdapter(adapter);

        if (!categories.isEmpty()) {
            actvCategory.setText(categories.get(0), false);
        }
    }

    private void processSelectedImage(Uri uri) {
        Executors.newSingleThreadExecutor().execute(() -> {
            originalBitmap = getOrientedBitmap(uri);
            if (originalBitmap == null) {
                runOnUiThread(() -> Toast.makeText(this, "Failed to load selected photo", Toast.LENGTH_SHORT).show());
                return;
            }

            saveBitmapToStorage(originalBitmap);

            runOnUiThread(() -> {
                ivPreview.setImageBitmap(originalBitmap);
                ivPreview.setPadding(0, 0, 0, 0);
                btnToggleBg.setVisibility(View.GONE);
                layoutLoading.setVisibility(View.VISIBLE);

                InputImage image = InputImage.fromBitmap(originalBitmap, 0);
                subjectSegmenter.process(image)
                        .addOnSuccessListener(result -> {
                            layoutLoading.setVisibility(View.GONE);
                            Bitmap fg = result.getForegroundBitmap();
                            if (fg != null) {
                                cutoutBitmap = trimTransparentBorders(fg);
                                isCutoutActive = true;
                                updatePreviewAndToggleState();
                            } else {
                                btnToggleBg.setVisibility(View.GONE);
                            }
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Subject segmentation failed", e);
                            layoutLoading.setVisibility(View.GONE);
                            btnToggleBg.setVisibility(View.GONE);
                        });
            });
        });
    }

    private void toggleCutoutMode() {
        if (cutoutBitmap == null) return;
        isCutoutActive = !isCutoutActive;
        updatePreviewAndToggleState();
    }

    private void updatePreviewAndToggleState() {
        btnToggleBg.setVisibility(View.VISIBLE);
        if (isCutoutActive && cutoutBitmap != null) {
            btnToggleBg.setText(R.string.cutout_on);
            ivPreview.setImageBitmap(cutoutBitmap);
            saveBitmapToStorageAsync(cutoutBitmap);
        } else if (originalBitmap != null) {
            btnToggleBg.setText(R.string.cutout_off);
            ivPreview.setImageBitmap(originalBitmap);
            saveBitmapToStorageAsync(originalBitmap);
        }
    }

    private Bitmap getOrientedBitmap(Uri uri) {
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            if (is == null) return null;
            Bitmap bitmap = BitmapFactory.decodeStream(is);
            if (bitmap == null) return null;

            try (InputStream isExif = getContentResolver().openInputStream(uri)) {
                if (isExif != null) {
                    ExifInterface exif = new ExifInterface(isExif);
                    int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                    int rotationDegrees = getRotationDegrees(orientation);

                    if (rotationDegrees != 0) {
                        Matrix matrix = new Matrix();
                        matrix.postRotate(rotationDegrees);
                        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
                    }
                }
            }
            return bitmap;
        } catch (Exception e) {
            Log.e(TAG, "Error decoding oriented bitmap", e);
            return null;
        }
    }

    private int getRotationDegrees(int orientation) {
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90: return 90;
            case ExifInterface.ORIENTATION_ROTATE_180: return 180;
            case ExifInterface.ORIENTATION_ROTATE_270: return 270;
            default: return 0;
        }
    }

    private static Bitmap trimTransparentBorders(Bitmap src) {
        if (src == null) return null;
        int width = src.getWidth();
        int height = src.getHeight();

        int[] pixels = new int[width * height];
        src.getPixels(pixels, 0, width, 0, 0, width, height);

        int minX = width, minY = height, maxX = -1, maxY = -1;

        for (int y = 0; y < height; y++) {
            int rowOffset = y * width;
            for (int x = 0; x < width; x++) {
                int alpha = (pixels[rowOffset + x] >>> 24);
                if (alpha > 15) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (maxX < minX || maxY < minY) {
            return src;
        }

        int padding = 4;
        minX = Math.max(0, minX - padding);
        minY = Math.max(0, minY - padding);
        maxX = Math.min(width - 1, maxX + padding);
        maxY = Math.min(height - 1, maxY + padding);

        int croppedWidth = maxX - minX + 1;
        int croppedHeight = maxY - minY + 1;

        if (minX == 0 && minY == 0 && croppedWidth == width && croppedHeight == height) {
            return src;
        }

        return Bitmap.createBitmap(src, minX, minY, croppedWidth, croppedHeight);
    }

    private void saveBitmapToStorageAsync(Bitmap bitmap) {
        Executors.newSingleThreadExecutor().execute(() -> saveBitmapToStorage(bitmap));
    }

    private void saveBitmapToStorage(Bitmap bitmap) {
        try {
            File imagesDir = new File(getFilesDir(), "clothing_images");
            if (!imagesDir.exists()) {
                imagesDir.mkdirs();
            }

            File destFile = new File(imagesDir, "item_" + System.currentTimeMillis() + ".png");
            try (FileOutputStream out = new FileOutputStream(destFile)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
            savedImagePath = destFile.getAbsolutePath();
        } catch (Exception e) {
            Log.e(TAG, "Failed to save bitmap to storage", e);
        }
    }

    private void saveItem() {
        String name = etItemName.getText() != null ? etItemName.getText().toString().trim() : "";
        String category = actvCategory.getText() != null ? actvCategory.getText().toString().trim() : "";

        if (savedImagePath == null) {
            Toast.makeText(this, "Please select a photo of the clothing item", Toast.LENGTH_SHORT).show();
            return;
        }

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter an item name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (category.isEmpty()) {
            category = "Tops";
        }

        ClothingItem newItem = new ClothingItem(name, category, savedImagePath, homeId);
        repository.insertClothingItem(newItem, () -> {
            setResult(RESULT_OK);
            finish();
        });
    }
}
