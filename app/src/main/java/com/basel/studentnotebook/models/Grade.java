package com.basel.studentnotebook.models;

public class Grade {

    public static final String TABLE_NAME = "grade";
    public static final String COL_ID = "id";
    public static final String COL_SUBJECT_ID = "subject_id";
    public static final String COL_TITLE = "title";
    public static final String COL_SCORE = "score";
    public static final String COL_MAX_SCORE = "max_score";

    public static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_SUBJECT_ID + " INTEGER NOT NULL REFERENCES subject(id), "
            + COL_TITLE + " TEXT NOT NULL, "
            + COL_SCORE + " REAL NOT NULL, "
            + COL_MAX_SCORE + " REAL NOT NULL"
            + ");";

    private int id;
    private int subjectId;
    private String title;
    private double score;
    private double maxScore;

    public Grade() {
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

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public double getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(double maxScore) {
        this.maxScore = maxScore;
    }
}
