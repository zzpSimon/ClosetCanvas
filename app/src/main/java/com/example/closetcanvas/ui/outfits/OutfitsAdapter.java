package com.example.closetcanvas.ui.outfits;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.closetcanvas.R;
import com.example.closetcanvas.data.ClosetRepository;
import com.example.closetcanvas.data.entity.ClothingItem;
import com.example.closetcanvas.data.entity.Outfits;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class OutfitsAdapter extends RecyclerView.Adapter<OutfitsAdapter.ViewHolder> {

    public interface OnOutfitClickListener {
        void onOutfitClick(Outfits outfit);
    }

    public interface OnOutfitDeleteListener {
        void onOutfitDelete(Outfits outfit);
    }

    private List<Outfits> outfitsList = new ArrayList<>();
    private final ClosetRepository repository;
    private final OnOutfitClickListener clickListener;
    private final OnOutfitDeleteListener deleteListener;

    public OutfitsAdapter(ClosetRepository repository, OnOutfitClickListener clickListener, OnOutfitDeleteListener deleteListener) {
        this.repository = repository;
        this.clickListener = clickListener;
        this.deleteListener = deleteListener;
    }

    public void setOutfits(List<Outfits> outfits) {
        this.outfitsList = outfits != null ? outfits : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_outfit, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Outfits outfit = outfitsList.get(position);
        holder.tvTitle.setText(outfit.getOutfitTitle());

        String occasion = outfit.getOccasionTag();
        if (occasion == null || occasion.isEmpty()) {
            occasion = "Casual";
        }
        holder.tvOccasion.setText(formatOccasionWithIcon(occasion));

        repository.getClothingItemsForOutfit(outfit.getId(), items -> {
            if (items != null) {
                holder.tvItemCount.setText(items.size() + " items");
                loadCollageImages(holder, items);
            } else {
                holder.tvItemCount.setText("0 items");
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onOutfitClick(outfit);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onOutfitDelete(outfit);
            }
        });
    }

    private String formatOccasionWithIcon(String tag) {
        switch (tag.toLowerCase()) {
            case "university":
                return "🎓 " + tag;
            case "casual":
                return "☕ " + tag;
            case "work":
                return "💼 " + tag;
            case "travel":
                return "✈️ " + tag;
            default:
                return "🏷️ " + tag;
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

    private void loadCollageImages(ViewHolder holder, List<ClothingItem> items) {
        ClothingItem[] slots = organizeItemsIntoSlots(items);
        ImageView[] imageViews = new ImageView[]{holder.ivImg1, holder.ivImg2, holder.ivImg3, holder.ivImg4};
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

    @Override
    public int getItemCount() {
        return outfitsList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvOccasion, tvItemCount;
        ImageView ivImg1, ivImg2, ivImg3, ivImg4;
        View btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_outfit_title);
            tvOccasion = itemView.findViewById(R.id.tv_outfit_occasion);
            tvItemCount = itemView.findViewById(R.id.tv_outfit_item_count);
            ivImg1 = itemView.findViewById(R.id.iv_outfit_img_1);
            ivImg2 = itemView.findViewById(R.id.iv_outfit_img_2);
            ivImg3 = itemView.findViewById(R.id.iv_outfit_img_3);
            ivImg4 = itemView.findViewById(R.id.iv_outfit_img_4);
            btnDelete = itemView.findViewById(R.id.btn_delete_outfit);
        }
    }
}
