package com.example.studynest;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.studynest.adapters.TaskAdapter;
import com.example.studynest.data.DateUtils;
import com.example.studynest.data.InsetsHelper;
import com.example.studynest.data.StudyDbHelper;
import com.example.studynest.data.StudyTask;
import com.example.studynest.dialogs.ConfirmDialogFragment;
import com.google.android.material.button.MaterialButton;

/** Shows one task (id received via Intent) in a TableLayout, with done / delete / focus actions. */
public class TaskDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";
    private static final String REQUEST_DELETE_TASK = "delete_task";

    private StudyDbHelper db;
    private long taskId;
    private StudyTask task;

    private TextView tvTitle;
    private TextView tvCourse;
    private TextView tvType;
    private TextView tvDue;
    private TextView tvCountdown;
    private TextView tvPriority;
    private TextView tvStatus;
    private TextView tvNotes;
    private MaterialButton btnToggleDone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);
        InsetsHelper.padForSystemBars(this);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = StudyDbHelper.getInstance(this);
        taskId = getIntent().getLongExtra(EXTRA_TASK_ID, -1);

        tvTitle = findViewById(R.id.tvDetailTitle);
        tvCourse = findViewById(R.id.tvDetailCourse);
        tvType = findViewById(R.id.tvDetailType);
        tvDue = findViewById(R.id.tvDetailDue);
        tvCountdown = findViewById(R.id.tvDetailCountdown);
        tvPriority = findViewById(R.id.tvDetailPriority);
        tvStatus = findViewById(R.id.tvDetailStatus);
        tvNotes = findViewById(R.id.tvDetailNotes);
        btnToggleDone = findViewById(R.id.btnToggleDone);

        btnToggleDone.setOnClickListener(v -> {
            boolean nowDone = !task.isDone();
            db.setTaskDone(taskId, nowDone);
            Toast.makeText(this, nowDone ? getString(R.string.toast_task_done, task.getTitle())
                    : getString(R.string.toast_task_reopened, task.getTitle()), Toast.LENGTH_SHORT).show();
            loadTask();
        });

        findViewById(R.id.btnDeleteTask).setOnClickListener(v ->
                ConfirmDialogFragment.newInstance(REQUEST_DELETE_TASK,
                        getString(R.string.dialog_delete_task_title),
                        getString(R.string.dialog_delete_task_msg, task.getTitle()),
                        getString(R.string.action_delete), taskId)
                        .show(getSupportFragmentManager(), ConfirmDialogFragment.TAG));

        getSupportFragmentManager().setFragmentResultListener(REQUEST_DELETE_TASK, this, (key, result) -> {
            db.deleteTask(result.getLong(ConfirmDialogFragment.RESULT_ITEM_ID));
            Toast.makeText(this, R.string.toast_task_deleted, Toast.LENGTH_SHORT).show();
            finish();
        });

        // Pass the task's course on to the focus timer.
        findViewById(R.id.btnStudyNow).setOnClickListener(v -> {
            Intent intent = new Intent(this, FocusActivity.class);
            intent.putExtra(FocusActivity.EXTRA_COURSE_ID, task.getCourseId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTask();
    }

    private void loadTask() {
        task = db.getTask(taskId);
        if (task == null) {
            // The task was removed (e.g. its course was deleted) – nothing to show.
            Toast.makeText(this, R.string.toast_task_missing, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        tvTitle.setText(task.getTitle());
        tvCourse.setText(getString(R.string.course_full_fmt, task.getCourseCode(), task.getCourseName()));
        tvType.setText(task.getType());
        tvDue.setText(DateUtils.toDisplay(task.getDueDate()));
        tvPriority.setText(task.getPriorityLabel());
        tvPriority.setTextColor(ContextCompat.getColor(this, TaskAdapter.priorityColor(task.getPriority())));

        if (task.isDone()) {
            tvStatus.setText(R.string.status_completed);
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.success));
            tvCountdown.setText("—");
            btnToggleDone.setText(R.string.action_mark_pending);
        } else {
            tvStatus.setText(R.string.status_pending);
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.priority_medium));
            tvCountdown.setText(DateUtils.describe(task.getDueDate()));
            btnToggleDone.setText(R.string.action_mark_done);
        }

        String notes = task.getNotes();
        tvNotes.setText(notes == null || notes.isEmpty() ? getString(R.string.no_notes) : notes);
        findViewById(R.id.btnStudyNow).setVisibility(task.isDone() ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
