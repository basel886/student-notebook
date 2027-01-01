package com.basel.studentnotebook.fragments;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.activities.AddTaskActivity;
import com.basel.studentnotebook.adapters.TaskAdapter;
import com.basel.studentnotebook.db.StudentDB;
import com.basel.studentnotebook.models.Task;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TasksFragment extends Fragment implements TaskAdapter.OnTaskListener {

    RecyclerView rvTasks;
    TextView tvNoTasks;
    ArrayList<Task> tasks = new ArrayList<>();
    TaskAdapter adapter;
    ExecutorService executorService;
    Handler handler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_tasks, container, false);
        rvTasks = root.findViewById(R.id.rvTasks);
        tvNoTasks = root.findViewById(R.id.tvNoTasks);
        executorService = Executors.newSingleThreadExecutor();

        adapter = new TaskAdapter(tasks, this);
        rvTasks.setLayoutManager(new LinearLayoutManager(getContext()));
        rvTasks.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        rvTasks.setItemAnimator(new DefaultItemAnimator());
        rvTasks.setAdapter(adapter);

        root.findViewById(R.id.btnAddTask).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openAddTask();
            }
        });
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTasks();
    }

    private void openAddTask() {
        StudentDB db = new StudentDB(getContext());
        boolean noSubjects = db.getAllSubjects().isEmpty();
        db.closeDB();
        if (noSubjects) {
            Toast.makeText(getContext(), R.string.add_subject_first, Toast.LENGTH_SHORT).show();
        } else {
            startActivity(new Intent(getContext(), AddTaskActivity.class));
        }
    }

    private void loadTasks() {
        Context context = requireContext().getApplicationContext();
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                StudentDB db = new StudentDB(context);
                ArrayList<Task> result = db.getAllTasks();
                db.closeDB();
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        showTasks(result);
                    }
                });
            }
        });
    }

    private void showTasks(ArrayList<Task> result) {
        if (getView() == null) {
            return;
        }
        tasks.clear();
        tasks.addAll(result);
        adapter.notifyDataSetChanged();
        tvNoTasks.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDoneClick(Task task, boolean done) {
        StudentDB db = new StudentDB(getContext());
        db.updateTaskDone(task.getId(), done);
        db.closeDB();
        loadTasks();
    }

    @Override
    public void onEditClick(Task task) {
        Intent intent = new Intent(getContext(), AddTaskActivity.class);
        intent.putExtra("task_id", task.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Task task) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_task)
                .setMessage(task.getTitle())
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteTask(task);
                    }
                })
                .show();
    }

    private void deleteTask(Task task) {
        StudentDB db = new StudentDB(getContext());
        boolean deleted = db.deleteTask(task.getId());
        db.closeDB();
        int position = tasks.indexOf(task);
        if (deleted && position >= 0) {
            tasks.remove(position);
            adapter.notifyItemRemoved(position);
            tvNoTasks.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
        executorService.shutdown();
    }
}
