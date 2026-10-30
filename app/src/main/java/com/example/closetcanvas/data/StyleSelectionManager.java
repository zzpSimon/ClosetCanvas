package com.example.closetcanvas.data;

import com.example.closetcanvas.data.entity.ClothingItem;

import java.util.ArrayList;
import java.util.List;

public class StyleSelectionManager {

    private static volatile StyleSelectionManager INSTANCE;

    // Items added to the Style Wardrobe pool (displayed in "Your Wardrobe" at the bottom of Style tab)
    private final List<ClothingItem> styledWardrobeItems = new ArrayList<>();

    // Items placed on the active outfit Canvas Board (top section of Style tab)
    private final List<ClothingItem> canvasBoardItems = new ArrayList<>();

    private boolean isInitialized = false;

    private StyleSelectionManager() {}

    public static StyleSelectionManager getInstance() {
        if (INSTANCE == null) {
            synchronized (StyleSelectionManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new StyleSelectionManager();
                }
            }
        }
        return INSTANCE;
    }

    public boolean isInitialized() {
        return isInitialized;
    }

    public void initWardrobeItems(List<ClothingItem> items) {
        if (!isInitialized && items != null) {
            for (ClothingItem item : items) {
                if (!containsInWardrobe(item)) {
                    styledWardrobeItems.add(item);
                }
            }
            isInitialized = true;
        }
    }

    // --- WARDROBE POOL METHODS ---

    public List<ClothingItem> getStyledWardrobeItems() {
        return new ArrayList<>(styledWardrobeItems);
    }

    public boolean containsInWardrobe(ClothingItem item) {
        if (item == null) return false;
        for (ClothingItem existing : styledWardrobeItems) {
            if (existing.getId() == item.getId()) return true;
        }
        return false;
    }

    public void addWardrobeItem(ClothingItem item) {
        if (item != null && !containsInWardrobe(item)) {
            styledWardrobeItems.add(item);
        }
    }

    public void removeWardrobeItem(ClothingItem item) {
        if (item == null) return;
        for (int i = styledWardrobeItems.size() - 1; i >= 0; i--) {
            if (styledWardrobeItems.get(i).getId() == item.getId()) {
                styledWardrobeItems.remove(i);
                break;
            }
        }
        removeCanvasItem(item);
    }

    // --- CANVAS BOARD METHODS ---

    public List<ClothingItem> getCanvasBoardItems() {
        return new ArrayList<>(canvasBoardItems);
    }

    public boolean isFromDifferentCloset(ClothingItem newItem) {
        List<ClothingItem> referenceList = !canvasBoardItems.isEmpty() ? canvasBoardItems : styledWardrobeItems;
        if (referenceList.isEmpty() || newItem == null) {
            return false;
        }
        int firstHomeId = referenceList.get(0).getHomeId();
        return newItem.getHomeId() != firstHomeId;
    }

    public boolean containsInCanvas(ClothingItem item) {
        if (item == null) return false;
        for (ClothingItem existing : canvasBoardItems) {
            if (existing.getId() == item.getId()) return true;
        }
        return false;
    }

    public void addCanvasItem(ClothingItem item) {
        if (item != null && !containsInCanvas(item)) {
            canvasBoardItems.add(item);
        }
    }

    public void removeCanvasItem(ClothingItem item) {
        if (item == null) return;
        for (int i = canvasBoardItems.size() - 1; i >= 0; i--) {
            if (canvasBoardItems.get(i).getId() == item.getId()) {
                canvasBoardItems.remove(i);
                break;
            }
        }
    }

    public void clearCanvas() {
        canvasBoardItems.clear();
    }
}
