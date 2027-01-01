package com.basel.studentnotebook.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.activities.AddSubjectActivity;
import com.basel.studentnotebook.adapters.SubjectAdapter;
import com.basel.studentnotebook.db.StudentDB;
import com.basel.studentnotebook.models.Subject;

import java.util.ArrayList;

public class SubjectsFragment extends Fragment {

    RecyclerView rvSubjects;
    TextView tvNoSubjects;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_subjects, container, false);
        rvSubjects = root.findViewById(R.id.rvSubjects);
        tvNoSubjects = root.findViewById(R.id.tvNoSubjects);
        rvSubjects.setLayoutManager(new GridLayoutManager(getContext(), 2));

        root.findViewById(R.id.btnAddSubject).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), AddSubjectActivity.class));
            }
        });
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        StudentDB db = new StudentDB(getContext());
        ArrayList<Subject> subjects = db.getAllSubjects();
        db.closeDB();
        tvNoSubjects.setVisibility(subjects.isEmpty() ? View.VISIBLE : View.GONE);
        rvSubjects.setAdapter(new SubjectAdapter(subjects, requireActivity()));
    }
}
