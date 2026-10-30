package com.example.closetcanvas.ui.style;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.closetcanvas.R;
import com.example.closetcanvas.data.ClosetRepository;
import com.example.closetcanvas.data.StyleSelectionManager;
import com.example.closetcanvas.data.entity.ClothingItem;
import com.example.closetcanvas.data.entity.Outfits;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class StyleFragment extends Fragment {

    private ImageView ivSlotTop, ivSlotBottom, ivSlotAccessory, ivSlotShoes;
    private TextView tvSlotTopPlaceholder, tvSlotBottomPlaceholder, tvSlotAccessoryPlaceholder, tvSlotShoesPlaceholder;
    private View btnRemoveTop, btnRemoveBottom, btnRemoveAccessory, btnRemoveShoes;

    private RecyclerView rvWardrobeItems;
    private WardrobeSmallAdapter wardrobeAdapter;

    private ClosetRepository repository;
    private StyleSelectionManager styleManager;

    private ClothingItem topOrDressItem = null;
    private ClothingItem bottomItem = null;
    private ClothingItem accessoryItem = null;
    private ClothingItem shoesItem = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_style, container, false);

        repository = ClosetRepository.getInstance(requireContext());
        styleManager = StyleSelectionManager.getInstance();

        // 4 Quadrant Slot Views inside single white canvas
        ivSlotTop = root.findViewById(R.id.iv_slot_top);
        tvSlotTopPlaceholder = root.findViewById(R.id.tv_slot_top_placeholder);
        btnRemoveTop = root.findViewById(R.id.btn_remove_top);

        ivSlotAccessory = root.findViewById(R.id.iv_slot_accessory);
        tvSlotAccessoryPlaceholder = root.findViewById(R.id.tv_slot_accessory_placeholder);
        btnRemoveAccessory = root.findViewById(R.id.btn_remove_accessory);

        ivSlotBottom = root.findViewById(R.id.iv_slot_bottom);
        tvSlotBottomPlaceholder = root.findViewById(R.id.tv_slot_bottom_placeholder);
        btnRemoveBottom = root.findViewById(R.id.btn_remove_bottom);

        ivSlotShoes = root.findViewById(R.id.iv_slot_shoes);
        tvSlotShoesPlaceholder = root.findViewById(R.id.tv_slot_shoes_placeholder);
        btnRemoveShoes = root.findViewById(R.id.btn_remove_shoes);

        rvWardrobeItems = root.findViewById(R.id.rv_wardrobe_items);

        setupSlotListeners();
        setupAdapters();

        root.findViewById(R.id.btn_clear_canvas).setOnClickListener(v -> {
            styleManager.clearCanvas();
            refreshUI();
        });

        root.findViewById(R.id.btn_save_outfit).setOnClickListener(v -> showSaveOutfitDialog());

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshUI();
    }

    private void setupSlotListeners() {
        View.OnClickListener removeTopListener = v -> {
            if (topOrDressItem != null) {
                styleManager.removeCanvasItem(topOrDressItem);
                refreshUI();
            }
        };
        btnRemoveTop.setOnClickListener(removeTopListener);
        ivSlotTop.setOnClickListener(removeTopListener);

        View.OnClickListener removeBottomListener = v -> {
            if (bottomItem != null) {
                styleManager.removeCanvasItem(bottomItem);
                refreshUI();
            }
        };
        btnRemoveBottom.setOnClickListener(removeBottomListener);
        ivSlotBottom.setOnClickListener(removeBottomListener);

        View.OnClickListener removeAccessoryListener = v -> {
            if (accessoryItem != null) {
                styleManager.removeCanvasItem(accessoryItem);
                refreshUI();
            }
        };
        btnRemoveAccessory.setOnClickListener(removeAccessoryListener);
        ivSlotAccessory.setOnClickListener(removeAccessoryListener);

        View.OnClickListener removeShoesListener = v -> {
            if (shoesItem != null) {
                styleManager.removeCanvasItem(shoesItem);
                refreshUI();
            }
        };
        btnRemoveShoes.setOnClickListener(removeShoesListener);
        ivSlotShoes.setOnClickListener(removeShoesListener);
    }

    private void setupAdapters() {
        wardrobeAdapter = new WardrobeSmallAdapter(
                this::tryAddWardrobeItemToCanvas,
                this::removeWardrobeItemFromStyle
        );
        rvWardrobeItems.setAdapter(wardrobeAdapter);
    }

    private void removeWardrobeItemFromStyle(ClothingItem item) {
        if (item == null) return;
        styleManager.removeWardrobeItem(item);
        refreshUI();
    }

    private void tryAddWardrobeItemToCanvas(ClothingItem item) {
        if (item == null) return;

        // Toggle OFF: If item is ALREADY placed on canvas, clicking it again removes it
        if (styleManager.containsInCanvas(item)) {
            styleManager.removeCanvasItem(item);
            refreshUI();
            return;
        }

        if (styleManager.isFromDifferentCloset(item)) {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.confirm_cross_closet_title)
                    .setMessage(R.string.confirm_cross_closet_msg)
                    .setPositiveButton("Add Anyway", (dialog, which) -> {
                        styleManager.addCanvasItem(item);
                        refreshUI();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        } else {
            styleManager.addCanvasItem(item);
            refreshUI();
        }
    }

    private void refreshUI() {
        List<ClothingItem> canvasItems = styleManager.getCanvasBoardItems();

        topOrDressItem = null;
        bottomItem = null;
        accessoryItem = null;
        shoesItem = null;

        for (ClothingItem item : canvasItems) {
            String cat = item.getCategory() != null ? item.getCategory().toLowerCase() : "";
            if (cat.contains("top") || cat.contains("dress")) {
                topOrDressItem = item;
            } else if (cat.contains("bottom") || cat.contains("pant") || cat.contains("jean") || cat.contains("skirt")) {
                bottomItem = item;
            } else if (cat.contains("shoe") || cat.contains("boot") || cat.contains("sneaker")) {
                shoesItem = item;
            } else if (cat.contains("access")) {
                accessoryItem = item;
            } else {
                if (topOrDressItem == null) topOrDressItem = item;
                else if (bottomItem == null) bottomItem = item;
                else if (shoesItem == null) shoesItem = item;
                else if (accessoryItem == null) accessoryItem = item;
            }
        }

        // Render Top / Dress slot
        renderSlot(topOrDressItem, ivSlotTop, tvSlotTopPlaceholder, btnRemoveTop, "Tops / Dresses");

        // Render Bottom slot
        if (topOrDressItem != null && "dresses".equalsIgnoreCase(topOrDressItem.getCategory()) && bottomItem == null) {
            ivSlotBottom.setImageDrawable(null);
            tvSlotBottomPlaceholder.setText("Full Outfit (Dress)");
            tvSlotBottomPlaceholder.setVisibility(View.VISIBLE);
            btnRemoveBottom.setVisibility(View.GONE);
        } else {
            renderSlot(bottomItem, ivSlotBottom, tvSlotBottomPlaceholder, btnRemoveBottom, "Bottoms");
        }

        // Render Accessories slot
        renderSlot(accessoryItem, ivSlotAccessory, tvSlotAccessoryPlaceholder, btnRemoveAccessory, "Accessories");

        // Render Shoes slot
        renderSlot(shoesItem, ivSlotShoes, tvSlotShoesPlaceholder, btnRemoveShoes, "Shoes");

        // Render Wardrobe list
        if (!styleManager.isInitialized()) {
            repository.getAllClothingItems(allItems -> {
                styleManager.initWardrobeItems(allItems);
                List<ClothingItem> wardrobeItems = styleManager.getStyledWardrobeItems();
                wardrobeAdapter.setItems(wardrobeItems, canvasItems);
            });
        } else {
            List<ClothingItem> wardrobeItems = styleManager.getStyledWardrobeItems();
            wardrobeAdapter.setItems(wardrobeItems, canvasItems);
        }
    }

    private void renderSlot(ClothingItem item, ImageView iv, TextView tvPlaceholder, View btnRemove, String defaultLabel) {
        if (item != null) {
            loadImage(iv, item.getImagePath());
            tvPlaceholder.setVisibility(View.GONE);
            btnRemove.setVisibility(View.VISIBLE);
        } else {
            iv.setImageDrawable(null);
            tvPlaceholder.setText(defaultLabel);
            tvPlaceholder.setVisibility(View.VISIBLE);
            btnRemove.setVisibility(View.GONE);
        }
    }

    private void showSaveOutfitDialog() {
        List<ClothingItem> selectedItems = styleManager.getCanvasBoardItems();
        if (selectedItems.isEmpty()) {
            Toast.makeText(getContext(), "Add at least one clothing item to the canvas to save an outfit", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_save_outfit, null);
        TextInputEditText etName = dialogView.findViewById(R.id.et_outfit_name);
        TextInputEditText etNote = dialogView.findViewById(R.id.et_outfit_note);
        com.google.android.material.chip.ChipGroup chipGroup = dialogView.findViewById(R.id.chip_group_occasions);
        com.google.android.material.chip.Chip chipAddCustom = dialogView.findViewById(R.id.chip_add_custom);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .create();

        chipAddCustom.setOnClickListener(v -> {
            TextInputEditText customInput = new TextInputEditText(requireContext());
            customInput.setHint("e.g. Party / Date Night");

            FrameLayout container = new FrameLayout(requireContext());
            int padding = (int) (16 * getResources().getDisplayMetrics().density);
            container.setPadding(padding, padding / 2, padding, 0);
            container.addView(customInput);

            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("New Occasion Tag")
                    .setView(container)
                    .setPositiveButton("Add", (d, which) -> {
                        String newOccasion = customInput.getText() != null ? customInput.getText().toString().trim() : "";
                        if (!newOccasion.isEmpty()) {
                            com.google.android.material.chip.Chip newChip = new com.google.android.material.chip.Chip(requireContext());
                            newChip.setText(newOccasion);
                            newChip.setCheckable(true);
                            newChip.setChecked(true);
                            chipGroup.addView(newChip, chipGroup.getChildCount() - 1);
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        dialogView.findViewById(R.id.btn_dialog_cancel).setOnClickListener(v -> dialog.dismiss());

        dialogView.findViewById(R.id.btn_dialog_save).setOnClickListener(v -> {
            String title = etName.getText() != null ? etName.getText().toString().trim() : "";
            String note = etNote.getText() != null ? etNote.getText().toString().trim() : "";

            if (title.isEmpty()) {
                Toast.makeText(getContext(), "Please enter an outfit name", Toast.LENGTH_SHORT).show();
                return;
            }

            String occasion = "Casual";
            int checkedChipId = chipGroup.getCheckedChipId();
            if (checkedChipId != View.NO_ID) {
                com.google.android.material.chip.Chip checkedChip = dialogView.findViewById(checkedChipId);
                if (checkedChip != null && checkedChip.getText() != null) {
                    occasion = checkedChip.getText().toString();
                }
            }

            Outfits outfit = new Outfits(title, occasion, note);
            repository.saveOutfitWithItems(outfit, selectedItems, outfitId -> {
                styleManager.clearCanvas();
                refreshUI();
                dialog.dismiss();
            });
        });

        dialog.show();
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

    private static Bitmap loadImage(ImageView imageView, String path) {
        if (path == null || path.isEmpty()) {
            imageView.setImageDrawable(null);
            return null;
        }
        Context context = imageView.getContext();
        try {
            Bitmap bitmap = null;
            if (path.startsWith("wardrobe/")) {
                try (InputStream is = context.getAssets().open(path)) {
                    bitmap = BitmapFactory.decodeStream(is);
                }
            } else {
                File file = new File(path);
                if (file.exists()) {
                    bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                } else {
                    imageView.setImageURI(Uri.parse(path));
                    return null;
                }
            }
            if (bitmap != null) {
                bitmap = trimTransparentBorders(bitmap);
                imageView.setImageBitmap(bitmap);
                return bitmap;
            } else {
                imageView.setImageDrawable(null);
                return null;
            }
        } catch (Exception e) {
            imageView.setImageDrawable(null);
            return null;
        }
    }

    // --- Inner Adapter ---

    private static class WardrobeSmallAdapter extends RecyclerView.Adapter<WardrobeSmallAdapter.ViewHolder> {
        public interface OnItemClickListener {
            void onItemClick(ClothingItem item);
        }

        public interface OnItemRemoveListener {
            void onItemRemove(ClothingItem item);
        }

        private List<ClothingItem> items = new ArrayList<>();
        private List<ClothingItem> selectedCanvasItems = new ArrayList<>();
        private final OnItemClickListener clickListener;
        private final OnItemRemoveListener removeListener;

        public WardrobeSmallAdapter(OnItemClickListener clickListener, OnItemRemoveListener removeListener) {
            this.clickListener = clickListener;
            this.removeListener = removeListener;
        }

        public void setItems(List<ClothingItem> items, List<ClothingItem> selectedCanvasItems) {
            this.items = items != null ? items : new ArrayList<>();
            this.selectedCanvasItems = selectedCanvasItems != null ? selectedCanvasItems : new ArrayList<>();
            notifyDataSetChanged();
        }

        private boolean isSelected(ClothingItem item) {
            if (item == null || selectedCanvasItems == null) return false;
            for (ClothingItem selected : selectedCanvasItems) {
                if (selected.getId() == item.getId()) return true;
            }
            return false;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_wardrobe_small, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ClothingItem item = items.get(position);
            loadImage(holder.ivImage, item.getImagePath());

            if (holder.tvName != null) {
                holder.tvName.setText(item.getName() != null ? item.getName() : "Clothing Item");
            }

            if (holder.cardItem != null) {
                if (isSelected(item)) {
                    holder.cardItem.setStrokeColor(Color.parseColor("#2D3B32"));
                    holder.cardItem.setStrokeWidth((int) (2 * holder.cardItem.getContext().getResources().getDisplayMetrics().density));
                    holder.cardItem.setCardBackgroundColor(Color.parseColor("#EAF0EC"));
                } else {
                    holder.cardItem.setStrokeColor(Color.parseColor("#E8E3DA"));
                    holder.cardItem.setStrokeWidth((int) (1 * holder.cardItem.getContext().getResources().getDisplayMetrics().density));
                    holder.cardItem.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
                }
            }

            holder.itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onItemClick(item);
                }
            });

            holder.itemView.setOnLongClickListener(v -> {
                if (removeListener != null) {
                    removeListener.onItemRemove(item);
                }
                return true;
            });

            if (holder.btnRemove != null) {
                holder.btnRemove.setVisibility(View.VISIBLE);
                holder.btnRemove.setOnClickListener(v -> {
                    if (removeListener != null) {
                        removeListener.onItemRemove(item);
                    }
                });
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivImage;
            TextView tvName;
            MaterialCardView cardItem;
            View btnRemove;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                ivImage = itemView.findViewById(R.id.iv_wardrobe_small_image);
                tvName = itemView.findViewById(R.id.tv_wardrobe_item_name);
                cardItem = itemView.findViewById(R.id.card_wardrobe_item);
                btnRemove = itemView.findViewById(R.id.btn_remove_small_item);
            }
        }
    }
}
