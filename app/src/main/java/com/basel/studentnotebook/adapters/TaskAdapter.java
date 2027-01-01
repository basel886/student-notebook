package com.basel.studentnotebook.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.models.Task;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolderClass> {

    public interface OnTaskListener {
        void onDoneClick(Task task, boolean done);

        void onEditClick(Task task);

        void onDeleteClick(Task task);
    }

    ArrayList<Task> list;
    OnTaskListener listener;

    public TaskAdapter(ArrayList<Task> list, OnTaskListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolderClass onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View viewItem = LayoutInflater.from(parent.getContext()).inflate(R.layout.task_item, parent, false);
        return new ViewHolderClass(viewItem);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderClass holder, int position) {
        Task task = list.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvSubject.setText(task.getSubjectName());
        holder.tvDate.setText(task.getDate());
        holder.chDone.setChecked(task.isDone());
        if (task.isDone()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }
        holder.chDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onDoneClick(task, holder.chDone.isChecked());
            }
        });
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onEditClick(task);
            }
        });
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onDeleteClick(task);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolderClass extends RecyclerView.ViewHolder {
        public CheckBox chDone;
        public TextView tvTitle, tvSubject, tvDate;
        public ImageButton btnDelete;

        public ViewHolderClass(@NonNull View itemView) {
            super(itemView);
            chDone = itemView.findViewById(R.id.chTaskDone);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvSubject = itemView.findViewById(R.id.tvTaskSubject);
            tvDate = itemView.findViewById(R.id.tvTaskDate);
            btnDelete = itemView.findViewById(R.id.btnDeleteTask);
        }
    }
}
