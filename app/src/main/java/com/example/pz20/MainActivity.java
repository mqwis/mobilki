package com.example.pz20;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private List<User> userList;
    private UserListAdapter userListAdapter;

    private ListView listView;
    private FrameLayout userPanel;

    private TextView NameTextView;
    private TextView StateTextView;
    private TextView AgeTextView;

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

        userList = new ArrayList<>();

        addUsers();

        userListAdapter = new UserListAdapter(this, userList);

        listView.setAdapter(userListAdapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {

            User user = userListAdapter.getItem(position);

            InitPanel(user);

            UserVisibility(true);

        });
    }

    private void addUsers() {

        userList.add(new User("Александр", "В сети", 20, 1));
        userList.add(new User("Мария", "Не в сети", 19, 0));
        userList.add(new User("Дмитрий", "Отошёл", 22, 2));
        userList.add(new User("Екатерина", "В сети", 18, 1));
        userList.add(new User("Иван", "Не в сети", 21, 0));
        userList.add(new User("Анна", "В сети", 20, 1));

    }

    private void InitPanel(User user) {

        NameTextView.setText(user.getName());

        StateTextView.setText("Статус: " + user.getState());

        AgeTextView.setText("Возраст: " + user.getAge());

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
}
