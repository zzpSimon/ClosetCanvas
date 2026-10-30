package com.example.closetcanvas.ui.outfits;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.closetcanvas.R;
import com.example.closetcanvas.data.ClosetRepository;
import com.example.closetcanvas.data.entity.Outfits;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class OutfitsFragment extends Fragment {

    private RecyclerView rvOutfits;
    private TextView tvEmptyOutfits;
    private ChipGroup chipGroupFilter;

    private ClosetRepository repository;
    private OutfitsAdapter adapter;

    private ActivityResultLauncher<Intent> outfitDetailLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        outfitDetailLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> loadOutfits()
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_outfits, container, false);

        repository = ClosetRepository.getInstance(requireContext());

        rvOutfits = root.findViewById(R.id.rv_outfits);
        tvEmptyOutfits = root.findViewById(R.id.tv_empty_outfits);
        chipGroupFilter = root.findViewById(R.id.chip_group_outfit_filter);

        adapter = new OutfitsAdapter(repository, this::openOutfitDetail, this::confirmDeleteOutfit);
        rvOutfits.setAdapter(adapter);

        setupFilterChips();

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadOutfits();
    }

    private void openOutfitDetail(Outfits outfit) {
        if (outfit == null) return;
        Intent intent = new Intent(requireContext(), OutfitDetailActivity.class);
        intent.putExtra(OutfitDetailActivity.EXTRA_OUTFIT_ID, outfit.getId());
        outfitDetailLauncher.launch(intent);
    }

    private void confirmDeleteOutfit(Outfits outfit) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete " + outfit.getOutfitTitle() + "?")
                .setMessage("Are you sure you want to delete this saved outfit?")
                .setPositiveButton("Delete", (dialog, which) -> repository.deleteOutfit(outfit, this::loadOutfits))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupFilterChips() {
        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                loadOutfits();
                return;
            }
            int id = checkedIds.get(0);
            Chip chip = group.findViewById(id);
            if (id == R.id.chip_outfit_all || chip == null || "All".equalsIgnoreCase(chip.getText().toString())) {
                loadOutfits();
            } else {
                String occasion = chip.getText().toString();
                repository.getOutfitsByOccasion(occasion, this::updateUI);
            }
        });
    }

    private void loadOutfits() {
        repository.getAllOutfits(this::updateUI);
    }

    private void updateUI(java.util.List<Outfits> outfits) {
        if (outfits == null || outfits.isEmpty()) {
            adapter.setOutfits(new java.util.ArrayList<>());
            if (tvEmptyOutfits != null) {
                tvEmptyOutfits.setVisibility(View.VISIBLE);
            }
        } else {
            if (tvEmptyOutfits != null) {
                tvEmptyOutfits.setVisibility(View.GONE);
            }
            adapter.setOutfits(outfits);
        }
    }
}
