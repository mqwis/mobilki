package com.example.pz20;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private List<User> userList;
    private UserListAdapter userListAdapter;
    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Init();
    }

    private void Init() {

        listView = findViewById(R.id.listview);

        userList = new ArrayList<>();

        addUsers();

        userListAdapter = new UserListAdapter(this, userList);

        listView.setAdapter(userListAdapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {

            User user = userListAdapter.getItem(position);

            Toast.makeText(
                    this,
                    user.getName() + " - " + user.getState(),
                    Toast.LENGTH_SHORT
            ).show();

        });
    }

    private void addUsers() {

        userList.add(new User("Александр", "В сети"));
        userList.add(new User("Мария", "Не в сети"));
        userList.add(new User("Дмитрий", "Отошёл"));
        userList.add(new User("Екатерина", "В сети"));
        userList.add(new User("Иван", "Не в сети"));
        userList.add(new User("Анна", "В сети"));

    }
}
