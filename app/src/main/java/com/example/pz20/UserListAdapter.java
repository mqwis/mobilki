package com.example.pz20;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.List;

public class UserListAdapter extends BaseAdapter {

    private Context context;
    private List<User> userList;
    private LayoutInflater inflater;

    public UserListAdapter(Context context, List<User> userList) {
        this.context = context;
        this.userList = userList;
        inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return userList.size();
    }

    @Override
    public User getItem(int position) {
        return userList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = inflater.inflate(
                    R.layout.item_user,
                    parent,
                    false
            );
        }

        TextView nameTextView =
                convertView.findViewById(R.id.NameTextView);

        TextView stateTextView =
                convertView.findViewById(R.id.StateTextView);

        FrameLayout StateRound =
                convertView.findViewById(R.id.StateRound);

        User currentUser = getItem(position);

        nameTextView.setText(currentUser.getName());
        stateTextView.setText(currentUser.getState());

        switch (currentUser.getStateSignal()) {

            case 0:
                StateRound.setBackgroundResource(R.drawable.back_offline);
                break;

            case 1:
                StateRound.setBackgroundResource(R.drawable.back_online);
                break;

            case 2:
                StateRound.setBackgroundResource(R.drawable.back_departed);
                break;
        }

        return convertView;
    }
}
