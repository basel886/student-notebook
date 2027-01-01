package com.basel.studentnotebook.models;

public class Subject {

    public static final String TABLE_NAME = "subject";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_TEACHER = "teacher";
    public static final String COL_HOURS = "hours";

    public static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_NAME + " TEXT NOT NULL, "
            + COL_TEACHER + " TEXT, "
            + COL_HOURS + " INTEGER NOT NULL"
            + ");";

    private int id;
    private String name;
    private String teacher;
    private int hours;
    private double average;

    public Subject() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public int getHours() {
        return hours;
    }

    public void setHours(int hours) {
        this.hours = hours;
    }

    public double getAverage() {
        return average;
    }

    public void setAverage(double average) {
        this.average = average;
    }
}
