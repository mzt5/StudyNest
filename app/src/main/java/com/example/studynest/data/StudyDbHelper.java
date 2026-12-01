package com.example.studynest.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * SQLite database for StudyNest.
 * Tables: courses, tasks (FK -> courses), sessions (FK -> courses).
 * Provides Insert, Delete, Select All and Search operations used by the UI.
 */
public class StudyDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "studynest.db";
    private static final int DB_VERSION = 1;

    // courses
    public static final String T_COURSES = "courses";
    public static final String C_ID = "_id";
    public static final String C_NAME = "name";
    public static final String C_CODE = "code";
    public static final String C_INSTRUCTOR = "instructor";

    // tasks
    public static final String T_TASKS = "tasks";
    public static final String T_COURSE_ID = "course_id";
    public static final String T_TITLE = "title";
    public static final String T_TYPE = "type";
    public static final String T_DUE = "due_date";
    public static final String T_PRIORITY = "priority";
    public static final String T_NOTES = "notes";
    public static final String T_DONE = "done";

    // focus sessions
    public static final String T_SESSIONS = "sessions";
    public static final String S_COURSE_ID = "course_id";
    public static final String S_MINUTES = "minutes";
    public static final String S_DATE = "session_date";

    private static StudyDbHelper instance;

    /** One shared helper for the whole app avoids leaking connections. */
    public static synchronized StudyDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new StudyDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private StudyDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Needed so deleting a course also deletes its tasks and sessions.
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_COURSES + " ("
                + C_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + C_NAME + " TEXT NOT NULL, "
                + C_CODE + " TEXT NOT NULL, "
                + C_INSTRUCTOR + " TEXT)");

        db.execSQL("CREATE TABLE " + T_TASKS + " ("
                + C_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + T_COURSE_ID + " INTEGER NOT NULL REFERENCES " + T_COURSES + "(" + C_ID + ") ON DELETE CASCADE, "
                + T_TITLE + " TEXT NOT NULL, "
                + T_TYPE + " TEXT NOT NULL, "
                + T_DUE + " TEXT NOT NULL, "
                + T_PRIORITY + " INTEGER NOT NULL DEFAULT 2, "
                + T_NOTES + " TEXT, "
                + T_DONE + " INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE " + T_SESSIONS + " ("
                + C_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + S_COURSE_ID + " INTEGER NOT NULL REFERENCES " + T_COURSES + "(" + C_ID + ") ON DELETE CASCADE, "
                + S_MINUTES + " INTEGER NOT NULL, "
                + S_DATE + " TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_SESSIONS);
        db.execSQL("DROP TABLE IF EXISTS " + T_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + T_COURSES);
        onCreate(db);
    }

    // ---------------------------------------------------------------- courses

    /** INSERT a course. Returns the new row id, or -1 on failure. */
    public long insertCourse(Course course) {
        ContentValues values = new ContentValues();
        values.put(C_NAME, course.getName());
        values.put(C_CODE, course.getCode());
        values.put(C_INSTRUCTOR, course.getInstructor());
        return getWritableDatabase().insert(T_COURSES, null, values);
    }

    /** SELECT ALL courses together with how many tasks each one has. */
    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT c." + C_ID + ", c." + C_NAME + ", c." + C_CODE + ", c." + C_INSTRUCTOR + ", "
                + "COUNT(t." + C_ID + "), "
                + "COALESCE(SUM(CASE WHEN t." + T_DONE + " = 0 THEN 1 ELSE 0 END), 0) "
                + "FROM " + T_COURSES + " c LEFT JOIN " + T_TASKS + " t ON t." + T_COURSE_ID + " = c." + C_ID + " "
                + "GROUP BY c." + C_ID + " ORDER BY c." + C_CODE + " COLLATE NOCASE";
        try (Cursor c = getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                Course course = new Course(c.getLong(0), c.getString(1), c.getString(2), c.getString(3));
                course.setTaskCount(c.getInt(4));
                course.setPendingCount(c.getInt(5));
                list.add(course);
            }
        }
        return list;
    }

    /** DELETE a course (its tasks and sessions are removed by ON DELETE CASCADE). */
    public int deleteCourse(long courseId) {
        return getWritableDatabase().delete(T_COURSES, C_ID + " = ?",
                new String[]{String.valueOf(courseId)});
    }

    public int countCourses() {
        return count("SELECT COUNT(*) FROM " + T_COURSES, null);
    }

    // ------------------------------------------------------------------ tasks

    /** INSERT a task. Returns the new row id, or -1 on failure. */
    public long insertTask(StudyTask task) {
        ContentValues values = new ContentValues();
        values.put(T_COURSE_ID, task.getCourseId());
        values.put(T_TITLE, task.getTitle());
        values.put(T_TYPE, task.getType());
        values.put(T_DUE, task.getDueDate());
        values.put(T_PRIORITY, task.getPriority());
        values.put(T_NOTES, task.getNotes());
        values.put(T_DONE, task.isDone() ? 1 : 0);
        return getWritableDatabase().insert(T_TASKS, null, values);
    }

    private static final String TASK_SELECT = "SELECT t." + C_ID + ", t." + T_COURSE_ID + ", t." + T_TITLE
            + ", t." + T_TYPE + ", t." + T_DUE + ", t." + T_PRIORITY + ", t." + T_NOTES + ", t." + T_DONE
            + ", c." + C_CODE + ", c." + C_NAME
            + " FROM " + T_TASKS + " t JOIN " + T_COURSES + " c ON c." + C_ID + " = t." + T_COURSE_ID;

    private static final String TASK_ORDER = " ORDER BY t." + T_DONE + " ASC, t." + T_DUE + " ASC, t."
            + T_PRIORITY + " DESC";

    /** SELECT ALL tasks (pending first, then by due date). */
    public List<StudyTask> getAllTasks() {
        return queryTasks(TASK_SELECT + TASK_ORDER, null);
    }

    /**
     * SEARCH tasks by keyword (title, type, notes, course code or name).
     * If courseId > 0 the search is limited to that course.
     */
    public List<StudyTask> searchTasks(String keyword, long courseId) {
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        StringBuilder sql = new StringBuilder(TASK_SELECT)
                .append(" WHERE (t.").append(T_TITLE).append(" LIKE ? OR t.").append(T_TYPE)
                .append(" LIKE ? OR t.").append(T_NOTES).append(" LIKE ? OR c.").append(C_CODE)
                .append(" LIKE ? OR c.").append(C_NAME).append(" LIKE ?)");
        List<String> args = new ArrayList<>();
        for (int i = 0; i < 5; i++) args.add(like);
        if (courseId > 0) {
            sql.append(" AND t.").append(T_COURSE_ID).append(" = ?");
            args.add(String.valueOf(courseId));
        }
        sql.append(TASK_ORDER);
        return queryTasks(sql.toString(), args.toArray(new String[0]));
    }

    /** SELECT a single task by id, or null if it no longer exists. */
    public StudyTask getTask(long taskId) {
        List<StudyTask> list = queryTasks(TASK_SELECT + " WHERE t." + C_ID + " = ?",
                new String[]{String.valueOf(taskId)});
        return list.isEmpty() ? null : list.get(0);
    }

    /** DELETE a task. */
    public int deleteTask(long taskId) {
        return getWritableDatabase().delete(T_TASKS, C_ID + " = ?",
                new String[]{String.valueOf(taskId)});
    }

    /** Mark a task as done / not done. */
    public void setTaskDone(long taskId, boolean done) {
        ContentValues values = new ContentValues();
        values.put(T_DONE, done ? 1 : 0);
        getWritableDatabase().update(T_TASKS, values, C_ID + " = ?",
                new String[]{String.valueOf(taskId)});
    }

    public int countPendingTasks() {
        return count("SELECT COUNT(*) FROM " + T_TASKS + " WHERE " + T_DONE + " = 0", null);
    }

    public int countAllTasks() {
        return count("SELECT COUNT(*) FROM " + T_TASKS, null);
    }

    public int countDoneTasks() {
        return count("SELECT COUNT(*) FROM " + T_TASKS + " WHERE " + T_DONE + " = 1", null);
    }

    private List<StudyTask> queryTasks(String sql, String[] args) {
        List<StudyTask> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                StudyTask task = new StudyTask(c.getLong(0), c.getLong(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getInt(5), c.getString(6), c.getInt(7) == 1);
                task.setCourseCode(c.getString(8));
                task.setCourseName(c.getString(9));
                list.add(task);
            }
        }
        return list;
    }

    // --------------------------------------------------------------- sessions

    /** INSERT a finished focus session. */
    public long insertSession(long courseId, int minutes) {
        ContentValues values = new ContentValues();
        values.put(S_COURSE_ID, courseId);
        values.put(S_MINUTES, minutes);
        values.put(S_DATE, new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
        return getWritableDatabase().insert(T_SESSIONS, null, values);
    }

    public int totalMinutes() {
        return count("SELECT COALESCE(SUM(" + S_MINUTES + "), 0) FROM " + T_SESSIONS, null);
    }

    public int countSessions() {
        return count("SELECT COUNT(*) FROM " + T_SESSIONS, null);
    }

    // ------------------------------------------------------------------ stats

    /** Per-course progress and study minutes for the statistics table. */
    public List<CourseStat> getCourseStats() {
        List<CourseStat> list = new ArrayList<>();
        String sql = "SELECT c." + C_CODE + ", c." + C_NAME + ", "
                + "(SELECT COUNT(*) FROM " + T_TASKS + " t WHERE t." + T_COURSE_ID + " = c." + C_ID + "), "
                + "(SELECT COUNT(*) FROM " + T_TASKS + " t WHERE t." + T_COURSE_ID + " = c." + C_ID
                + " AND t." + T_DONE + " = 1), "
                + "(SELECT COALESCE(SUM(s." + S_MINUTES + "), 0) FROM " + T_SESSIONS + " s WHERE s."
                + S_COURSE_ID + " = c." + C_ID + ") "
                + "FROM " + T_COURSES + " c ORDER BY c." + C_CODE + " COLLATE NOCASE";
        try (Cursor c = getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                list.add(new CourseStat(c.getString(0), c.getString(1), c.getInt(2), c.getInt(3), c.getInt(4)));
            }
        }
        return list;
    }

    private int count(String sql, String[] args) {
        try (Cursor c = getReadableDatabase().rawQuery(sql, args)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }
}
