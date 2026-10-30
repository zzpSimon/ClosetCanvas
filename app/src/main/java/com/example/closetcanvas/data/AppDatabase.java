package com.example.closetcanvas.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.closetcanvas.data.dao.ClothingItemDAO;
import com.example.closetcanvas.data.dao.HomesDAO;
import com.example.closetcanvas.data.dao.OutfitsDAO;
import com.example.closetcanvas.data.entity.ClothingItem;
import com.example.closetcanvas.data.entity.Homes;
import com.example.closetcanvas.data.entity.OutfitItemCrossRef;
import com.example.closetcanvas.data.entity.Outfits;

@Database(
        entities = {
                Homes.class,
                Outfits.class,
                OutfitItemCrossRef.class,
                ClothingItem.class
        },
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract HomesDAO homesDao();
    public abstract ClothingItemDAO clothingItemDao();
    public abstract OutfitsDAO outfitsDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "closet_canvas_db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
