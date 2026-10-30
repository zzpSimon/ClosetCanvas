package com.example.closetcanvas.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.closetcanvas.data.entity.ClothingItem;
import com.example.closetcanvas.data.entity.OutfitItemCrossRef;
import com.example.closetcanvas.data.entity.Outfits;

import java.util.List;

@Dao
public interface OutfitsDAO {

    @Insert
    long insertOutfit(Outfits outfits);

    @Update
    void updateOutfit(Outfits outfits);

    @Delete
    void delete(Outfits outfits);

    @Insert
    void insertOutfitItemCrossRefs(List<OutfitItemCrossRef> crossRefs);

    @Query("SELECT * FROM Outfits ORDER BY id DESC")
    List<Outfits> getAllOutfits();

    @Query("SELECT * FROM Outfits WHERE id = :outfitId LIMIT 1")
    Outfits getOutfitById(int outfitId);

    @Query("SELECT * FROM Outfits WHERE occasionTag = :occasionTag ORDER BY id DESC")
    List<Outfits> getOutfitsByOccasion(String occasionTag);

    @Query("SELECT c.* FROM clothing_table c " +
           "INNER JOIN outfit_item_cross_ref ref ON c.id = ref.clothingItemId " +
           "WHERE ref.outfitId = :outfitId")
    List<ClothingItem> getClothingItemsForOutfit(int outfitId);
}
