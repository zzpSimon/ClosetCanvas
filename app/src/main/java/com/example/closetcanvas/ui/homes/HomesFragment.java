package com.example.closetcanvas.ui.homes;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.closetcanvas.R;
import com.example.closetcanvas.data.ClosetRepository;
import com.example.closetcanvas.data.entity.Homes;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class HomesFragment extends Fragment {

    private static final String TAG = "HomesFragment";

    private HomesAdapter adapter;
    private ClosetRepository repository;
    private TextView tvEmptyHomes;

    private String tempAvatarPath = null;
    private ImageView currentDialogAvatarPreview = null;
    private ActivityResultLauncher<String> avatarPickerLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        avatarPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && currentDialogAvatarPreview != null) {
                        saveAvatarToStorage(uri);
                        if (tempAvatarPath != null) {
                            loadDialogAvatarPreview(currentDialogAvatarPreview, tempAvatarPath);
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_homes, container, false);

        repository = ClosetRepository.getInstance(requireContext());
        tvEmptyHomes = root.findViewById(R.id.tv_empty_homes);

        setupRecyclerView(root.findViewById(R.id.rv_homes));
        setupToolbar(root.findViewById(R.id.toolbar_homes));

        loadHomes();

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHomes();
    }

    private void setupRecyclerView(RecyclerView rv) {
        adapter = new HomesAdapter(this::openClosetDetail, this::showEditHomeDialog, this::confirmDeleteHome);
        rv.setAdapter(adapter);
    }

    private void confirmDeleteHome(Homes home) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete " + home.getName() + "?")
                .setMessage("Are you sure you want to remove this closet? All clothing items inside will be permanently lost.")
                .setPositiveButton("Delete", (dialog, which) -> repository.deleteHome(home, this::loadHomes))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupToolbar(MaterialToolbar toolbar) {
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_add) {
                showAddHomeDialog();
                return true;
            }
            return false;
        });
    }

    private void openClosetDetail(Homes home) {
        Intent intent = new Intent(requireContext(), ClosetDetailActivity.class);
        intent.putExtra("EXTRA_HOME_ID", home.getId());
        intent.putExtra("EXTRA_HOME_NAME", home.getName());
        startActivity(intent);
    }

    private void loadHomes() {
        repository.getAllHomes(homes -> {
            adapter.setHomes(homes);
            if (tvEmptyHomes != null) {
                tvEmptyHomes.setVisibility(homes == null || homes.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void showAddHomeDialog() {
        tempAvatarPath = null;
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_home, null);
        TextInputEditText etName = dialogView.findViewById(R.id.et_home_name);
        currentDialogAvatarPreview = dialogView.findViewById(R.id.iv_dialog_home_avatar);

        dialogView.findViewById(R.id.card_pick_avatar).setOnClickListener(v -> avatarPickerLauncher.launch("image/*"));

        new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .setPositiveButton("Create", (dialog, which) -> {
                    String name = etName.getText() != null ? etName.getText().toString().trim() : "";
                    if (!name.isEmpty()) {
                        String imagePath = tempAvatarPath != null ? tempAvatarPath : "ic_home_custom";
                        Homes newHome = new Homes(name, "", imagePath);
                        repository.insertHome(newHome, id -> loadHomes());
                    } else {
                        Toast.makeText(getContext(), "Name required", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditHomeDialog(Homes home) {
        if (home == null) return;
        tempAvatarPath = home.getImage();

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_home, null);
        TextInputEditText etName = dialogView.findViewById(R.id.et_home_name);

        if (etName != null) etName.setText(home.getName());

        currentDialogAvatarPreview = dialogView.findViewById(R.id.iv_dialog_home_avatar);
        if (currentDialogAvatarPreview != null && tempAvatarPath != null) {
            loadDialogAvatarPreview(currentDialogAvatarPreview, tempAvatarPath);
        }

        dialogView.findViewById(R.id.card_pick_avatar).setOnClickListener(v -> avatarPickerLauncher.launch("image/*"));

        new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText() != null ? etName.getText().toString().trim() : "";
                    if (!name.isEmpty()) {
                        home.setName(name);
                        home.setImage(tempAvatarPath);
                        repository.updateHome(home, this::loadHomes);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveAvatarToStorage(Uri uri) {
        try {
            Context context = requireContext();
            File dir = new File(context.getFilesDir(), "closet_avatars");
            if (!dir.exists()) dir.mkdirs();

            File destFile = new File(dir, "avatar_" + System.currentTimeMillis() + ".jpg");
            try (InputStream is = context.getContentResolver().openInputStream(uri);
                 OutputStream os = new FileOutputStream(destFile)) {
                if (is == null) return;
                byte[] buffer = new byte[4096];
                int read;
                while ((read = is.read(buffer)) != -1) {
                    os.write(buffer, 0, read);
                }
            }
            tempAvatarPath = destFile.getAbsolutePath();
        } catch (Exception e) {
            Log.e(TAG, "Failed to save avatar", e);
        }
    }

    private static void loadDialogAvatarPreview(ImageView imageView, String imagePath) {
        if (imageView == null || imagePath == null || imagePath.isEmpty()) return;
        File file = new File(imagePath);
        if (file.exists()) {
            imageView.setImageURI(Uri.fromFile(file));
        } else {
            Uri uri = Uri.parse(imagePath);
            if (uri.getScheme() != null) {
                imageView.setImageURI(uri);
            } else {
                imageView.setImageResource(R.drawable.ic_app_launch_icon);
            }
        }
    }
}
