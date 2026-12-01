package com.example.studynest.data;

/** An assignment, exam, quiz or project that belongs to a course. */
public class StudyTask {
    public static final int PRIORITY_LOW = 1;
    public static final int PRIORITY_MEDIUM = 2;
    public static final int PRIORITY_HIGH = 3;

    private long id;
    private long courseId;
    private String courseCode;   // joined from the courses table for display
    private String courseName;
    private String title;
    private String type;
    private String dueDate;      // stored as yyyy-MM-dd so it sorts correctly
    private int priority;
    private String notes;
    private boolean done;

    public StudyTask(long id, long courseId, String title, String type,
                     String dueDate, int priority, String notes, boolean done) {
        this.id = id;
        this.courseId = courseId;
        this.title = title;
        this.type = type;
        this.dueDate = dueDate;
        this.priority = priority;
        this.notes = notes;
        this.done = done;
    }

    public long getId() { return id; }
    public long getCourseId() { return courseId; }
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public String getTitle() { return title; }
    public String getType() { return type; }
    public String getDueDate() { return dueDate; }
    public int getPriority() { return priority; }
    public String getNotes() { return notes; }
    public boolean isDone() { return done; }

    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public void setDone(boolean done) { this.done = done; }

    public String getPriorityLabel() {
        switch (priority) {
            case PRIORITY_HIGH: return "High";
            case PRIORITY_MEDIUM: return "Medium";
            default: return "Low";
        }
    }
}
