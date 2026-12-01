package com.example.studynest;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studynest.data.Course;
import com.example.studynest.data.DateUtils;
import com.example.studynest.data.InsetsHelper;
import com.example.studynest.data.StudyDbHelper;
import com.example.studynest.data.StudyTask;
import com.example.studynest.dialogs.DatePickerDialogFragment;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

/** Form that validates the input and INSERTs a new task into SQLite. */
public class AddTaskActivity extends AppCompatActivity {

    public static final String EXTRA_PRESELECT_COURSE_ID = "extra_preselect_course_id";
    private static final String STATE_DUE_DATE = "state_due_date";

    private StudyDbHelper db;
    private List<Course> courses;

    private TextInputLayout layoutTitle;
    private TextInputEditText etTitle;
    private TextInputEditText etNotes;
    private Spinner spinnerCourse;
    private Spinner spinnerType;
    private RadioGroup rgPriority;
    private Button btnDueDate;
    private String dueDate;   // yyyy-MM-dd, null until chosen

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        InsetsHelper.padForSystemBars(this);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = StudyDbHelper.getInstance(this);
        layoutTitle = findViewById(R.id.layoutTaskTitle);
        etTitle = findViewById(R.id.etTaskTitle);
        etNotes = findViewById(R.id.etTaskNotes);
        spinnerCourse = findViewById(R.id.spinnerCourse);
        spinnerType = findViewById(R.id.spinnerType);
        rgPriority = findViewById(R.id.rgPriority);
        btnDueDate = findViewById(R.id.btnDueDate);

        ArrayAdapter<CharSequence> typeAdapter = ArrayAdapter.createFromResource(this,
                R.array.task_types, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);

        if (savedInstanceState != null) {
            dueDate = savedInstanceState.getString(STATE_DUE_DATE);
        }
        updateDueDateButton();

        btnDueDate.setOnClickListener(v ->
                new DatePickerDialogFragment().show(getSupportFragmentManager(), DatePickerDialogFragment.TAG));

        getSupportFragmentManager().setFragmentResultListener(DatePickerDialogFragment.REQUEST_KEY, this,
                (key, result) -> {
                    dueDate = DateUtils.toDbDate(
                            result.getInt(DatePickerDialogFragment.RESULT_YEAR),
                            result.getInt(DatePickerDialogFragment.RESULT_MONTH),
                            result.getInt(DatePickerDialogFragment.RESULT_DAY));
                    updateDueDateButton();
                });

        findViewById(R.id.btnSaveTask).setOnClickListener(v -> saveTask());
        findViewById(R.id.btnGoToCourses).setOnClickListener(v ->
                startActivity(new Intent(this, CoursesActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload courses in case the user just added one from the "no courses" shortcut.
        loadCourses();
    }

    private void loadCourses() {
        long preselect = getIntent().getLongExtra(EXTRA_PRESELECT_COURSE_ID, -1);
        long current = spinnerCourse.getSelectedItem() instanceof Course
                ? ((Course) spinnerCourse.getSelectedItem()).getId() : preselect;

        courses = db.getAllCourses();
        boolean hasCourses = !courses.isEmpty();
        findViewById(R.id.cardNoCourses).setVisibility(hasCourses ? View.GONE : View.VISIBLE);
        findViewById(R.id.formContainer).setVisibility(hasCourses ? View.VISIBLE : View.GONE);

        ArrayAdapter<Course> courseAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, courses);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourse.setAdapter(courseAdapter);
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId() == current) {
                spinnerCourse.setSelection(i);
                break;
            }
        }
    }

    private void updateDueDateButton() {
        btnDueDate.setText(dueDate == null ? getString(R.string.hint_pick_date)
                : DateUtils.toDisplay(dueDate));
    }

    private void saveTask() {
        String title = etTitle.getText() == null ? "" : etTitle.getText().toString().trim();
        String notes = etNotes.getText() == null ? "" : etNotes.getText().toString().trim();

        layoutTitle.setError(null);
        if (TextUtils.isEmpty(title)) {
            layoutTitle.setError(getString(R.string.error_required));
            etTitle.requestFocus();
            return;
        }
        if (dueDate == null) {
            Toast.makeText(this, R.string.toast_pick_date, Toast.LENGTH_SHORT).show();
            return;
        }
        Course course = (Course) spinnerCourse.getSelectedItem();
        if (course == null) {
            Toast.makeText(this, R.string.toast_need_course, Toast.LENGTH_SHORT).show();
            return;
        }

        int priority;
        int checked = rgPriority.getCheckedRadioButtonId();
        if (checked == R.id.rbHigh) priority = StudyTask.PRIORITY_HIGH;
        else if (checked == R.id.rbLow) priority = StudyTask.PRIORITY_LOW;
        else priority = StudyTask.PRIORITY_MEDIUM;

        StudyTask task = new StudyTask(-1, course.getId(), title,
                spinnerType.getSelectedItem().toString(), dueDate, priority, notes, false);
        long id = db.insertTask(task);
        if (id > 0) {
            Toast.makeText(this, getString(R.string.toast_task_added, title), Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.toast_error, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_DUE_DATE, dueDate);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
