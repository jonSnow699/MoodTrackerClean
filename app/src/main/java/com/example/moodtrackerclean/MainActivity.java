package com.example.moodtrackerclean;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    ImageView moodHappy, moodGood, moodNeutral, moodSad, moodAngry;
    LinearLayout layoutHappy, layoutGood, layoutNeutral, layoutSad, layoutAngry;

    EditText diaryNote;
    TextView suggestionText, greetingText;

    MaterialButton saveButton, chartButton, meditationButton, reminderButton;

    String selectedMood = "";

    MoodDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        moodHappy = findViewById(R.id.moodHappy);
        moodGood = findViewById(R.id.moodGood);
        moodNeutral = findViewById(R.id.moodNeutral);
        moodSad = findViewById(R.id.moodSad);
        moodAngry = findViewById(R.id.moodAngry);

        layoutHappy = findViewById(R.id.layoutHappy);
        layoutGood = findViewById(R.id.layoutGood);
        layoutNeutral = findViewById(R.id.layoutNeutral);
        layoutSad = findViewById(R.id.layoutSad);
        layoutAngry = findViewById(R.id.layoutAngry);

        diaryNote = findViewById(R.id.diaryNote);
        suggestionText = findViewById(R.id.suggestionText);
        greetingText = findViewById(R.id.greetingText);

        saveButton = findViewById(R.id.saveButton);
        chartButton = findViewById(R.id.chartButton);
        meditationButton = findViewById(R.id.meditationButton);
        reminderButton = findViewById(R.id.reminderButton);

        db = MoodDatabase.getInstance(this);

        setGreeting();

        moodHappy.setOnClickListener(v -> selectMood("Happy", layoutHappy));
        moodGood.setOnClickListener(v -> selectMood("Good", layoutGood));
        moodNeutral.setOnClickListener(v -> selectMood("Neutral", layoutNeutral));
        moodSad.setOnClickListener(v -> selectMood("Sad", layoutSad));
        moodAngry.setOnClickListener(v -> selectMood("Angry", layoutAngry));

        saveButton.setOnClickListener(v -> {

            v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100)
                    .withEndAction(() ->
                            v.animate().scaleX(1f).scaleY(1f).setDuration(100)
                    );

            if (selectedMood.isEmpty()) {
                Toast.makeText(this, "Please select a mood", Toast.LENGTH_SHORT).show();
                return;
            }

            String note = diaryNote.getText().toString();

            MoodEntity mood = new MoodEntity(
                    selectedMood,
                    note,
                    System.currentTimeMillis()
            );

            db.moodDao().insert(mood);

            List<MoodEntity> testList = db.moodDao().getAllMoods();
            Log.d("DEBUG_INSERT", "Total after insert: " + testList.size());

            Toast.makeText(this, "Mood Saved Successfully", Toast.LENGTH_SHORT).show();

            diaryNote.setText("");
            selectedMood = "";
            resetMoodUI();
        });

        chartButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MoodHistoryActivity.class))
        );

        meditationButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MeditationActivity.class))
        );

        reminderButton.setOnClickListener(v -> {
            scheduleReminder();
            Toast.makeText(this, "Reminder set for 9 PM daily ⏰", Toast.LENGTH_LONG).show();
        });
    }

    private void setGreeting() {
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);

        if (hour < 12) greetingText.setText("Good Morning ☀️");
        else if (hour < 18) greetingText.setText("Good Afternoon 🌤️");
        else greetingText.setText("Good Evening 🌙");
    }

    // 🔥 GLOW + BOUNCE
    private void selectMood(String mood, LinearLayout selectedLayout) {

        selectedMood = mood;

        resetMoodUI();

        // HAPTIC
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(50);
            }
        }

        // 🔥 GLOW BACKGROUND
        selectedLayout.setBackgroundResource(R.drawable.mood_glow);

        // 🔥 BOUNCE ANIMATION
        selectedLayout.setScaleX(0.8f);
        selectedLayout.setScaleY(0.8f);

        selectedLayout.animate()
                .scaleX(1.15f)
                .scaleY(1.15f)
                .setDuration(120)
                .withEndAction(() ->
                        selectedLayout.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(120)
                );

        selectedLayout.setElevation(12f);

        showSuggestion(getSuggestion(mood));
    }

    // 🔥 CLEAN RESET
    private void resetMoodUI() {

        LinearLayout[] layouts = {
                layoutHappy, layoutGood, layoutNeutral, layoutSad, layoutAngry
        };

        for (LinearLayout layout : layouts) {

            layout.setBackgroundResource(R.drawable.mood_ripple);

            layout.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(150);

            layout.setElevation(0f);
        }
    }

    private String getSuggestion(String mood) {
        switch (mood) {
            case "Happy": return "Keep spreading positivity!";
            case "Good": return "Nice! Stay balanced.";
            case "Neutral": return "Take a small break.";
            case "Sad": return "Talk to someone or meditate.";
            case "Angry": return "Take deep breaths.";
            default: return "";
        }
    }

    private void showSuggestion(String text) {
        suggestionText.animate().alpha(0f).setDuration(100).withEndAction(() -> {
            suggestionText.setText(text);
            suggestionText.animate().alpha(1f).setDuration(150);
        });
    }

    private void scheduleReminder() {

        Intent intent = new Intent(this, ReminderReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 21);
        calendar.set(java.util.Calendar.MINUTE, 0);
        calendar.set(java.util.Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(java.util.Calendar.DAY_OF_MONTH, 1);
        }

        alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                pendingIntent
        );
    }
}