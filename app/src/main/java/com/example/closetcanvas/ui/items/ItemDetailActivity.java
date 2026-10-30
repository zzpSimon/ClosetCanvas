package com.example.closetcanvas.ui.items;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.closetcanvas.R;
import com.example.closetcanvas.data.ClosetRepository;
import com.example.closetcanvas.data.StyleSelectionManager;
import com.example.closetcanvas.data.entity.ClothingItem;
import com.example.closetcanvas.data.entity.Homes;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ItemDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "EXTRA_ITEM_ID";

    private ImageView ivDetailImage;
    private TextInputEditText etItemName;
    private MaterialAutoCompleteTextView actvCategory;
    private MaterialAutoCompleteTextView actvClosetLocation;
    private MaterialButton btnAddToStyle;

    private ClosetRepository repository;
    private StyleSelectionManager styleManager;
    private ClothingItem currentItem;
    private int itemId = -1;

    private List<Homes> availableHomes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        itemId = getIntent().getIntExtra(EXTRA_ITEM_ID, -1);
        repository = ClosetRepository.getInstance(this);
        styleManager = StyleSelectionManager.getInstance();

        ivDetailImage = findViewById(R.id.iv_detail_image);
        etItemName = findViewById(R.id.et_item_name);
        actvCategory = findViewById(R.id.actv_category);
        actvClosetLocation = findViewById(R.id.actv_closet_location);
        btnAddToStyle = findViewById(R.id.btn_add_to_style);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_save_changes).setOnClickListener(v -> saveChanges());

        setupCategoryDropdown();
        loadAvailableHomes();
        loadItemDetails();
    }

    private void setupCategoryDropdown() {
        List<String> categories = new ArrayList<>();
        categories.add("Tops");
        categories.add("Bottoms");
        categories.add("Shoes");
        categories.add("Dresses");
        categories.add("Accessories");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        actvCategory.setAdapter(adapter);
    }

    private void loadAvailableHomes() {
        repository.getAllHomes(homes -> {
            availableHomes = homes != null ? homes : new ArrayList<>();
            List<String> homeNames = new ArrayList<>();
            for (Homes home : availableHomes) {
                homeNames.add(home.getName());
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, homeNames);
            actvClosetLocation.setAdapter(adapter);

            if (currentItem != null) {
                updateSelectedHomeDropdown();
            }
        });
    }

    private void updateSelectedHomeDropdown() {
        if (currentItem == null || availableHomes.isEmpty()) return;
        for (Homes home : availableHomes) {
            if (home.getId() == currentItem.getHomeId()) {
                actvClosetLocation.setText(home.getName(), false);
                break;
            }
        }
    }

    private void loadItemDetails() {
        if (itemId == -1) {
            Toast.makeText(this, "Invalid item", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        repository.getAllClothingItems(allItems -> {
            if (allItems != null) {
                for (ClothingItem item : allItems) {
                    if (item.getId() == itemId) {
                        currentItem = item;
                        break;
                    }
                }
            }

            if (currentItem != null) {
                etItemName.setText(currentItem.getName());
                actvCategory.setText(currentItem.getCategory(), false);
                loadClothingImage(ivDetailImage, currentItem.getImagePath());

                updateSelectedHomeDropdown();
                updateAddToStyleButtonState();
            } else {
                Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void updateAddToStyleButtonState() {
        if (currentItem == null) return;

        boolean inWardrobe = styleManager.containsInWardrobe(currentItem);
        if (inWardrobe) {
            btnAddToStyle.setText("In Style Wardrobe ✓");
            btnAddToStyle.setOnClickListener(v -> {
                styleManager.removeWardrobeItem(currentItem);
                updateAddToStyleButtonState();
            });
        } else {
            btnAddToStyle.setText(R.string.add_to_style);
            btnAddToStyle.setOnClickListener(v -> {
                styleManager.addWardrobeItem(currentItem);
                setResult(RESULT_OK);
                finish();
            });
        }
    }

    private void loadClothingImage(ImageView imageView, String path) {
        if (path == null || path.isEmpty()) return;
        try {
            if (path.startsWith("wardrobe/")) {
                try (InputStream is = getAssets().open(path)) {
                    Bitmap bitmap = BitmapFactory.decodeStream(is);
                    imageView.setImageBitmap(bitmap);
                }
            } else {
                File file = new File(path);
                if (file.exists()) {
                    imageView.setImageURI(Uri.fromFile(file));
                } else {
                    imageView.setImageURI(Uri.parse(path));
                }
            }
        } catch (Exception e) {
            imageView.setImageDrawable(null);
        }
    }

    private void saveChanges() {
        if (currentItem == null) return;

        String name = etItemName.getText() != null ? etItemName.getText().toString().trim() : "";
        String category = actvCategory.getText() != null ? actvCategory.getText().toString().trim() : "";
        String selectedHomeName = actvClosetLocation.getText() != null ? actvClosetLocation.getText().toString().trim() : "";

        if (name.isEmpty()) {
            Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        currentItem.setName(name);
        currentItem.setCategory(category);

        // Update homeId if user changed closet location
        if (!selectedHomeName.isEmpty()) {
            for (Homes home : availableHomes) {
                if (home.getName().equalsIgnoreCase(selectedHomeName)) {
                    currentItem.setHomeId(home.getId());
                    break;
                }
            }
        }

        repository.updateClothingItem(currentItem, () -> {
            setResult(RESULT_OK);
            finish();
        });
    }
}
