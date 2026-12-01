package com.example.studynest;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studynest.data.Course;
import com.example.studynest.data.InsetsHelper;
import com.example.studynest.data.StudyDbHelper;
import com.example.studynest.dialogs.ConfirmDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.List;
import java.util.Locale;

/**
 * Pomodoro-style focus timer. Every finished (or early-stopped and confirmed)
 * session is INSERTed into the sessions table and counted in the statistics.
 */
public class FocusActivity extends AppCompatActivity {

    public static final String EXTRA_COURSE_ID = "extra_focus_course_id";
    private static final String REQUEST_SAVE_PARTIAL = "save_partial_session";

    private StudyDbHelper db;
    private Spinner spinnerCourse;
    private RadioGroup rgDuration;
    private TextView tvTimer;
    private TextView tvTimerLabel;
    private CircularProgressIndicator progress;
    private MaterialButton btnStartPause;
    private MaterialButton btnStop;

    private CountDownTimer timer;
    private long totalMillis;
    private long remainingMillis;
    private boolean running;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus);
        InsetsHelper.padForSystemBars(this);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = StudyDbHelper.getInstance(this);
        spinnerCourse = findViewById(R.id.spinnerFocusCourse);
        rgDuration = findViewById(R.id.rgDuration);
        tvTimer = findViewById(R.id.tvTimer);
        tvTimerLabel = findViewById(R.id.tvTimerLabel);
        progress = findViewById(R.id.progressTimer);
        btnStartPause = findViewById(R.id.btnStartPause);
        btnStop = findViewById(R.id.btnStop);

        loadCourses();
        resetTimer();

        rgDuration.setOnCheckedChangeListener((group, checkedId) -> resetTimer());
        btnStartPause.setOnClickListener(v -> {
            if (running) pauseTimer(); else startTimer();
        });
        btnStop.setOnClickListener(v -> stopEarly());
        findViewById(R.id.btnFocusGoToCourses).setOnClickListener(v ->
                startActivity(new Intent(this, CoursesActivity.class)));

        getSupportFragmentManager().setFragmentResultListener(REQUEST_SAVE_PARTIAL, this, (key, result) -> {
            int minutes = (int) result.getLong(ConfirmDialogFragment.RESULT_ITEM_ID);
            saveSession(minutes);
            resetTimer();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!running && spinnerCourse.getAdapter() != null && spinnerCourse.getAdapter().getCount() == 0) {
            loadCourses();   // user may have just added a course
        }
    }

    private void loadCourses() {
        List<Course> courses = db.getAllCourses();
        boolean hasCourses = !courses.isEmpty();
        findViewById(R.id.cardFocusNoCourses).setVisibility(hasCourses ? View.GONE : View.VISIBLE);
        findViewById(R.id.focusContent).setVisibility(hasCourses ? View.VISIBLE : View.GONE);

        ArrayAdapter<Course> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, courses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourse.setAdapter(adapter);

        long wanted = getIntent().getLongExtra(EXTRA_COURSE_ID, -1);
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId() == wanted) {
                spinnerCourse.setSelection(i);
                break;
            }
        }
    }

    private int selectedMinutes() {
        int id = rgDuration.getCheckedRadioButtonId();
        if (id == R.id.rbDuration1) return 1;
        if (id == R.id.rbDuration50) return 50;
        return 25;
    }

    private void resetTimer() {
        if (timer != null) timer.cancel();
        running = false;
        totalMillis = selectedMinutes() * 60_000L;
        remainingMillis = totalMillis;
        updateTimerUi();
        btnStartPause.setText(R.string.action_start);
        btnStop.setEnabled(false);
        setInputsEnabled(true);
        tvTimerLabel.setText(R.string.timer_ready);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private void startTimer() {
        if (spinnerCourse.getSelectedItem() == null) {
            Toast.makeText(this, R.string.toast_need_course, Toast.LENGTH_SHORT).show();
            return;
        }
        running = true;
        setInputsEnabled(false);
        btnStartPause.setText(R.string.action_pause);
        btnStop.setEnabled(true);
        tvTimerLabel.setText(R.string.timer_focusing);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        timer = new CountDownTimer(remainingMillis, 250) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMillis = millisUntilFinished;
                updateTimerUi();
            }

            @Override
            public void onFinish() {
                remainingMillis = 0;
                updateTimerUi();
                saveSession(selectedMinutes());
                resetTimer();
            }
        }.start();
    }

    private void pauseTimer() {
        if (timer != null) timer.cancel();
        running = false;
        btnStartPause.setText(R.string.action_resume);
        tvTimerLabel.setText(R.string.timer_paused);
    }

    /** Stopping early asks whether the minutes already studied should be saved. */
    private void stopEarly() {
        pauseTimer();
        int studied = (int) ((totalMillis - remainingMillis) / 60_000L);
        if (studied < 1) {
            Toast.makeText(this, R.string.toast_session_too_short, Toast.LENGTH_SHORT).show();
            resetTimer();
            return;
        }
        ConfirmDialogFragment.newInstance(REQUEST_SAVE_PARTIAL,
                getString(R.string.dialog_save_session_title),
                getResources().getQuantityString(R.plurals.dialog_save_session_msg, studied, studied),
                getString(R.string.action_save), studied)
                .show(getSupportFragmentManager(), ConfirmDialogFragment.TAG);
    }

    private void saveSession(int minutes) {
        Course course = (Course) spinnerCourse.getSelectedItem();
        if (course == null) return;
        db.insertSession(course.getId(), minutes);
        Toast.makeText(this, getResources().getQuantityString(R.plurals.toast_session_saved,
                minutes, minutes, course.getCode()), Toast.LENGTH_LONG).show();
    }

    private void updateTimerUi() {
        long secs = (remainingMillis + 999) / 1000;
        tvTimer.setText(String.format(Locale.US, "%02d:%02d", secs / 60, secs % 60));
        int pct = totalMillis == 0 ? 0 : (int) (remainingMillis * 1000 / totalMillis);
        progress.setMax(1000);
        progress.setProgress(pct);
    }

    private void setInputsEnabled(boolean enabled) {
        spinnerCourse.setEnabled(enabled);
        for (int i = 0; i < rgDuration.getChildCount(); i++) {
            rgDuration.getChildAt(i).setEnabled(enabled);
        }
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
