package com.timetracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextView tvTodayCount;
    private TextView tvLastEntry;

    private static final SimpleDateFormat TIME_FMT =
            new SimpleDateFormat("hh:mm:ss a", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        tvTodayCount = findViewById(R.id.tvTodayCount);
        tvLastEntry = findViewById(R.id.tvLastEntry);
        Button btnEnterTime = findViewById(R.id.btnEnterTime);
        Button btnViewReport = findViewById(R.id.btnViewReport);

        btnEnterTime.setOnClickListener(v -> recordEntry());
        btnViewReport.setOnClickListener(v ->
                startActivity(new Intent(this, ReportActivity.class)));

        refreshSummary();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshSummary();
    }

    private void recordEntry() {
        db.insertEntry();
        refreshSummary();
    }

    private void refreshSummary() {
        List<Long> todayEntries = db.getTodayTimestamps();
        int count = todayEntries.size();

        tvTodayCount.setText(String.valueOf(count));

        if (count == 0) {
            tvLastEntry.setText(getString(R.string.no_entries_today));
        } else {
            long last = todayEntries.get(count - 1);
            tvLastEntry.setText(getString(R.string.last_entry, TIME_FMT.format(new Date(last))));
        }
    }
}
