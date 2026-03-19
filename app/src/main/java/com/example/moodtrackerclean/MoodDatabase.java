package com.example.moodtrackerclean;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {MoodEntity.class}, version = 1)
public abstract class MoodDatabase extends RoomDatabase {

    public abstract MoodDao moodDao();

    private static MoodDatabase instance;

    public static synchronized MoodDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            MoodDatabase.class,
                            "mood_database"
                    )
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}