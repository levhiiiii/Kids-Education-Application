package com.example.kidseducationalapp;

import android.graphics.Bitmap;
import android.util.Base64;
import android.widget.ImageView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.*;

public class AIImageAnalyzer {

    private static final String AUTH_HEADER = "Basic YWNjXzk4Y2E5MmQzZjc2NzAyMDo0MTg1NDA0OTUyNWIxNDkyODUxNWYxZmIzMGZiMzJkZA==";
    private static final String TAGS_URL = "https://api.imagga.com/v2/tags";

    // Callback Interface
    public interface ObjectCallback {
        void onObjectDetected(String objectName);
    }

    // Analyze image using Imagga API
    public static void analyze(Bitmap bitmap,
                               TextView output,
                               ImageView imgPreview,
                               ObjectCallback callback) {

        byte[] imageBytes = encodeBytes(bitmap);

        try {
            // Build multipart request with image file
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("image",
                            "image.jpg",
                            RequestBody.create(imageBytes, MediaType.parse("image/jpeg")))
                    .build();

            Request request = new Request.Builder()
                    .url(TAGS_URL)
                    .addHeader("Authorization", AUTH_HEADER)
                    .post(requestBody)
                    .build();

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    output.post(() ->
                            output.setText("Network Error: " + e.getMessage())
                    );
                }

                @Override
                public void onResponse(Call call, Response response) {
                    try {
                        String resBody = response.body().string();
                        JSONObject json = new JSONObject(resBody);

                        // Check for API error
                        if (json.has("status") &&
                                !json.getJSONObject("status").getString("type").equals("success")) {
                            String errorMsg = json.getJSONObject("status").getString("text");
                            output.post(() ->
                                    output.setText("API Error: " + errorMsg)
                            );
                            return;
                        }

                        // Parse Imagga response: result.tags[0].tag.en
                        JSONArray tags = json.getJSONObject("result")
                                .getJSONArray("tags");

                        if (tags.length() == 0) {
                            output.post(() -> output.setText("No objects detected"));
                            return;
                        }

                        // Get the top tag (highest confidence)
                        String topTag = tags.getJSONObject(0)
                                .getJSONObject("tag")
                                .getString("en");

                        // Show result
                        output.post(() -> output.setText(topTag));

                        // Send detected object back via callback
                        if (callback != null) {
                            callback.onObjectDetected(topTag.trim());
                        }

                    } catch (Exception e) {
                        output.post(() ->
                                output.setText("Parsing Error: " + e.getMessage())
                        );
                    }
                }
            });

        } catch (Exception e) {
            output.post(() ->
                    output.setText("Request Error: " + e.getMessage())
            );
        }
    }

    // Encode bitmap to JPEG byte array
    private static byte[] encodeBytes(Bitmap bmp) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, 90, baos);
        return baos.toByteArray();
    }
}
