package com.basel.studentnotebook.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.RatingBar;
import android.widget.TextView;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.models.Grade;

import java.util.ArrayList;
import java.util.Locale;

public class GradeAdapter extends BaseAdapter {

    Context context;
    ArrayList<Grade> gradeList;
    LayoutInflater inflater;

    public GradeAdapter(Context context, ArrayList<Grade> gradeList) {
        this.context = context;
        this.gradeList = gradeList;
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return gradeList.size();
    }

    @Override
    public Object getItem(int position) {
        return gradeList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return gradeList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View root = convertView;
        if (root == null) {
            root = inflater.inflate(R.layout.grade_item, parent, false);
        }
        TextView tvTitle = root.findViewById(R.id.tvGradeTitle);
        TextView tvScore = root.findViewById(R.id.tvGradeScore);
        RatingBar ratingBar = root.findViewById(R.id.ratingGrade);

        Grade grade = gradeList.get(position);
        tvTitle.setText(grade.getTitle());
        tvScore.setText(String.format(Locale.US, "%.1f / %.1f", grade.getScore(), grade.getMaxScore()));
        ratingBar.setRating((float) (grade.getScore() / grade.getMaxScore() * 5));
        return root;
    }
}
