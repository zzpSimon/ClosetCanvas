package com.example.closetcanvas.ui.homes;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.closetcanvas.R;
import com.example.closetcanvas.data.ClosetRepository;
import com.example.closetcanvas.data.entity.ClothingItem;
import com.example.closetcanvas.ui.items.AddItemActivity;
import com.example.closetcanvas.ui.items.ItemDetailActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ClosetDetailActivity extends AppCompatActivity {

    private CategorySectionAdapter adapter;
    private ClosetRepository repository;
    private MaterialToolbar toolbar;
    private TextView tvEmptyState;
    private TextInputEditText etSearch;

    private int homeId = -1;
    private String homeName = "Closet";
    private String selectedCategory = null;
    private List<ClothingItem> currentClosetItems = new ArrayList<>();

    private boolean isSelectionMode = false;
    private final Set<Integer> selectedItemIds = new HashSet<>();

    private ActivityResultLauncher<Intent> addItemLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_closet_detail);

        homeId = getIntent().getIntExtra("EXTRA_HOME_ID", -1);
        String name = getIntent().getStringExtra("EXTRA_HOME_NAME");
        if (name != null) homeName = name;

        toolbar = findViewById(R.id.toolbar_detail);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        etSearch = findViewById(R.id.et_search_closet);
        RecyclerView recyclerView = findViewById(R.id.rv_clothing);
        ChipGroup chipGroup = findViewById(R.id.chip_group_categories);

        toolbar.setTitle(homeName);
        toolbar.setNavigationOnClickListener(v -> finish());

        addItemLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        loadClothes();
                    }
                }
        );

        setupToolbarMenu();

        adapter = new CategorySectionAdapter(this::onClothingItemClicked);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        repository = ClosetRepository.getInstance(this);

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterAndDisplayClothes();
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedCategory = null;
            } else {
                int id = checkedIds.get(0);
                Chip chip = findViewById(id);
                if (chip != null && chip.getText() != null) {
                    String text = chip.getText().toString();
                    if ("All".equalsIgnoreCase(text)) {
                        selectedCategory = null;
                    } else {
                        selectedCategory = text;
                    }
                }
            }
            filterAndDisplayClothes();
        });

        loadClothes();
    }

    private void setupToolbarMenu() {
        toolbar.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_add) {
                openAddItemActivity();
                return true;
            } else if (itemId == R.id.action_select_mode) {
                enterSelectionMode();
                return true;
            } else if (itemId == R.id.action_cancel_select) {
                exitSelectionMode();
                return true;
            } else if (itemId == R.id.action_delete_selected) {
                confirmDeleteSelectedItems();
                return true;
            }
            return false;
        });
    }

    private void enterSelectionMode() {
        isSelectionMode = true;
        selectedItemIds.clear();

        Menu menu = toolbar.getMenu();
        if (menu != null) {
            MenuItem actionAdd = menu.findItem(R.id.action_add);
            MenuItem actionSelect = menu.findItem(R.id.action_select_mode);
            MenuItem actionDelete = menu.findItem(R.id.action_delete_selected);
            MenuItem actionCancel = menu.findItem(R.id.action_cancel_select);

            if (actionAdd != null) actionAdd.setVisible(false);
            if (actionSelect != null) actionSelect.setVisible(false);
            if (actionDelete != null) actionDelete.setVisible(true);
            if (actionCancel != null) actionCancel.setVisible(true);
        }

        updateSelectionTitle();
        adapter.setSelectionMode(true, selectedItemIds);
    }

    private void exitSelectionMode() {
        isSelectionMode = false;
        selectedItemIds.clear();

        Menu menu = toolbar.getMenu();
        if (menu != null) {
            MenuItem actionAdd = menu.findItem(R.id.action_add);
            MenuItem actionSelect = menu.findItem(R.id.action_select_mode);
            MenuItem actionDelete = menu.findItem(R.id.action_delete_selected);
            MenuItem actionCancel = menu.findItem(R.id.action_cancel_select);

            if (actionAdd != null) actionAdd.setVisible(true);
            if (actionSelect != null) actionSelect.setVisible(true);
            if (actionDelete != null) actionDelete.setVisible(false);
            if (actionCancel != null) actionCancel.setVisible(false);
        }

        toolbar.setTitle(homeName);
        adapter.setSelectionMode(false, selectedItemIds);
    }

    private void updateSelectionTitle() {
        toolbar.setTitle(selectedItemIds.size() + " Selected");
    }

    private void onClothingItemClicked(ClothingItem item) {
        if (item == null) return;
        if (isSelectionMode) {
            if (selectedItemIds.contains(item.getId())) {
                selectedItemIds.remove(item.getId());
            } else {
                selectedItemIds.add(item.getId());
            }
            updateSelectionTitle();
            adapter.setSelectionMode(true, selectedItemIds);
        } else {
            openItemDetailActivity(item);
        }
    }

    private void confirmDeleteSelectedItems() {
        if (selectedItemIds.isEmpty()) {
            Toast.makeText(this, "Select items to delete", Toast.LENGTH_SHORT).show();
            return;
        }

        int count = selectedItemIds.size();
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete " + count + " items?")
                .setMessage("Are you sure you want to permanently delete " + count + " selected clothing items?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    List<ClothingItem> itemsToDelete = new ArrayList<>();
                    for (ClothingItem item : currentClosetItems) {
                        if (selectedItemIds.contains(item.getId())) {
                            itemsToDelete.add(item);
                        }
                    }
                    repository.deleteClothingItems(itemsToDelete, () -> {
                        exitSelectionMode();
                        loadClothes();
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadClothes();
    }

    private void openAddItemActivity() {
        Intent intent = new Intent(this, AddItemActivity.class);
        intent.putExtra(AddItemActivity.EXTRA_HOME_ID, homeId);
        addItemLauncher.launch(intent);
    }

    private void openItemDetailActivity(ClothingItem item) {
        if (item == null) return;
        Intent intent = new Intent(this, ItemDetailActivity.class);
        intent.putExtra(ItemDetailActivity.EXTRA_ITEM_ID, item.getId());
        startActivity(intent);
    }

    private void loadClothes() {
        repository.getItemsByHome(homeId, items -> {
            currentClosetItems = items != null ? new ArrayList<>(items) : new ArrayList<>();
            filterAndDisplayClothes();
        });
    }

    private void filterAndDisplayClothes() {
        String query = etSearch != null && etSearch.getText() != null ?
                etSearch.getText().toString().trim().toLowerCase() : "";

        List<ClothingItem> filtered = new ArrayList<>();
        for (ClothingItem item : currentClosetItems) {
            String name = item.getName() != null ? item.getName().toLowerCase() : "";
            String category = item.getCategory() != null ? item.getCategory().toLowerCase() : "";

            boolean matchesQuery = query.isEmpty() || name.contains(query) || category.contains(query);

            boolean matchesCategory = selectedCategory == null || "All".equalsIgnoreCase(selectedCategory);
            if (!matchesCategory) {
                String target = selectedCategory.toLowerCase();
                if (target.contains("top")) matchesCategory = category.contains("top") || category.contains("shirt") || category.contains("tee");
                else if (target.contains("bottom")) matchesCategory = category.contains("bottom") || category.contains("pant") || category.contains("jean") || category.contains("skirt");
                else if (target.contains("dress")) matchesCategory = category.contains("dress") || category.contains("gown");
                else if (target.contains("shoe")) matchesCategory = category.contains("shoe") || category.contains("boot") || category.contains("sneaker");
                else if (target.contains("access")) matchesCategory = category.contains("access") || category.contains("bag") || category.contains("hat");
                else matchesCategory = category.equalsIgnoreCase(target);
            }

            if (matchesQuery && matchesCategory) {
                filtered.add(item);
            }
        }

        buildAndDisplayCategorySections(filtered);
    }

    private void buildAndDisplayCategorySections(List<ClothingItem> items) {
        if (items == null || items.isEmpty()) {
            adapter.setSections(new ArrayList<>());
            if (selectedCategory != null) {
                tvEmptyState.setText("No " + selectedCategory.toLowerCase() + " found.\nTap '+' to add one.");
            } else {
                tvEmptyState.setText("No clothing items found.\nTap '+' to add one.");
            }
            tvEmptyState.setVisibility(View.VISIBLE);
            return;
        }

        tvEmptyState.setVisibility(View.GONE);

        Map<String, List<ClothingItem>> categoryMap = new LinkedHashMap<>();

        for (ClothingItem item : items) {
            String cat = getNormalizedCategoryName(item.getCategory());
            List<ClothingItem> list = categoryMap.computeIfAbsent(cat, k -> new ArrayList<>());
            list.add(item);
        }

        List<CategorySectionAdapter.CategorySection> sections = new ArrayList<>();
        for (Map.Entry<String, List<ClothingItem>> entry : categoryMap.entrySet()) {
            String categoryName = entry.getKey();
            String icon = getCategoryIcon(categoryName);
            sections.add(new CategorySectionAdapter.CategorySection(categoryName, icon, entry.getValue()));
        }

        adapter.setSections(sections);
        adapter.setSelectionMode(isSelectionMode, selectedItemIds);
    }

    private String getNormalizedCategoryName(String rawCategory) {
        if (rawCategory == null) return "Accessories";
        String lower = rawCategory.toLowerCase();
        if (lower.contains("top") || lower.contains("shirt") || lower.contains("tee")) return "Tops";
        if (lower.contains("bottom") || lower.contains("pant") || lower.contains("jean") || lower.contains("skirt")) return "Bottoms";
        if (lower.contains("dress") || lower.contains("gown")) return "Dresses";
        if (lower.contains("shoe") || lower.contains("boot") || lower.contains("sneaker")) return "Shoes";
        return "Accessories";
    }

    private String getCategoryIcon(String category) {
        switch (category) {
            case "Tops": return "👔";
            case "Bottoms": return "👖";
            case "Dresses": return "👗";
            case "Shoes": return "👟";
            default: return "👜";
        }
    }
}
