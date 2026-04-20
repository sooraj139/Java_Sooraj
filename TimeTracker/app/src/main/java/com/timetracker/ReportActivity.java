package com.timetracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ReportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        DatabaseHelper db = new DatabaseHelper(this);
        List<DatabaseHelper.ReportRow> rows = db.getDailyReport();

        RecyclerView recyclerView = findViewById(R.id.recyclerReport);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new ReportAdapter(rows));

        TextView tvEmpty = findViewById(R.id.tvEmpty);
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(rows.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // ── Adapter ──────────────────────────────────────────────────────────────

    private static class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.VH> {

        private final List<DatabaseHelper.ReportRow> rows;

        ReportAdapter(List<DatabaseHelper.ReportRow> rows) {
            this.rows = rows;
        }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_report, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH holder, int position) {
            DatabaseHelper.ReportRow row = rows.get(position);
            holder.tvDate.setText(row.date);
            holder.tvCount.setText(String.valueOf(row.count));
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvDate, tvCount;

            VH(View itemView) {
                super(itemView);
                tvDate = itemView.findViewById(R.id.tvDate);
                tvCount = itemView.findViewById(R.id.tvCount);
            }
        }
    }
}
