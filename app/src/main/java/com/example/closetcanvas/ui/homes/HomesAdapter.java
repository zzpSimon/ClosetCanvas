package com.example.closetcanvas.ui.homes;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.example.closetcanvas.R;
import com.example.closetcanvas.data.entity.Homes;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class HomesAdapter extends RecyclerView.Adapter<HomesAdapter.HomeViewHolder> {

    public interface OnHomeClickListener {
        void onHomeClick(Homes home);
    }

    public interface OnHomeEditListener {
        void onHomeEdit(Homes home);
    }

    public interface OnHomeDeleteListener {
        void onHomeDelete(Homes home);
    }

    private List<Homes> homesList = new ArrayList<>();
    private final OnHomeClickListener clickListener;
    private final OnHomeEditListener editListener;
    private final OnHomeDeleteListener deleteListener;

    public HomesAdapter(OnHomeClickListener clickListener, OnHomeEditListener editListener, OnHomeDeleteListener deleteListener) {
        this.clickListener = clickListener;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    public void setHomes(List<Homes> homes) {
        this.homesList = homes != null ? homes : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HomeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home, parent, false);
        return new HomeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeViewHolder holder, int position) {
        Homes home = homesList.get(position);

        holder.tvName.setText(home.getName());
        loadHomeAvatar(holder.ivIcon, home.getImage());

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onHomeClick(home);
        });

        holder.btnOptions.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(v.getContext(), v);
            popup.getMenu().add("Edit");
            popup.getMenu().add("Delete");
            popup.setOnMenuItemClickListener(item -> {
                if ("Edit".equals(item.getTitle())) {
                    if (editListener != null) editListener.onHomeEdit(home);
                    return true;
                } else if ("Delete".equals(item.getTitle())) {
                    if (deleteListener != null) deleteListener.onHomeDelete(home);
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    private static void loadHomeAvatar(ImageView imageView, String imagePath) {
        if (imagePath != null && !imagePath.isEmpty()) {
            File file = new File(imagePath);
            if (file.exists()) {
                imageView.setImageURI(Uri.fromFile(file));
                return;
            }
            if ("ic_home_main".equals(imagePath)) {
                imageView.setImageResource(R.drawable.ic_app_launch_icon);
                return;
            } else if ("ic_home_luggage".equals(imagePath)) {
                imageView.setImageResource(R.drawable.ic_starting_icon);
                return;
            }
            Uri uri = Uri.parse(imagePath);
            if (uri.getScheme() != null) {
                imageView.setImageURI(uri);
                return;
            }
        }
        imageView.setImageResource(R.drawable.ic_app_launch_icon);
    }

    @Override
    public int getItemCount() {
        return homesList.size();
    }

    static class HomeViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvName;
        View btnOptions;

        public HomeViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_home_icon);
            tvName = itemView.findViewById(R.id.tv_home_name);
            btnOptions = itemView.findViewById(R.id.btn_home_options);
        }
    }
}
