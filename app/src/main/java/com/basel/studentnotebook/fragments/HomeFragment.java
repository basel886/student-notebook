package com.basel.studentnotebook.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.activities.ScheduleActivity;
import com.basel.studentnotebook.activities.StudyCounterActivity;
import com.basel.studentnotebook.adapters.UpcomingAdapter;
import com.basel.studentnotebook.db.StudentDB;
import com.basel.studentnotebook.models.Task;

import java.util.ArrayList;
import java.util.Locale;

public class HomeFragment extends Fragment {

    TextView tvWelcome, tvAverage, tvSubjectsCount, tvTasksCount, tvNoUpcoming;
    RecyclerView rvUpcoming;
    Handler handler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);
        tvWelcome = root.findViewById(R.id.tvWelcome);
        tvAverage = root.findViewById(R.id.tvGeneralAverage);
        tvSubjectsCount = root.findViewById(R.id.tvSubjectsCount);
        tvTasksCount = root.findViewById(R.id.tvTasksCount);
        tvNoUpcoming = root.findViewById(R.id.tvNoUpcoming);
        rvUpcoming = root.findViewById(R.id.rvUpcoming);
        rvUpcoming.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("user", Context.MODE_PRIVATE);
        tvWelcome.setText(getString(R.string.welcome, sharedPreferences.getString("username", "")));

        root.findViewById(R.id.btnSchedule).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), ScheduleActivity.class));
            }
        });
        root.findViewById(R.id.btnStudyCounter).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(), StudyCounterActivity.class));
            }
        });
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSummary();
    }

    private void loadSummary() {
        Context context = requireContext().getApplicationContext();
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                StudentDB db = new StudentDB(context);
                double average = db.getGeneralAverage();
                int subjectsCount = db.getAllSubjects().size();
                ArrayList<Task> tasks = db.getPendingTasks();
                db.closeDB();

                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        showSummary(average, subjectsCount, tasks);
                    }
                });
            }
        });
        thread.start();
    }

    private void showSummary(double average, int subjectsCount, ArrayList<Task> tasks) {
        if (getView() == null) {
            return;
        }
        if (average < 0) {
            tvAverage.setText(R.string.no_average);
        } else {
            tvAverage.setText(String.format(Locale.US, "%.1f%%", average));
        }
        tvSubjectsCount.setText(String.valueOf(subjectsCount));
        tvTasksCount.setText(String.valueOf(tasks.size()));
        tvNoUpcoming.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
        rvUpcoming.setAdapter(new UpcomingAdapter(tasks));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
    }
}
