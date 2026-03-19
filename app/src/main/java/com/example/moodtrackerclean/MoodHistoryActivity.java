package com.example.moodtrackerclean;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import java.util.ArrayList;
import java.util.List;

public class MoodHistoryActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    MoodAdapter adapter;
    LineChart lineChart;
    TextView emptyView; // 🔥 NEW

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_history);

        recyclerView = findViewById(R.id.recyclerView);
        lineChart = findViewById(R.id.lineChart);
        emptyView = findViewById(R.id.emptyView); // 🔥 NEW

        MoodDatabase db = MoodDatabase.getInstance(this);

        List<MoodEntity> moodList = db.moodDao().getAllMoods();

        Log.d("FINAL_DEBUG", "Moods fetched: " + moodList.size());

        // ✅ EMPTY STATE HANDLING
        if (moodList.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            lineChart.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            lineChart.setVisibility(View.VISIBLE);
        }

        // ✅ RecyclerView
        adapter = new MoodAdapter(moodList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // ✅ Premium Chart
        setupChart(moodList);
    }

    private void setupChart(List<MoodEntity> moodList) {

        List<Entry> entries = new ArrayList<>();

        for (int i = 0; i < moodList.size(); i++) {
            int value = convertMoodToNumber(moodList.get(i).mood);
            entries.add(new Entry(i, value));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Mood Trend");

        // 🔥 PREMIUM STYLING
        dataSet.setColor(android.graphics.Color.parseColor("#6C63FF"));
        dataSet.setLineWidth(3f);
        dataSet.setCircleRadius(5f);
        dataSet.setCircleColor(android.graphics.Color.parseColor("#6C63FF"));
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(android.graphics.Color.parseColor("#E8E6FF"));
        dataSet.setValueTextSize(10f);

        LineData lineData = new LineData(dataSet);

        lineChart.setData(lineData);
        lineChart.getDescription().setEnabled(false);
        lineChart.animateX(800); // 🔥 smooth animation
        lineChart.invalidate();
    }

    private int convertMoodToNumber(String mood) {
        switch (mood) {
            case "Happy": return 5;
            case "Good": return 4;
            case "Neutral": return 3;
            case "Sad": return 2;
            case "Angry": return 1;
            default: return 0;
        }
    }
}