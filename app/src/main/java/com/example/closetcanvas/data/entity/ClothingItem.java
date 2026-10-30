package com.example.closetcanvas.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "clothing_table",
        foreignKeys = @ForeignKey(
                entity = Homes.class,
                parentColumns = "id",
                childColumns = "homeId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("homeId")}
)
public class ClothingItem {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String category;
    private String imagePath;
    private int homeId;

    public ClothingItem(String name, String category, String imagePath, int homeId) {
        this.category = category;
        this.imagePath = imagePath;
        this.name = name;
        this.homeId = homeId;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getImagePath() {
        return imagePath;
    }

    public int getHomeId() {
        return homeId;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setHomeId(int homeId) {
        this.homeId = homeId;
    }
}
