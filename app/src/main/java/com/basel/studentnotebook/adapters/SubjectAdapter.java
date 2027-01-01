package com.basel.studentnotebook.adapters;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.activities.SubjectDetailsActivity;
import com.basel.studentnotebook.models.Subject;

import java.util.ArrayList;
import java.util.Locale;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.ViewHolderClass> {

    ArrayList<Subject> list;
    Activity activity;

    public SubjectAdapter(ArrayList<Subject> list, Activity activity) {
        this.list = list;
        this.activity = activity;
    }

    @NonNull
    @Override
    public ViewHolderClass onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View viewItem = LayoutInflater.from(parent.getContext()).inflate(R.layout.subject_item, parent, false);
        return new ViewHolderClass(viewItem);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderClass holder, int position) {
        Subject subject = list.get(position);
        holder.tvName.setText(subject.getName());
        holder.tvTeacher.setText(subject.getTeacher());
        holder.tvHours.setText(activity.getString(R.string.hours_value, subject.getHours()));
        if (subject.getAverage() < 0) {
            holder.tvAverage.setText(R.string.no_average);
        } else {
            holder.tvAverage.setText(String.format(Locale.US, "%.1f%%", subject.getAverage()));
        }
        holder.cardSubject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(activity, SubjectDetailsActivity.class);
                intent.putExtra("subject_id", subject.getId());
                activity.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolderClass extends RecyclerView.ViewHolder {
        public CardView cardSubject;
        public TextView tvName, tvTeacher, tvHours, tvAverage;

        public ViewHolderClass(@NonNull View itemView) {
            super(itemView);
            cardSubject = itemView.findViewById(R.id.cardSubject);
            tvName = itemView.findViewById(R.id.tvSubjectName);
            tvTeacher = itemView.findViewById(R.id.tvSubjectTeacher);
            tvHours = itemView.findViewById(R.id.tvSubjectHours);
            tvAverage = itemView.findViewById(R.id.tvSubjectAverage);
        }
    }
}
