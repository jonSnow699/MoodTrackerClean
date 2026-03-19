package com.example.moodtrackerclean;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "moods")
public class MoodEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String mood;
    public String note;
    public long timestamp;

    public MoodEntity(String mood, String note, long timestamp) {
        this.mood = mood;
        this.note = note;
        this.timestamp = timestamp;
    }
}