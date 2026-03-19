package com.example.moodtrackerclean;

import androidx.appcompat.app.AppCompatActivity;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class MeditationActivity extends AppCompatActivity {

    MediaPlayer mediaPlayer;

    Button playMusicButton, stopMusicButton;

    TextView breathingGuide;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meditation);

        playMusicButton = findViewById(R.id.playMusicButton);
        stopMusicButton = findViewById(R.id.stopMusicButton);
        breathingGuide = findViewById(R.id.breathingGuide);

        breathingGuide.setText(
                "Breathing Exercise\n\n" +
                        "1. Inhale slowly for 4 seconds\n" +
                        "2. Hold breath for 4 seconds\n" +
                        "3. Exhale slowly for 4 seconds\n\n" +
                        "Repeat for 2 minutes."
        );

        mediaPlayer = MediaPlayer.create(this, R.raw.relax_music);

        playMusicButton.setOnClickListener(v -> {
            mediaPlayer.start();
        });

        stopMusicButton.setOnClickListener(v -> {
            mediaPlayer.pause();
        });
    }
}