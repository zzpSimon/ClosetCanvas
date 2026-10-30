package com.example.closetcanvas.ui.outfits;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.closetcanvas.R;
import com.example.closetcanvas.data.ClosetRepository;
import com.example.closetcanvas.data.entity.ClothingItem;
import com.example.closetcanvas.data.entity.Outfits;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.InputStream;
import java.util.List;

public class OutfitDetailActivity extends AppCompatActivity {

    public static final String EXTRA_OUTFIT_ID = "EXTRA_OUTFIT_ID";

    private ImageView ivImg1, ivImg2, ivImg3, ivImg4;
    private TextInputEditText etOutfitName, etOutfitNote;
    private ChipGroup chipGroupOccasions;
    private Chip chipAddCustom;

    private ClosetRepository repository;
    private Outfits currentOutfit;
    private int outfitId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outfit_detail);

        outfitId = getIntent().getIntExtra(EXTRA_OUTFIT_ID, -1);
        repository = ClosetRepository.getInstance(this);

        ivImg1 = findViewById(R.id.iv_outfit_detail_1);
        ivImg2 = findViewById(R.id.iv_outfit_detail_2);
        ivImg3 = findViewById(R.id.iv_outfit_detail_3);
        ivImg4 = findViewById(R.id.iv_outfit_detail_4);

        etOutfitName = findViewById(R.id.et_outfit_name);
        etOutfitNote = findViewById(R.id.et_outfit_note);
        chipGroupOccasions = findViewById(R.id.chip_group_occasions);
        chipAddCustom = findViewById(R.id.chip_add_custom);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_save_changes).setOnClickListener(v -> saveChanges());

        setupCustomOccasionHandler();
        loadOutfitDetails();
    }

    private void setupCustomOccasionHandler() {
        chipAddCustom.setOnClickListener(v -> {
            TextInputEditText customInput = new TextInputEditText(this);
            customInput.setHint("e.g. Party / Date Night");

            FrameLayout container = new FrameLayout(this);
            int padding = (int) (16 * getResources().getDisplayMetrics().density);
            container.setPadding(padding, padding / 2, padding, 0);
            container.addView(customInput);

            new MaterialAlertDialogBuilder(this)
                    .setTitle("New Occasion Tag")
                    .setView(container)
                    .setPositiveButton("Add", (d, which) -> {
                        String newOccasion = customInput.getText() != null ? customInput.getText().toString().trim() : "";
                        if (!newOccasion.isEmpty()) {
                            Chip newChip = new Chip(this);
                            newChip.setText(newOccasion);
                            newChip.setCheckable(true);
                            newChip.setChecked(true);
                            chipGroupOccasions.addView(newChip, chipGroupOccasions.getChildCount() - 1);
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void loadOutfitDetails() {
        if (outfitId == -1) {
            Toast.makeText(this, "Invalid outfit", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        repository.getOutfitById(outfitId, outfit -> {
            if (outfit != null) {
                currentOutfit = outfit;
                etOutfitName.setText(outfit.getOutfitTitle());
                etOutfitNote.setText(outfit.getNotes());

                selectOccasionChip(outfit.getOccasionTag());

                repository.getClothingItemsForOutfit(outfitId, items -> loadCollageImages(items));
            } else {
                Toast.makeText(this, "Outfit not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void selectOccasionChip(String occasionTag) {
        if (occasionTag == null || occasionTag.isEmpty()) return;

        boolean found = false;
        for (int i = 0; i < chipGroupOccasions.getChildCount(); i++) {
            View child = chipGroupOccasions.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                if (occasionTag.equalsIgnoreCase(chip.getText().toString())) {
                    chip.setChecked(true);
                    found = true;
                    break;
                }
            }
        }

        if (!found) {
            Chip customChip = new Chip(this);
            customChip.setText(occasionTag);
            customChip.setCheckable(true);
            customChip.setChecked(true);
            chipGroupOccasions.addView(customChip, chipGroupOccasions.getChildCount() - 1);
        }
    }

    private ClothingItem[] organizeItemsIntoSlots(List<ClothingItem> items) {
        ClothingItem[] slots = new ClothingItem[4];
        if (items == null) return slots;

        for (ClothingItem item : items) {
            String cat = item.getCategory() != null ? item.getCategory().toLowerCase() : "";
            if (cat.contains("top") || cat.contains("dress")) {
                if (slots[0] == null) slots[0] = item;
            } else if (cat.contains("bottom") || cat.contains("pant") || cat.contains("jean") || cat.contains("skirt")) {
                if (slots[2] == null) slots[2] = item;
            } else if (cat.contains("shoe") || cat.contains("boot") || cat.contains("sneaker")) {
                if (slots[3] == null) slots[3] = item;
            } else if (cat.contains("access")) {
                if (slots[1] == null) slots[1] = item;
            } else {
                if (slots[0] == null) slots[0] = item;
                else if (slots[2] == null) slots[2] = item;
                else if (slots[3] == null) slots[3] = item;
                else if (slots[1] == null) slots[1] = item;
            }
        }
        return slots;
    }

    private void loadCollageImages(List<ClothingItem> items) {
        ClothingItem[] slots = organizeItemsIntoSlots(items);
        ImageView[] imageViews = new ImageView[]{ivImg1, ivImg2, ivImg3, ivImg4};
        for (int i = 0; i < imageViews.length; i++) {
            if (slots[i] != null) {
                loadImage(imageViews[i], slots[i].getImagePath());
            } else {
                imageViews[i].setImageDrawable(null);
            }
        }
    }

    private static void loadImage(ImageView imageView, String path) {
        if (path == null || path.isEmpty()) {
            imageView.setImageDrawable(null);
            return;
        }
        Context context = imageView.getContext();
        try {
            if (path.startsWith("wardrobe/")) {
                try (InputStream is = context.getAssets().open(path)) {
                    Bitmap bitmap = BitmapFactory.decodeStream(is);
                    imageView.setImageBitmap(bitmap);
                }
            } else {
                File file = new File(path);
                if (file.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                    imageView.setImageBitmap(bitmap);
                } else {
                    imageView.setImageURI(Uri.parse(path));
                }
            }
        } catch (Exception e) {
            imageView.setImageDrawable(null);
        }
    }

    private void saveChanges() {
        if (currentOutfit == null) return;

        String title = etOutfitName.getText() != null ? etOutfitName.getText().toString().trim() : "";
        String note = etOutfitNote.getText() != null ? etOutfitNote.getText().toString().trim() : "";

        if (title.isEmpty()) {
            Toast.makeText(this, "Outfit name cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        String occasion = "Casual";
        int checkedChipId = chipGroupOccasions.getCheckedChipId();
        if (checkedChipId != View.NO_ID) {
            Chip checkedChip = findViewById(checkedChipId);
            if (checkedChip != null && checkedChip.getText() != null) {
                occasion = checkedChip.getText().toString();
            }
        }

        currentOutfit.setOutfitTitle(title);
        currentOutfit.setOccasionTag(occasion);
        currentOutfit.setNotes(note);

        repository.updateOutfit(currentOutfit, () -> {
            setResult(RESULT_OK);
            finish();
        });
    }
}
