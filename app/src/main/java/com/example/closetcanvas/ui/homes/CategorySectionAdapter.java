package com.example.closetcanvas.ui.homes;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.closetcanvas.R;
import com.example.closetcanvas.data.entity.ClothingItem;
import com.google.android.material.card.MaterialCardView;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CategorySectionAdapter extends RecyclerView.Adapter<CategorySectionAdapter.SectionViewHolder> {

    public interface OnClothingItemClickListener {
        void onItemClick(ClothingItem item);
    }

    public static class CategorySection {
        public String title;
        public String icon;
        public List<ClothingItem> items;

        public CategorySection(String title, String icon, List<ClothingItem> items) {
            this.title = title;
            this.icon = icon;
            this.items = items;
        }
    }

    private List<CategorySection> sections = new ArrayList<>();
    private final OnClothingItemClickListener clickListener;

    private boolean isSelectionMode = false;
    private Set<Integer> selectedItemIds = new HashSet<>();

    public CategorySectionAdapter(OnClothingItemClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setSections(List<CategorySection> sections) {
        this.sections = sections != null ? sections : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setSelectionMode(boolean selectionMode, Set<Integer> selectedItemIds) {
        this.isSelectionMode = selectionMode;
        this.selectedItemIds = selectedItemIds != null ? selectedItemIds : new HashSet<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_section, parent, false);
        return new SectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SectionViewHolder holder, int position) {
        CategorySection section = sections.get(position);
        holder.tvTitle.setText(section.icon + " " + section.title);

        ClothingCardAdapter itemAdapter = new ClothingCardAdapter(
                section.items,
                clickListener,
                isSelectionMode,
                selectedItemIds
        );
        holder.rvItems.setLayoutManager(new LinearLayoutManager(holder.itemView.getContext(), LinearLayoutManager.HORIZONTAL, false));
        holder.rvItems.setAdapter(itemAdapter);
    }

    @Override
    public int getItemCount() {
        return sections.size();
    }

    static class SectionViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        RecyclerView rvItems;

        public SectionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_category_section_title);
            rvItems = itemView.findViewById(R.id.rv_category_items);
        }
    }

    // Inner Card Adapter
    private static class ClothingCardAdapter extends RecyclerView.Adapter<ClothingCardAdapter.CardViewHolder> {
        private final List<ClothingItem> items;
        private final OnClothingItemClickListener clickListener;
        private final boolean isSelectionMode;
        private final Set<Integer> selectedItemIds;

        public ClothingCardAdapter(List<ClothingItem> items,
                                   OnClothingItemClickListener clickListener,
                                   boolean isSelectionMode,
                                   Set<Integer> selectedItemIds) {
            this.items = items != null ? items : new ArrayList<>();
            this.clickListener = clickListener;
            this.isSelectionMode = isSelectionMode;
            this.selectedItemIds = selectedItemIds != null ? selectedItemIds : new HashSet<>();
        }

        @NonNull
        @Override
        public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_clothing_card, parent, false);
            return new CardViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
            ClothingItem item = items.get(position);
            holder.tvName.setText(item.getName() != null ? item.getName() : "Clothing Item");
            loadImage(holder.ivImage, item.getImagePath());

            boolean isSelected = selectedItemIds.contains(item.getId());

            if (isSelectionMode) {
                if (holder.cbSelect != null) {
                    holder.cbSelect.setVisibility(View.VISIBLE);
                    holder.cbSelect.setChecked(isSelected);
                }
                if (holder.cardImage != null) {
                    if (isSelected) {
                        holder.cardImage.setStrokeColor(Color.parseColor("#2D3B32"));
                        holder.cardImage.setStrokeWidth((int) (2.5f * holder.cardImage.getContext().getResources().getDisplayMetrics().density));
                    } else {
                        holder.cardImage.setStrokeColor(Color.parseColor("#E8E3DA"));
                        holder.cardImage.setStrokeWidth((int) (1 * holder.cardImage.getContext().getResources().getDisplayMetrics().density));
                    }
                }
            } else {
                if (holder.cbSelect != null) holder.cbSelect.setVisibility(View.GONE);
                if (holder.cardImage != null) {
                    holder.cardImage.setStrokeColor(Color.parseColor("#E8E3DA"));
                    holder.cardImage.setStrokeWidth((int) (1 * holder.cardImage.getContext().getResources().getDisplayMetrics().density));
                }
            }

            holder.itemView.setOnClickListener(v -> {
                if (clickListener != null) clickListener.onItemClick(item);
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class CardViewHolder extends RecyclerView.ViewHolder {
            ImageView ivImage;
            TextView tvName;
            MaterialCardView cardImage;
            CheckBox cbSelect;

            public CardViewHolder(@NonNull View itemView) {
                super(itemView);
                ivImage = itemView.findViewById(R.id.iv_clothing_image);
                tvName = itemView.findViewById(R.id.tv_clothing_name);
                cardImage = itemView.findViewById(R.id.card_clothing_image);
                cbSelect = itemView.findViewById(R.id.cb_select_clothing);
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
    }
}
