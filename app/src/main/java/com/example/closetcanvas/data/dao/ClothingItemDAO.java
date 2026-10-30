package com.example.closetcanvas.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.closetcanvas.data.entity.ClothingItem;

import java.util.List;

@Dao
public interface ClothingItemDAO {

    @Insert
    void insert(ClothingItem clothingItem);

    @Update
    void update(ClothingItem clothingItem);

    @Delete
    void delete(ClothingItem clothingItem);

    @Query("SELECT * FROM clothing_table ORDER BY id DESC")
    List<ClothingItem> getAllItems();

    @Query("SELECT * FROM clothing_table WHERE homeId = :homeId ORDER BY id DESC")
    List<ClothingItem> getItemsByHome(int homeId);
}
