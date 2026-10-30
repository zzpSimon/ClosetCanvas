package com.example.closetcanvas.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Outfits")
public class Outfits {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String outfitTitle;
    private String occasionTag;
    private String notes;

    public Outfits(String outfitTitle, String occasionTag, String notes) {
        this.outfitTitle = outfitTitle;
        this.occasionTag = occasionTag;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOutfitTitle() {
        return outfitTitle;
    }

    public void setOutfitTitle(String outfitTitle) {
        this.outfitTitle = outfitTitle;
    }

    public String getOccasionTag() {
        return occasionTag;
    }

    public void setOccasionTag(String occasionTag) {
        this.occasionTag = occasionTag;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
