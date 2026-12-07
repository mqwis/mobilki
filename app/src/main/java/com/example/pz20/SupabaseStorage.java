package com.example.pz20;

import android.content.Context;
import android.net.Uri;
import android.webkit.MimeTypeMap;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.UUID;

public class SupabaseStorage {

    // Загружает файл в Supabase Storage
    public static String uploadFile(Context context, Uri fileUri) throws Exception {

        String fileName = "file_" + UUID.randomUUID();

        String originalName = "document";

        android.database.Cursor cursor = context.getContentResolver()
                .query(fileUri, null, null, null, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(
                        android.provider.OpenableColumns.DISPLAY_NAME
                );

                if (index >= 0) {
                    originalName = cursor.getString(index);
                }
            }
            cursor.close();
        }

        String extension = "";

        int dot = originalName.lastIndexOf(".");
        if (dot >= 0) {
            extension = originalName.substring(dot);
        }

        fileName += extension;

        String mimeType = context.getContentResolver()
                .getType(fileUri);

        if (mimeType == null) {
            mimeType = "application/octet-stream";
        }

        String encodedName = URLEncoder.encode(fileName, "UTF-8")
                .replace("+", "%20");

        String uploadUrl = SupabaseConfig.SUPABASE_URL
                + "/storage/v1/object/"
                + SupabaseConfig.BUCKET_NAME
                + "/uploads/"
                + encodedName;

        URL url = new URL(uploadUrl);

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setRequestProperty(
                "apikey", SupabaseConfig.SUPABASE_KEY
        );
        connection.setRequestProperty(
                "Authorization", "Bearer " + SupabaseConfig.SUPABASE_KEY
        );
        connection.setRequestProperty("Content-Type", mimeType);
        connection.setRequestProperty("x-upsert", "false");

        try {
            OutputStream output = connection.getOutputStream();

            InputStream input = context.getContentResolver()
                    .openInputStream(fileUri);

            if (input == null) {
                throw new Exception("Не удалось открыть файл");
            }

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }

            input.close();
            output.close();

            int responseCode = connection.getResponseCode();

            if (responseCode != 200 && responseCode != 201) {
                throw new Exception(
                        "Ошибка загрузки: " + responseCode
                );
            }

        } finally {
            connection.disconnect();
        }

        return SupabaseConfig.SUPABASE_URL
                + "/storage/v1/object/public/"
                + SupabaseConfig.BUCKET_NAME
                + "/uploads/"
                + encodedName;
    }
}
