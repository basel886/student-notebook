package com.basel.studentnotebook.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.db.StudentDB;
import com.basel.studentnotebook.models.Subject;
import com.basel.studentnotebook.models.Task;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    EditText etTitle;
    Spinner spSubject;
    Button btnDate, btnSave;
    StudentDB db;
    ArrayList<Subject> subjects;
    String date = "";
    int taskId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        db = new StudentDB(this);
        taskId = getIntent().getIntExtra("task_id", 0);
        etTitle = findViewById(R.id.etTaskTitle);
        spSubject = findViewById(R.id.spTaskSubject);
        btnDate = findViewById(R.id.btnTaskDate);
        btnSave = findViewById(R.id.btnSaveTask);
        TextView tvTitle = findViewById(R.id.tvHeaderTitle);
        tvTitle.setText(taskId == 0 ? R.string.add_task : R.string.edit_task);

        subjects = db.getAllSubjects();
        ArrayList<String> names = new ArrayList<>();
        for (Subject subject : subjects) {
            names.add(subject.getName());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, names);
        spSubject.setAdapter(adapter);

        if (savedInstanceState != null) {
            date = savedInstanceState.getString("date", "");
        } else if (taskId != 0) {
            showTask();
        }
        if (!date.equals("")) {
            btnDate.setText(date);
        }

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        btnDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDateDialog();
            }
        });
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTask();
            }
        });
    }

    private void showTask() {
        Task task = db.getTask(taskId);
        etTitle.setText(task.getTitle());
        date = task.getDate();
        for (int i = 0; i < subjects.size(); i++) {
            if (subjects.get(i).getId() == task.getSubjectId()) {
                spSubject.setSelection(i);
            }
        }
    }

    private void showDateDialog() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int day) {
                date = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
                btnDate.setText(date);
            }
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        if (title.equals("") || date.equals("")) {
            Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }
        int subjectId = subjects.get(spSubject.getSelectedItemPosition()).getId();

        boolean saved;
        if (taskId == 0) {
            saved = db.insertTask(subjectId, title, date);
        } else {
            saved = db.updateTask(taskId, subjectId, title, date);
        }
        Toast.makeText(this, saved ? R.string.saved : R.string.not_saved, Toast.LENGTH_SHORT).show();
        if (saved) {
            finish();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("date", date);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.closeDB();
    }
}
