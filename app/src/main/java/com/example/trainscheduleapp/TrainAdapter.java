package com.example.trainscheduleapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;

public class TrainAdapter extends ArrayAdapter<TrainInfo> {

    public TrainAdapter(Context context, ArrayList<TrainInfo> objects) {
        super(context, R.layout.list_item, objects);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        TrainInfo train = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item, parent, false);
        }

        ImageView imgIcon = convertView.findViewById(R.id.imgIcon);
        TextView txtTitle = convertView.findViewById(R.id.txtTitle);
        TextView txtSubtitle = convertView.findViewById(R.id.txtSubtitle);

        if (train != null) {
            txtTitle.setText(train.getCol1());
            txtSubtitle.setText(train.getCol2());

            // Замена типа из БД на иконку
            if (train.getType() == 0) {
                imgIcon.setImageResource(R.drawable.ic_regional);
            } else if (train.getType() == 1) {
                imgIcon.setImageResource(R.drawable.ic_long_distance);
            } else {
                imgIcon.setImageResource(android.R.drawable.ic_menu_help);
            }
        }

        return convertView;
    }
}