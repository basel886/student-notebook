package com.basel.studentnotebook.models;

public class Lecture {

    public static final String TABLE_NAME = "lecture";
    public static final String COL_ID = "id";
    public static final String COL_SUBJECT_ID = "subject_id";
    public static final String COL_DAY = "day";
    public static final String COL_TIME = "time";
    public static final String COL_ROOM = "room";

    public static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_SUBJECT_ID + " INTEGER NOT NULL REFERENCES subject(id), "
            + COL_DAY + " INTEGER NOT NULL, "
            + COL_TIME + " TEXT NOT NULL, "
            + COL_ROOM + " TEXT"
            + ");";

    private int id;
    private int subjectId;
    private int day;
    private String time;
    private String room;
    private String subjectName;

    public Lecture() {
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

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }
}
