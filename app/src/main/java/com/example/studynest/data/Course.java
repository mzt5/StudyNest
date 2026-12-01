package com.example.studynest.data;

import androidx.annotation.NonNull;

/** A university course the student is taking. */
public class Course {
    private long id;
    private String name;
    private String code;
    private String instructor;
    private int taskCount;     // filled by queries that join with tasks
    private int pendingCount;

    public Course(long id, String name, String code, String instructor) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.instructor = instructor;
    }

    public Course(String name, String code, String instructor) {
        this(-1, name, code, instructor);
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public String getInstructor() { return instructor; }
    public int getTaskCount() { return taskCount; }
    public int getPendingCount() { return pendingCount; }

    public void setId(long id) { this.id = id; }
    public void setTaskCount(int taskCount) { this.taskCount = taskCount; }
    public void setPendingCount(int pendingCount) { this.pendingCount = pendingCount; }

    /** Used by the Spinner adapters to show the course. */
    @NonNull
    @Override
    public String toString() {
        return code + " – " + name;
    }
}
