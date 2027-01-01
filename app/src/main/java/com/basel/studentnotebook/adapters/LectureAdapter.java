package com.basel.studentnotebook.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.models.Lecture;

import java.util.ArrayList;

public class LectureAdapter extends BaseAdapter {

    Context context;
    ArrayList<Lecture> lectureList;
    LayoutInflater inflater;
    String[] days;

    public LectureAdapter(Context context, ArrayList<Lecture> lectureList) {
        this.context = context;
        this.lectureList = lectureList;
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        days = context.getResources().getStringArray(R.array.days);
    }

    @Override
    public int getCount() {
        return lectureList.size();
    }

    @Override
    public Object getItem(int position) {
        return lectureList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return lectureList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View root = convertView;
        if (root == null) {
            root = inflater.inflate(R.layout.lecture_item, parent, false);
        }
        TextView tvDay = root.findViewById(R.id.tvLectureDay);
        TextView tvSubject = root.findViewById(R.id.tvLectureSubject);
        TextView tvTime = root.findViewById(R.id.tvLectureTime);
        TextView tvRoom = root.findViewById(R.id.tvLectureRoom);

        Lecture lecture = lectureList.get(position);
        tvDay.setText(days[lecture.getDay()]);
        tvSubject.setText(lecture.getSubjectName());
        tvTime.setText(lecture.getTime());
        tvRoom.setText(lecture.getRoom());
        return root;
    }
}
