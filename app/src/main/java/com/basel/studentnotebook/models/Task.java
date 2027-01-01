package com.basel.studentnotebook.models;

public class Task {

    public static final String TABLE_NAME = "task";
    public static final String COL_ID = "id";
    public static final String COL_SUBJECT_ID = "subject_id";
    public static final String COL_TITLE = "title";
    public static final String COL_DATE = "date";
    public static final String COL_DONE = "done";

    public static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_SUBJECT_ID + " INTEGER NOT NULL REFERENCES subject(id), "
            + COL_TITLE + " TEXT NOT NULL, "
            + COL_DATE + " TEXT NOT NULL, "
            + COL_DONE + " INTEGER NOT NULL"
            + ");";

    private int id;
    private int subjectId;
    private String title;
    private String date;
    private boolean done;
    private String subjectName;

    public Task() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }
}
