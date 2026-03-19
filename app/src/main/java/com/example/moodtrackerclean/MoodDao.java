package com.example.moodtrackerclean;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MoodDao {

    @Insert
    void insert(MoodEntity mood);

    @Query("SELECT * FROM moods ORDER BY timestamp ASC")
    List<MoodEntity> getAllMoods();
}