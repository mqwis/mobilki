package com.example.pz20;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.List;

public class MainActivity extends Activity {

    private static List<User> userList;
    private static UserListAdapter userListAdapter;

    private ListView listView;
    private FrameLayout userPanel;

    private static TextView NameTextView;
    private static TextView StateTextView;
    private static TextView AgeTextView;

    private int positionActiveUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Init();
    }

    private void Init() {

        listView = findViewById(R.id.listView);
        userPanel = findViewById(R.id.userPanel);

        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);

        new UserStaticInfo();

        userList = UserStaticInfo.userList;

        userListAdapter = new UserListAdapter(this, userList);

        listView.setAdapter(userListAdapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {

            positionActiveUser = position;

            InitPanel(userList.get(position));

            UserVisibility(true);

        });
    }

    private static void InitPanel(User user) {

        NameTextView.setText(user.getName());

        StateTextView.setText(user.getState());

        AgeTextView.setText(String.valueOf(user.getAge()));

    }

    private void UserVisibility(boolean visibility) {

        if (visibility) {
            userPanel.setVisibility(View.VISIBLE);
        } else {
            userPanel.setVisibility(View.GONE);
        }

    }

    public void BackToList(View view) {

        UserVisibility(false);

    }

    public void EditUser(View view) {

        GoToUserProfile(positionActiveUser);

    }

    private void GoToUserProfile(int position) {

        Intent intent = new Intent(MainActivity.this, UserActivity.class);

        intent.putExtra("position", position);

        startActivity(intent);

    }

    public static void UpdateListAndUserPanel(User user) {

        userListAdapter.notifyDataSetChanged();

        InitPanel(user);

    }
}
