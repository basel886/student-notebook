package com.basel.studentnotebook.activities;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.adapters.GradeAdapter;
import com.basel.studentnotebook.db.StudentDB;
import com.basel.studentnotebook.models.Grade;
import com.basel.studentnotebook.models.Subject;

import java.util.ArrayList;
import java.util.Locale;

public class SubjectDetailsActivity extends AppCompatActivity {

    TextView tvHeaderTitle, tvTeacher, tvHours, tvAverage;
    ListView lvGrades;
    StudentDB db;
    ArrayList<Grade> grades;
    int subjectId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_details);

        db = new StudentDB(this);
        subjectId = getIntent().getIntExtra("subject_id", 0);
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvTeacher = findViewById(R.id.tvDetailsTeacher);
        tvHours = findViewById(R.id.tvDetailsHours);
        tvAverage = findViewById(R.id.tvDetailsAverage);
        lvGrades = findViewById(R.id.lvGrades);
        lvGrades.setEmptyView(findViewById(R.id.tvNoGrades));

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.btnAddGrade).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddGradeDialog();
            }
        });
        findViewById(R.id.btnEditSubject).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SubjectDetailsActivity.this, AddSubjectActivity.class);
                intent.putExtra("subject_id", subjectId);
                startActivity(intent);
            }
        });
        findViewById(R.id.btnDeleteSubject).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDeleteSubject();
            }
        });
        lvGrades.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                confirmDeleteGrade(grades.get(position));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        showSubject();
    }

    private void showSubject() {
        Subject subject = db.getSubject(subjectId);
        tvHeaderTitle.setText(subject.getName());
        tvTeacher.setText(subject.getTeacher());
        tvHours.setText(getString(R.string.hours_value, subject.getHours()));
        if (subject.getAverage() < 0) {
            tvAverage.setText(R.string.no_average);
        } else {
            tvAverage.setText(String.format(Locale.US, "%.1f%%", subject.getAverage()));
        }
        grades = db.getGrades(subjectId);
        GradeAdapter adapter = new GradeAdapter(SubjectDetailsActivity.this, grades);
        lvGrades.setAdapter(adapter);
    }

    private void showAddGradeDialog() {
        Dialog dialog = new Dialog(SubjectDetailsActivity.this);
        dialog.setContentView(R.layout.dialog_add_grade);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        EditText etTitle = dialog.findViewById(R.id.etGradeTitle);
        EditText etScore = dialog.findViewById(R.id.etGradeScore);
        EditText etMax = dialog.findViewById(R.id.etGradeMax);
        Button btnSave = dialog.findViewById(R.id.btnSaveGrade);
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = etTitle.getText().toString().trim();
                if (title.equals("")) {
                    Toast.makeText(SubjectDetailsActivity.this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
                    return;
                }
                double score;
                double max;
                try {
                    score = Double.parseDouble(etScore.getText().toString());
                    max = Double.parseDouble(etMax.getText().toString());
                } catch (NumberFormatException e) {
                    Toast.makeText(SubjectDetailsActivity.this, R.string.wrong_grade, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (max <= 0 || score > max) {
                    Toast.makeText(SubjectDetailsActivity.this, R.string.wrong_grade, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (db.insertGrade(subjectId, title, score, max)) {
                    Toast.makeText(SubjectDetailsActivity.this, R.string.saved, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(SubjectDetailsActivity.this, R.string.not_saved, Toast.LENGTH_SHORT).show();
                }
                dialog.dismiss();
                showSubject();
            }
        });
        dialog.show();
    }

    private void confirmDeleteGrade(Grade grade) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_grade)
                .setMessage(grade.getTitle())
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        db.deleteGrade(grade.getId());
                        showSubject();
                    }
                })
                .show();
    }

    private void confirmDeleteSubject() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_subject)
                .setMessage(R.string.delete_subject_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        db.deleteSubject(subjectId);
                        finish();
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
