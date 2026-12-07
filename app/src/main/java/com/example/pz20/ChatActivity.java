package com.example.pz20;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;

public class ChatActivity extends AppCompatActivity {

    private EditText messageInput;
    private Button fileButton;
    private Button sendButton;
    private ListView messagesList;
    private TextView chatTitle;

    private ArrayList<String> messages;
    private ArrayAdapter<String> adapter;
    private ActivityResultLauncher<String> filePickerLauncher;
    // Ссылки на файлы в том же порядке, что и сообщения
    private final ArrayList<String> fileUrls = new ArrayList<>();
    private DatabaseReference messagesRef;
    private ChildEventListener messagesListener;
    // Поток для загрузки файлов
    private final ExecutorService uploadExecutor =
            Executors.newSingleThreadExecutor();

    // Создаёт экран переписки
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        ShowFileInfo(uri);
                    }
                }
        );

        setStatusBar();
        setContentView(R.layout.activity_chat);

        Init();
        if (messagesRef != null) {
            LoadMessages();
        }
    }

    // Настраивает цвет системной строки Android
    private void setStatusBar() {
        Window window = getWindow();

        window.setStatusBarColor(Color.parseColor("#EEEEEE"));
        window.setNavigationBarColor(Color.parseColor("#FFFFFF"));

        window.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );
    }

    // Находит элементы экрана и настраивает чат
    private void Init() {

        messageInput = findViewById(R.id.messageInput);
        fileButton = findViewById(R.id.fileButton);
        sendButton = findViewById(R.id.sendButton);
        messagesList = findViewById(R.id.messagesList);
        chatTitle = findViewById(R.id.chatTitle);

        String userName = getIntent().getStringExtra("userName");

        if (userName != null) {
            chatTitle.setText("Чат с " + userName);
        } else {
            userName = "Неизвестный";
        }

        String profileId = UserStaticInfo.profileId;

        if (profileId == null || profileId.isEmpty()) {
            Toast.makeText(this, "Не удалось определить аккаунт", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Создаёт отдельную переписку для выбранного пользователя
        String safeName = userName
                .replace(".", "_")
                .replace("#", "_")
                .replace("$", "_")
                .replace("[", "_")
                .replace("]", "_")
                .replace("/", "_");

        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://pz20-b2134-default-rtdb.firebaseio.com"
        );

        messagesRef = database
                .getReference("Chats")
                .child(profileId + "_" + safeName)
                .child("messages");

        messages = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                messages
        );

        messagesList.setAdapter(adapter);
        // Открывает файл при нажатии на сообщение с файлом
        messagesList.setOnItemClickListener((parent, view, position, id) -> {

            if (position < fileUrls.size()) {

                String fileUrl = fileUrls.get(position);

                if (fileUrl != null && !fileUrl.isEmpty()) {

                    Intent intent = new Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(fileUrl)
                    );

                    try {
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(
                                this,
                                "Не удалось открыть файл",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
            }
        });

        fileButton.setOnClickListener(v -> openFile());
        sendButton.setOnClickListener(v -> sendMessage());
    }

    // Загружает сообщения из Firebase
    private void LoadMessages() {

        messagesListener = new ChildEventListener() {

            @Override
            public void onChildAdded(
                    com.google.firebase.database.DataSnapshot snapshot,
                    String previousChildName
            ) {
                String type = snapshot.child("type").getValue(String.class);

                if ("text".equals(type)) {

                    String text = snapshot.child("text").getValue(String.class);
                    String senderName = snapshot.child("senderName").getValue(String.class);

                    messages.add(
                            (senderName == null ? "Пользователь" : senderName)
                                    + ": " + (text == null ? "" : text)
                    );

                    fileUrls.add(null);

                } else if ("file".equals(type)) {

                    String fileName = snapshot.child("fileName").getValue(String.class);
                    String fileUrl = snapshot.child("url").getValue(String.class);

                    Long fileSize = snapshot.child("fileSize").getValue(Long.class);

                    if (fileName == null) fileName = "Файл";

                    String icon = getFileIcon(fileName);

                    String size = formatFileSize(fileSize == null ? 0 : fileSize);

                    messages.add(icon + " " + fileName + " (" + size + ")");

                    fileUrls.add(fileUrl);
                }

                adapter.notifyDataSetChanged();
                messagesList.setSelection(adapter.getCount() - 1);
            }
            @Override
            public void onChildChanged(DataSnapshot snapshot, String previousChildName) {
            }

            @Override
            public void onChildRemoved(DataSnapshot snapshot) {
            }

            @Override
            public void onChildMoved(DataSnapshot snapshot, String previousChildName) {
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(
                        ChatActivity.this,
                        "Ошибка загрузки сообщений: " + error.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        };

        messagesRef.addChildEventListener(messagesListener);
    }

    // Проверяет и отправляет текстовое сообщение в Firebase
    private void sendMessage() {

        String message = messageInput.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(this, "Введите сообщение", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> messageData = new HashMap<>();

        messageData.put("type", "text");
        messageData.put("text", message);
        messageData.put("senderId", UserStaticInfo.profileId);
        messageData.put("senderName", "Я");
        messageData.put("timestamp", System.currentTimeMillis());

        messagesRef.push().setValue(messageData)
                .addOnSuccessListener(unused -> messageInput.setText(""))
                .addOnFailureListener(error ->
                        Toast.makeText(
                                ChatActivity.this,
                                "Не удалось отправить сообщение: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }
    // Открывает выбор файла
    private void openFile() {
        filePickerLauncher.launch("*/*");
    }

    // Загружает выбранный файл и сохраняет сообщение в Firebase
    private void ShowFileInfo(Uri uri) {

        String fileName = "Файл";
        long fileSize = 0;

        Cursor cursor = getContentResolver().query(
                uri,
                null,
                null,
                null,
                null
        );

        if (cursor != null) {
            if (cursor.moveToFirst()) {

                int nameIndex = cursor.getColumnIndex(
                        OpenableColumns.DISPLAY_NAME
                );

                int sizeIndex = cursor.getColumnIndex(
                        OpenableColumns.SIZE
                );

                if (nameIndex >= 0) {
                    fileName = cursor.getString(nameIndex);
                }

                if (sizeIndex >= 0) {
                    fileSize = cursor.getLong(sizeIndex);
                }
            }

            cursor.close();
        }

        final String selectedName = fileName;
        final long selectedSize = fileSize;

        Toast.makeText(
                this,
                "Загружаю файл: " + selectedName,
                Toast.LENGTH_SHORT
        ).show();

        uploadExecutor.execute(() -> {

            try {

                String fileUrl = SupabaseStorage.uploadFile(
                        getApplicationContext(),
                        uri
                );

                HashMap<String, Object> message = new HashMap<>();

                message.put("type", "file");
                message.put("fileName", selectedName);
                message.put("fileSize", selectedSize);
                message.put("url", fileUrl);
                message.put("senderId", UserStaticInfo.profileId);
                message.put("senderName", "Я");
                message.put("timestamp", System.currentTimeMillis());

                messagesRef.push().setValue(message)
                        .addOnSuccessListener(unused -> runOnUiThread(() ->
                                Toast.makeText(
                                        this,
                                        "Файл отправлен",
                                        Toast.LENGTH_SHORT
                                ).show()
                        ))
                        .addOnFailureListener(error -> runOnUiThread(() ->
                                Toast.makeText(
                                        this,
                                        "Ошибка сохранения сообщения",
                                        Toast.LENGTH_SHORT
                                ).show()
                        ));

            } catch (Exception e) {

                runOnUiThread(() ->
                        Toast.makeText(
                                this,
                                "Ошибка загрузки: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
            }
        });
    }

    // Удаляет слушатель Firebase при закрытии экрана
    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (messagesRef != null && messagesListener != null) {
            messagesRef.removeEventListener(messagesListener);
        }
    }
    // Выбирает значок в зависимости от расширения файла
    private String getFileIcon(String fileName) {

        String extension = fileName.substring(
                fileName.lastIndexOf(".") + 1
        ).toLowerCase();

        switch (extension) {
            case "pdf":
                return "📕";

            case "doc":
            case "docx":
            case "txt":
                return "📝";

            case "xls":
            case "xlsx":
                return "📊";

            case "ppt":
            case "pptx":
                return "📽️";

            case "jpg":
            case "jpeg":
            case "png":
            case "gif":
            case "webp":
                return "🖼️";

            case "zip":
            case "rar":
            case "7z":
                return "🗜️";

            default:
                return "📎";
        }
    }

    // Преобразует размер файла в удобный формат
    private String formatFileSize(long size) {

        if (size < 1024) {
            return size + " Б";
        }

        if (size < 1024 * 1024) {
            return String.format("%.1f КБ", size / 1024.0);
        }

        return String.format("%.1f МБ", size / (1024.0 * 1024.0));
    }
}
