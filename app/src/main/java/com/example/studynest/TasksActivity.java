package com.example.studynest;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studynest.adapters.TaskAdapter;
import com.example.studynest.data.InsetsHelper;
import com.example.studynest.data.StudyDbHelper;
import com.example.studynest.data.StudyTask;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

/**
 * Shows tasks in a RecyclerView with a live SEARCH box.
 * When opened from a course card it receives the course id/title via Intent
 * extras and shows only that course's tasks.
 */
public class TasksActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    public static final String EXTRA_COURSE_ID = "extra_course_id";
    public static final String EXTRA_COURSE_TITLE = "extra_course_title";

    private StudyDbHelper db;
    private TaskAdapter adapter;
    private TextInputEditText etSearch;
    private TextView tvEmpty;
    private TextView tvResultCount;
    private long courseId = -1;   // -1 = all courses

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);
        InsetsHelper.padForSystemBars(this);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = StudyDbHelper.getInstance(this);

        // Data received from CoursesActivity.
        courseId = getIntent().getLongExtra(EXTRA_COURSE_ID, -1);
        String courseTitle = getIntent().getStringExtra(EXTRA_COURSE_TITLE);
        TextView tvFilter = findViewById(R.id.tvCourseFilter);
        if (courseId > 0 && courseTitle != null) {
            setTitle(R.string.title_course_tasks);
            tvFilter.setText(getString(R.string.showing_course_fmt, courseTitle));
            tvFilter.setVisibility(View.VISIBLE);
        } else {
            tvFilter.setVisibility(View.GONE);
        }

        tvEmpty = findViewById(R.id.tvEmptyTasks);
        tvResultCount = findViewById(R.id.tvResultCount);
        etSearch = findViewById(R.id.etSearch);

        RecyclerView recycler = findViewById(R.id.recyclerTasks);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this);
        recycler.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { loadTasks(); }
        });

        FloatingActionButton fab = findViewById(R.id.fabAddTask);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddTaskActivity.class);
            // Pre-select this course in the form when we are filtered by course.
            intent.putExtra(AddTaskActivity.EXTRA_PRESELECT_COURSE_ID, courseId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        String keyword = etSearch.getText() == null ? "" : etSearch.getText().toString();
        List<StudyTask> tasks = (keyword.trim().isEmpty() && courseId <= 0)
                ? db.getAllTasks()
                : db.searchTasks(keyword, courseId);
        adapter.setTasks(tasks);

        tvResultCount.setText(getResources().getQuantityString(R.plurals.tasks_found, tasks.size(), tasks.size()));
        if (tasks.isEmpty()) {
            tvEmpty.setText(keyword.trim().isEmpty() ? R.string.empty_tasks : R.string.empty_search);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    /** Opens the details screen, passing the task id through the Intent. */
    @Override
    public void onTaskClick(StudyTask task) {
        Intent intent = new Intent(this, TaskDetailActivity.class);
        intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID, task.getId());
        startActivity(intent);
    }

    @Override
    public void onTaskCheckedChanged(StudyTask task, boolean done) {
        db.setTaskDone(task.getId(), done);
        Toast.makeText(this, done ? getString(R.string.toast_task_done, task.getTitle())
                : getString(R.string.toast_task_reopened, task.getTitle()), Toast.LENGTH_SHORT).show();
        // Post the reload so we don't change the list while RecyclerView is still handling the click.
        etSearch.post(this::loadTasks);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
