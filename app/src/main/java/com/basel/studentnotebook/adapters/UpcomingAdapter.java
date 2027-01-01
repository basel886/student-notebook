package com.basel.studentnotebook.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.models.Task;

import java.util.ArrayList;

public class UpcomingAdapter extends RecyclerView.Adapter<UpcomingAdapter.ViewHolderClass> {

    ArrayList<Task> list;

    public UpcomingAdapter(ArrayList<Task> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolderClass onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View viewItem = LayoutInflater.from(parent.getContext()).inflate(R.layout.upcoming_item, parent, false);
        return new ViewHolderClass(viewItem);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderClass holder, int position) {
        Task task = list.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvSubject.setText(task.getSubjectName());
        holder.tvDate.setText(task.getDate());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolderClass extends RecyclerView.ViewHolder {
        public TextView tvTitle, tvSubject, tvDate;

        public ViewHolderClass(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvUpcomingTitle);
            tvSubject = itemView.findViewById(R.id.tvUpcomingSubject);
            tvDate = itemView.findViewById(R.id.tvUpcomingDate);
        }
    }
}
