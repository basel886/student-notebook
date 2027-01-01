package com.basel.studentnotebook.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.basel.studentnotebook.models.Grade;
import com.basel.studentnotebook.models.Lecture;
import com.basel.studentnotebook.models.Subject;
import com.basel.studentnotebook.models.Task;

import java.util.ArrayList;

public class StudentDB extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "StudentNotebook";
    public static final int DATABASE_VERSION = 1;

    SQLiteDatabase db;

    public StudentDB(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        db = getWritableDatabase();
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(Subject.CREATE_TABLE);
        sqLiteDatabase.execSQL(Grade.CREATE_TABLE);
        sqLiteDatabase.execSQL(Task.CREATE_TABLE);
        sqLiteDatabase.execSQL(Lecture.CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + Lecture.TABLE_NAME);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + Task.TABLE_NAME);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + Grade.TABLE_NAME);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + Subject.TABLE_NAME);
        onCreate(sqLiteDatabase);
    }

    public boolean insertSubject(String name, String teacher, int hours) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(Subject.COL_NAME, name);
        contentValues.put(Subject.COL_TEACHER, teacher);
        contentValues.put(Subject.COL_HOURS, hours);
        long count = db.insert(Subject.TABLE_NAME, null, contentValues);
        return count > 0;
    }

    public boolean updateSubject(int id, String name, String teacher, int hours) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(Subject.COL_NAME, name);
        contentValues.put(Subject.COL_TEACHER, teacher);
        contentValues.put(Subject.COL_HOURS, hours);
        int count = db.update(Subject.TABLE_NAME, contentValues, Subject.COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        return count > 0;
    }

    public boolean deleteSubject(int id) {
        String[] args = new String[]{String.valueOf(id)};
        db.delete(Grade.TABLE_NAME, Grade.COL_SUBJECT_ID + " = ?", args);
        db.delete(Task.TABLE_NAME, Task.COL_SUBJECT_ID + " = ?", args);
        db.delete(Lecture.TABLE_NAME, Lecture.COL_SUBJECT_ID + " = ?", args);
        int count = db.delete(Subject.TABLE_NAME, Subject.COL_ID + " = ?", args);
        return count > 0;
    }

    public ArrayList<Subject> getAllSubjects() {
        ArrayList<Subject> subjects = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT * FROM " + Subject.TABLE_NAME
                + " ORDER BY " + Subject.COL_ID, null);
        if (c.moveToFirst()) {
            do {
                subjects.add(readSubject(c));
            } while (c.moveToNext());
        }
        c.close();
        return subjects;
    }

    public Subject getSubject(int id) {
        Subject subject = null;
        Cursor c = db.rawQuery("SELECT * FROM " + Subject.TABLE_NAME
                + " WHERE " + Subject.COL_ID + " = ?", new String[]{String.valueOf(id)});
        if (c.moveToFirst()) {
            subject = readSubject(c);
        }
        c.close();
        return subject;
    }

    private Subject readSubject(Cursor c) {
        Subject subject = new Subject();
        subject.setId(c.getInt(c.getColumnIndexOrThrow(Subject.COL_ID)));
        subject.setName(c.getString(c.getColumnIndexOrThrow(Subject.COL_NAME)));
        subject.setTeacher(c.getString(c.getColumnIndexOrThrow(Subject.COL_TEACHER)));
        subject.setHours(c.getInt(c.getColumnIndexOrThrow(Subject.COL_HOURS)));
        subject.setAverage(getSubjectAverage(subject.getId()));
        return subject;
    }

    public double getSubjectAverage(int subjectId) {
        double average = -1;
        Cursor c = db.rawQuery("SELECT SUM(" + Grade.COL_SCORE + "), SUM(" + Grade.COL_MAX_SCORE + ") FROM "
                + Grade.TABLE_NAME + " WHERE " + Grade.COL_SUBJECT_ID + " = ?", new String[]{String.valueOf(subjectId)});
        if (c.moveToFirst() && c.getDouble(1) > 0) {
            average = c.getDouble(0) / c.getDouble(1) * 100;
        }
        c.close();
        return average;
    }

    public double getGeneralAverage() {
        double total = 0;
        int hours = 0;
        for (Subject subject : getAllSubjects()) {
            if (subject.getAverage() >= 0) {
                total += subject.getAverage() * subject.getHours();
                hours += subject.getHours();
            }
        }
        if (hours == 0) {
            return -1;
        }
        return total / hours;
    }

    public boolean insertGrade(int subjectId, String title, double score, double maxScore) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(Grade.COL_SUBJECT_ID, subjectId);
        contentValues.put(Grade.COL_TITLE, title);
        contentValues.put(Grade.COL_SCORE, score);
        contentValues.put(Grade.COL_MAX_SCORE, maxScore);
        long count = db.insert(Grade.TABLE_NAME, null, contentValues);
        return count > 0;
    }

    public boolean deleteGrade(int id) {
        int count = db.delete(Grade.TABLE_NAME, Grade.COL_ID + " = ?", new String[]{String.valueOf(id)});
        return count > 0;
    }

    public ArrayList<Grade> getGrades(int subjectId) {
        ArrayList<Grade> grades = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT * FROM " + Grade.TABLE_NAME + " WHERE " + Grade.COL_SUBJECT_ID
                + " = ? ORDER BY " + Grade.COL_ID, new String[]{String.valueOf(subjectId)});
        if (c.moveToFirst()) {
            do {
                Grade grade = new Grade();
                grade.setId(c.getInt(c.getColumnIndexOrThrow(Grade.COL_ID)));
                grade.setSubjectId(c.getInt(c.getColumnIndexOrThrow(Grade.COL_SUBJECT_ID)));
                grade.setTitle(c.getString(c.getColumnIndexOrThrow(Grade.COL_TITLE)));
                grade.setScore(c.getDouble(c.getColumnIndexOrThrow(Grade.COL_SCORE)));
                grade.setMaxScore(c.getDouble(c.getColumnIndexOrThrow(Grade.COL_MAX_SCORE)));
                grades.add(grade);
            } while (c.moveToNext());
        }
        c.close();
        return grades;
    }

    public boolean insertTask(int subjectId, String title, String date) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(Task.COL_SUBJECT_ID, subjectId);
        contentValues.put(Task.COL_TITLE, title);
        contentValues.put(Task.COL_DATE, date);
        contentValues.put(Task.COL_DONE, 0);
        long count = db.insert(Task.TABLE_NAME, null, contentValues);
        return count > 0;
    }

    public boolean updateTask(int id, int subjectId, String title, String date) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(Task.COL_SUBJECT_ID, subjectId);
        contentValues.put(Task.COL_TITLE, title);
        contentValues.put(Task.COL_DATE, date);
        int count = db.update(Task.TABLE_NAME, contentValues, Task.COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        return count > 0;
    }

    public boolean updateTaskDone(int id, boolean done) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(Task.COL_DONE, done ? 1 : 0);
        int count = db.update(Task.TABLE_NAME, contentValues, Task.COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        return count > 0;
    }

    public boolean deleteTask(int id) {
        int count = db.delete(Task.TABLE_NAME, Task.COL_ID + " = ?", new String[]{String.valueOf(id)});
        return count > 0;
    }

    public ArrayList<Task> getAllTasks() {
        return readTasks("", null);
    }

    public ArrayList<Task> getPendingTasks() {
        return readTasks(" WHERE task.done = 0", null);
    }

    public Task getTask(int id) {
        ArrayList<Task> tasks = readTasks(" WHERE task.id = ?", new String[]{String.valueOf(id)});
        if (tasks.isEmpty()) {
            return null;
        }
        return tasks.get(0);
    }

    private ArrayList<Task> readTasks(String where, String[] args) {
        ArrayList<Task> tasks = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT task.*, subject.name AS subject_name FROM task"
                + " INNER JOIN subject ON subject.id = task.subject_id" + where
                + " ORDER BY task.done, task.date, task.id", args);
        if (c.moveToFirst()) {
            do {
                Task task = new Task();
                task.setId(c.getInt(c.getColumnIndexOrThrow(Task.COL_ID)));
                task.setSubjectId(c.getInt(c.getColumnIndexOrThrow(Task.COL_SUBJECT_ID)));
                task.setTitle(c.getString(c.getColumnIndexOrThrow(Task.COL_TITLE)));
                task.setDate(c.getString(c.getColumnIndexOrThrow(Task.COL_DATE)));
                task.setDone(c.getInt(c.getColumnIndexOrThrow(Task.COL_DONE)) == 1);
                task.setSubjectName(c.getString(c.getColumnIndexOrThrow("subject_name")));
                tasks.add(task);
            } while (c.moveToNext());
        }
        c.close();
        return tasks;
    }

    public boolean insertLecture(int subjectId, int day, String time, String room) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(Lecture.COL_SUBJECT_ID, subjectId);
        contentValues.put(Lecture.COL_DAY, day);
        contentValues.put(Lecture.COL_TIME, time);
        contentValues.put(Lecture.COL_ROOM, room);
        long count = db.insert(Lecture.TABLE_NAME, null, contentValues);
        return count > 0;
    }

    public boolean deleteLecture(int id) {
        int count = db.delete(Lecture.TABLE_NAME, Lecture.COL_ID + " = ?", new String[]{String.valueOf(id)});
        return count > 0;
    }

    public ArrayList<Lecture> getAllLectures() {
        ArrayList<Lecture> lectures = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT lecture.*, subject.name AS subject_name FROM lecture"
                + " INNER JOIN subject ON subject.id = lecture.subject_id"
                + " ORDER BY lecture.day, lecture.time", null);
        if (c.moveToFirst()) {
            do {
                Lecture lecture = new Lecture();
                lecture.setId(c.getInt(c.getColumnIndexOrThrow(Lecture.COL_ID)));
                lecture.setSubjectId(c.getInt(c.getColumnIndexOrThrow(Lecture.COL_SUBJECT_ID)));
                lecture.setDay(c.getInt(c.getColumnIndexOrThrow(Lecture.COL_DAY)));
                lecture.setTime(c.getString(c.getColumnIndexOrThrow(Lecture.COL_TIME)));
                lecture.setRoom(c.getString(c.getColumnIndexOrThrow(Lecture.COL_ROOM)));
                lecture.setSubjectName(c.getString(c.getColumnIndexOrThrow("subject_name")));
                lectures.add(lecture);
            } while (c.moveToNext());
        }
        c.close();
        return lectures;
    }

    public void closeDB() {
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}
