package com.example.studynest;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.studynest.data.CourseStat;
import com.example.studynest.data.InsetsHelper;
import com.example.studynest.data.StudyDbHelper;

import java.util.List;

/** Statistics screen: overall progress plus a TableLayout with one row per course. */
public class StatsActivity extends AppCompatActivity {

    private StudyDbHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        InsetsHelper.padForSystemBars(this);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        db = StudyDbHelper.getInstance(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        int total = db.countAllTasks();
        int done = db.countDoneTasks();
        int pct = total == 0 ? 0 : Math.round(done * 100f / total);

        ((TextView) findViewById(R.id.tvOverallPercent)).setText(getString(R.string.percent_fmt, pct));
        ((TextView) findViewById(R.id.tvOverallDetail)).setText(getString(R.string.overall_detail_fmt, done, total));
        ((ProgressBar) findViewById(R.id.progressOverall)).setProgress(pct);
        ((TextView) findViewById(R.id.tvTotalMinutes)).setText(String.valueOf(db.totalMinutes()));
        ((TextView) findViewById(R.id.tvTotalSessions)).setText(String.valueOf(db.countSessions()));

        buildTable(db.getCourseStats());
    }

    private void buildTable(List<CourseStat> stats) {
        TableLayout table = findViewById(R.id.tableStats);
        // Keep the header row (index 0), rebuild the rest.
        if (table.getChildCount() > 1) {
            table.removeViews(1, table.getChildCount() - 1);
        }
        findViewById(R.id.tvStatsEmpty).setVisibility(stats.isEmpty() ? View.VISIBLE : View.GONE);

        int pad = getResources().getDimensionPixelSize(R.dimen.table_cell_padding);
        for (int i = 0; i < stats.size(); i++) {
            CourseStat s = stats.get(i);
            TableRow row = new TableRow(this);
            if (i % 2 == 1) row.setBackgroundColor(ContextCompat.getColor(this, R.color.table_stripe));
            row.addView(cell(s.code, pad, true, Gravity.START));
            row.addView(cell(String.valueOf(s.totalTasks), pad, false, Gravity.CENTER));
            row.addView(cell(String.valueOf(s.doneTasks), pad, false, Gravity.CENTER));
            row.addView(cell(getString(R.string.percent_fmt, s.getProgressPercent()), pad, false, Gravity.CENTER));
            row.addView(cell(String.valueOf(s.minutes), pad, false, Gravity.END));
            table.addView(row);
        }
    }

    private TextView cell(String text, int pad, boolean bold, int gravity) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setPadding(pad, pad, pad, pad);
        tv.setGravity(gravity);
        tv.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        tv.setTextSize(14);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
