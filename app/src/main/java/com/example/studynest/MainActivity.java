package com.example.studynest;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studynest.data.InsetsHelper;
import com.example.studynest.data.StudyDbHelper;

import java.util.Calendar;

/** Dashboard: live counters from the database and navigation to every screen. */
public class MainActivity extends AppCompatActivity {

    private StudyDbHelper db;
    private TextView tvCourses;
    private TextView tvPending;
    private TextView tvMinutes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        View header = findViewById(R.id.headerContainer);
        InsetsHelper.padForSystemBars(this, header, header.getPaddingTop());

        db = StudyDbHelper.getInstance(this);
        tvCourses = findViewById(R.id.tvStatCourses);
        tvPending = findViewById(R.id.tvStatPending);
        tvMinutes = findViewById(R.id.tvStatMinutes);

        TextView greeting = findViewById(R.id.tvGreeting);
        greeting.setText(greetingForNow());

        // Explicit intents to the other activities.
        findViewById(R.id.cardCourses).setOnClickListener(v ->
                startActivity(new Intent(this, CoursesActivity.class)));
        findViewById(R.id.cardTasks).setOnClickListener(v ->
                startActivity(new Intent(this, TasksActivity.class)));
        findViewById(R.id.cardAddTask).setOnClickListener(v ->
                startActivity(new Intent(this, AddTaskActivity.class)));
        findViewById(R.id.cardFocus).setOnClickListener(v ->
                startActivity(new Intent(this, FocusActivity.class)));
        findViewById(R.id.cardStats).setOnClickListener(v ->
                startActivity(new Intent(this, StatsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh every time we come back so the numbers are always current.
        tvCourses.setText(String.valueOf(db.countCourses()));
        tvPending.setText(String.valueOf(db.countPendingTasks()));
        tvMinutes.setText(String.valueOf(db.totalMinutes()));
    }

    private String greetingForNow() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return getString(R.string.greeting_morning);
        if (hour < 18) return getString(R.string.greeting_afternoon);
        return getString(R.string.greeting_evening);
    }
}
