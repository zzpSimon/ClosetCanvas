package com.example.closetcanvas.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.closetcanvas.data.entity.Homes;

import java.util.List;

@Dao
public interface HomesDAO {

    @Insert
    long insertHome(Homes home);

    @Update
    void updateHome(Homes home);

    @Delete
    void delete(Homes home);

    @Query("SELECT * FROM homes ORDER BY id ASC")
    List<Homes> getAllHomes();
}
