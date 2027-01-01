package com.basel.studentnotebook.activities;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.adapters.LectureAdapter;
import com.basel.studentnotebook.db.StudentDB;
import com.basel.studentnotebook.models.Lecture;
import com.basel.studentnotebook.models.Subject;

import java.util.ArrayList;
import java.util.Locale;

public class ScheduleActivity extends AppCompatActivity {

    GridView gvLectures;
    StudentDB db;
    ArrayList<Lecture> lectures;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        db = new StudentDB(this);
        TextView tvTitle = findViewById(R.id.tvHeaderTitle);
        tvTitle.setText(R.string.schedule);
        gvLectures = findViewById(R.id.gvLectures);
        gvLectures.setEmptyView(findViewById(R.id.tvNoLectures));

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.btnAddLecture).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddLectureDialog();
            }
        });
        gvLectures.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                confirmDelete(lectures.get(position));
            }
        });
        showLectures();
    }

    private void showLectures() {
        lectures = db.getAllLectures();
        LectureAdapter adapter = new LectureAdapter(ScheduleActivity.this, lectures);
        gvLectures.setAdapter(adapter);
    }

    private void showAddLectureDialog() {
        ArrayList<Subject> subjects = db.getAllSubjects();
        if (subjects.isEmpty()) {
            Toast.makeText(this, R.string.add_subject_first, Toast.LENGTH_SHORT).show();
            return;
        }
        ArrayList<String> names = new ArrayList<>();
        for (Subject subject : subjects) {
            names.add(subject.getName());
        }

        Dialog dialog = new Dialog(ScheduleActivity.this);
        dialog.setContentView(R.layout.dialog_add_lecture);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        Spinner spSubject = dialog.findViewById(R.id.spLectureSubject);
        Spinner spDay = dialog.findViewById(R.id.spLectureDay);
        EditText etRoom = dialog.findViewById(R.id.etLectureRoom);
        Button btnTime = dialog.findViewById(R.id.btnLectureTime);
        Button btnSave = dialog.findViewById(R.id.btnSaveLecture);
        spSubject.setAdapter(new ArrayAdapter<>(this, R.layout.spinner_item, names));
        spDay.setAdapter(new ArrayAdapter<>(this, R.layout.spinner_item, getResources().getStringArray(R.array.days)));

        btnTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new TimePickerDialog(ScheduleActivity.this, new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hour, int minute) {
                        btnTime.setText(String.format(Locale.US, "%02d:%02d", hour, minute));
                    }
                }, 8, 0, true).show();
            }
        });
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int subjectId = subjects.get(spSubject.getSelectedItemPosition()).getId();
                String time = btnTime.getText().toString();
                String room = etRoom.getText().toString().trim();
                if (room.equals("")) {
                    Toast.makeText(ScheduleActivity.this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (db.insertLecture(subjectId, spDay.getSelectedItemPosition(), time, room)) {
                    Toast.makeText(ScheduleActivity.this, R.string.saved, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ScheduleActivity.this, R.string.not_saved, Toast.LENGTH_SHORT).show();
                }
                dialog.dismiss();
                showLectures();
            }
        });
        dialog.show();
    }

    private void confirmDelete(Lecture lecture) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_lecture)
                .setMessage(lecture.getSubjectName())
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        db.deleteLecture(lecture.getId());
                        showLectures();
                    }
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.closeDB();
    }
}
