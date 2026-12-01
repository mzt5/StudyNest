package com.example.studynest;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studynest.adapters.CourseAdapter;
import com.example.studynest.data.Course;
import com.example.studynest.data.InsetsHelper;
import com.example.studynest.data.StudyDbHelper;
import com.example.studynest.dialogs.AddCourseDialogFragment;
import com.example.studynest.dialogs.ConfirmDialogFragment;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/** Lists all courses (SELECT ALL), adds (INSERT) and deletes (DELETE) them. */
public class CoursesActivity extends AppCompatActivity implements CourseAdapter.OnCourseActionListener {

    private static final String REQUEST_DELETE_COURSE = "delete_course";

    private StudyDbHelper db;
    private CourseAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_courses);
        InsetsHelper.padForSystemBars(this);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = StudyDbHelper.getInstance(this);
        tvEmpty = findViewById(R.id.tvEmptyCourses);

        RecyclerView recycler = findViewById(R.id.recyclerCourses);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CourseAdapter(this);
        recycler.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAddCourse);
        fab.setOnClickListener(v ->
                new AddCourseDialogFragment().show(getSupportFragmentManager(), AddCourseDialogFragment.TAG));

        // Result of the "Add course" input dialog -> INSERT.
        getSupportFragmentManager().setFragmentResultListener(AddCourseDialogFragment.REQUEST_KEY, this,
                (key, result) -> {
                    Course course = new Course(
                            result.getString(AddCourseDialogFragment.RESULT_NAME),
                            result.getString(AddCourseDialogFragment.RESULT_CODE),
                            result.getString(AddCourseDialogFragment.RESULT_INSTRUCTOR));
                    long id = db.insertCourse(course);
                    if (id > 0) {
                        Toast.makeText(this, getString(R.string.toast_course_added, course.getCode()),
                                Toast.LENGTH_SHORT).show();
                        loadCourses();
                    } else {
                        Toast.makeText(this, R.string.toast_error, Toast.LENGTH_SHORT).show();
                    }
                });

        // Result of the delete confirmation dialog -> DELETE.
        getSupportFragmentManager().setFragmentResultListener(REQUEST_DELETE_COURSE, this,
                (key, result) -> {
                    long id = result.getLong(ConfirmDialogFragment.RESULT_ITEM_ID);
                    if (db.deleteCourse(id) > 0) {
                        Toast.makeText(this, R.string.toast_course_deleted, Toast.LENGTH_SHORT).show();
                    }
                    loadCourses();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCourses();
    }

    private void loadCourses() {
        List<Course> courses = db.getAllCourses();
        adapter.setCourses(courses);
        tvEmpty.setVisibility(courses.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Tapping a course opens its tasks; the id and name are passed with the Intent. */
    @Override
    public void onCourseClick(Course course) {
        Intent intent = new Intent(this, TasksActivity.class);
        intent.putExtra(TasksActivity.EXTRA_COURSE_ID, course.getId());
        intent.putExtra(TasksActivity.EXTRA_COURSE_TITLE, course.toString());
        startActivity(intent);
    }

    @Override
    public void onCourseDelete(Course course) {
        ConfirmDialogFragment.newInstance(
                REQUEST_DELETE_COURSE,
                getString(R.string.dialog_delete_course_title),
                getString(R.string.dialog_delete_course_msg, course.getCode(), course.getTaskCount()),
                getString(R.string.action_delete),
                course.getId()
        ).show(getSupportFragmentManager(), ConfirmDialogFragment.TAG);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
