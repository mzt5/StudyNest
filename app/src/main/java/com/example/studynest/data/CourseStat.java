package com.example.studynest.data;

/** One row of the statistics table: progress and study time per course. */
public class CourseStat {
    public final String code;
    public final String name;
    public final int totalTasks;
    public final int doneTasks;
    public final int minutes;

    public CourseStat(String code, String name, int totalTasks, int doneTasks, int minutes) {
        this.code = code;
        this.name = name;
        this.totalTasks = totalTasks;
        this.doneTasks = doneTasks;
        this.minutes = minutes;
    }

    public int getProgressPercent() {
        return totalTasks == 0 ? 0 : Math.round(doneTasks * 100f / totalTasks);
    }
}
