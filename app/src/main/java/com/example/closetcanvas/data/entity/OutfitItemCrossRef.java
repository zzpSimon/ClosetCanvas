package com.example.closetcanvas.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(
        tableName = "outfit_item_cross_ref",
        primaryKeys = {"outfitId", "clothingItemId"},
        foreignKeys = {
                @ForeignKey(
                        entity = Outfits.class,
                        parentColumns = "id",
                        childColumns = "outfitId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = ClothingItem.class,
                        parentColumns = "id",
                        childColumns = "clothingItemId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {@Index("outfitId"), @Index("clothingItemId")}
)
public class OutfitItemCrossRef {

    private int outfitId;
    private int clothingItemId;

    public OutfitItemCrossRef(int outfitId, int clothingItemId) {
        this.outfitId = outfitId;
        this.clothingItemId = clothingItemId;
    }

    public int getOutfitId() {
        return outfitId;
    }

    public void setOutfitId(int outfitId) {
        this.outfitId = outfitId;
    }

    public int getClothingItemId() {
        return clothingItemId;
    }

    public void setClothingItemId(int clothingItemId) {
        this.clothingItemId = clothingItemId;
    }
}
