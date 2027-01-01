package com.basel.studentnotebook.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.db.StudentDB;
import com.basel.studentnotebook.models.Subject;

public class AddSubjectActivity extends AppCompatActivity {

    EditText etName, etTeacher, etHours;
    Button btnSave;
    StudentDB db;
    int subjectId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_subject);

        db = new StudentDB(this);
        subjectId = getIntent().getIntExtra("subject_id", 0);
        etName = findViewById(R.id.etSubjectName);
        etTeacher = findViewById(R.id.etSubjectTeacher);
        etHours = findViewById(R.id.etSubjectHours);
        btnSave = findViewById(R.id.btnSaveSubject);
        TextView tvTitle = findViewById(R.id.tvHeaderTitle);
        tvTitle.setText(subjectId == 0 ? R.string.add_subject : R.string.edit_subject);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        if (subjectId != 0 && savedInstanceState == null) {
            Subject subject = db.getSubject(subjectId);
            etName.setText(subject.getName());
            etTeacher.setText(subject.getTeacher());
            etHours.setText(String.valueOf(subject.getHours()));
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSubject();
            }
        });
    }

    private void saveSubject() {
        String name = etName.getText().toString().trim();
        String teacher = etTeacher.getText().toString().trim();
        String hoursText = etHours.getText().toString();

        if (name.equals("") || teacher.equals("") || hoursText.equals("")) {
            Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }
        int hours = Integer.parseInt(hoursText);
        if (hours == 0) {
            Toast.makeText(this, R.string.wrong_hours, Toast.LENGTH_SHORT).show();
            return;
        }

        boolean saved;
        if (subjectId == 0) {
            saved = db.insertSubject(name, teacher, hours);
        } else {
            saved = db.updateSubject(subjectId, name, teacher, hours);
        }
        Toast.makeText(this, saved ? R.string.saved : R.string.not_saved, Toast.LENGTH_SHORT).show();
        if (saved) {
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.closeDB();
    }
}
