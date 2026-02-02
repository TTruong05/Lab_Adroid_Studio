package com.example.lab_adroid_studio;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "NetworkingApp";
    private static final String API_URL = "https://jsonplaceholder.typicode.com/posts";
    
    private TextView textViewResult;
    private TextView textViewAllPosts;
    private Button buttonFetchData;
    private Button buttonFetchAll;
    private ProgressBar progressBar;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Khởi tạo views
        textViewResult = findViewById(R.id.textViewResult);
        textViewAllPosts = findViewById(R.id.textViewAllPosts);
        buttonFetchData = findViewById(R.id.buttonFetchData);
        buttonFetchAll = findViewById(R.id.buttonFetchAll);
        progressBar = findViewById(R.id.progressBar);
        
        // Handler để update UI từ background thread
        mainHandler = new Handler(Looper.getMainLooper());

        // Nút để lấy bài viết đầu tiên
        buttonFetchData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fetchFirstPost();
            }
        });

        // Nút để lấy tất cả bài viết
        buttonFetchAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fetchAllPosts();
            }
        });

        Log.d(TAG, "MainActivity created");
    }

    /**
     * Lấy bài viết đầu tiên từ API
     */
    private void fetchFirstPost() {
        Log.d(TAG, "Fetching first post...");
        showLoading(true);
        textViewResult.setText("Đang tải dữ liệu...");
        textViewAllPosts.setText("");

        // Gọi API trên background thread
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Tạo URL object
                    URL url = new URL(API_URL);
                    
                    // Mở kết nối HttpURLConnection
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("GET");
                    connection.setConnectTimeout(10000); // 10 seconds timeout
                    connection.setReadTimeout(10000);
                    
                    Log.d(TAG, "Connecting to: " + API_URL);
                    
                    // Kết nối
                    connection.connect();
                    
                    // Kiểm tra response code
                    int responseCode = connection.getResponseCode();
                    Log.d(TAG, "Response Code: " + responseCode);
                    
                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        // Đọc response
                        InputStream inputStream = connection.getInputStream();
                        String jsonResponse = readInputStream(inputStream);
                        
                        Log.d(TAG, "Response length: " + jsonResponse.length() + " characters");
                        
                        // Parse JSON
                        JSONArray jsonArray = new JSONArray(jsonResponse);
                        
                        if (jsonArray.length() > 0) {
                            // Lấy bài viết đầu tiên
                            JSONObject firstPost = jsonArray.getJSONObject(0);
                            
                            // Lấy các trường dữ liệu
                            int userId = firstPost.getInt("userId");
                            int id = firstPost.getInt("id");
                            String title = firstPost.getString("title");
                            String body = firstPost.getString("body");
                            
                            // Tạo chuỗi kết quả
                            final String result = "📝 Bài viết đầu tiên:\n\n" +
                                    "ID: " + id + "\n" +
                                    "User ID: " + userId + "\n\n" +
                                    "Tiêu đề: " + title + "\n\n" +
                                    "Nội dung: " + body;
                            
                            Log.d(TAG, "First post title: " + title);
                            
                            // Update UI trên main thread
                            mainHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    textViewResult.setText(result);
                                    showLoading(false);
                                    Toast.makeText(MainActivity.this, 
                                            "✓ Tải thành công!", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else {
                            showError("Không có dữ liệu");
                        }
                        
                        inputStream.close();
                    } else {
                        showError("Lỗi HTTP: " + responseCode);
                    }
                    
                    connection.disconnect();
                    
                } catch (Exception e) {
                    Log.e(TAG, "Error fetching data: " + e.getMessage());
                    e.printStackTrace();
                    showError("Lỗi: " + e.getMessage());
                }
            }
        }).start();
    }

    /**
     * Lấy tất cả bài viết từ API
     */
    private void fetchAllPosts() {
        Log.d(TAG, "Fetching all posts...");
        showLoading(true);
        textViewResult.setText("");
        textViewAllPosts.setText("Đang tải tất cả bài viết...");

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    URL url = new URL(API_URL);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("GET");
                    connection.setConnectTimeout(10000);
                    connection.setReadTimeout(10000);
                    connection.connect();
                    
                    int responseCode = connection.getResponseCode();
                    
                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        InputStream inputStream = connection.getInputStream();
                        String jsonResponse = readInputStream(inputStream);
                        
                        // Parse JSON Array
                        JSONArray jsonArray = new JSONArray(jsonResponse);
                        
                        StringBuilder result = new StringBuilder();
                        result.append("📚 Tổng số: ").append(jsonArray.length()).append(" bài viết\n\n");
                        
                        // Hiển thị 10 bài đầu tiên
                        int displayCount = Math.min(10, jsonArray.length());
                        for (int i = 0; i < displayCount; i++) {
                            JSONObject post = jsonArray.getJSONObject(i);
                            int id = post.getInt("id");
                            String title = post.getString("title");
                            
                            result.append(i + 1).append(". [ID: ").append(id).append("]\n");
                            result.append("   ").append(title).append("\n\n");
                        }
                        
                        if (jsonArray.length() > displayCount) {
                            result.append("... và ").append(jsonArray.length() - displayCount)
                                    .append(" bài viết khác");
                        }
                        
                        final String finalResult = result.toString();
                        
                        Log.d(TAG, "Loaded " + jsonArray.length() + " posts");
                        
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                textViewAllPosts.setText(finalResult);
                                showLoading(false);
                                Toast.makeText(MainActivity.this, 
                                        "✓ Tải " + jsonArray.length() + " bài viết", 
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                        
                        inputStream.close();
                    } else {
                        showError("Lỗi HTTP: " + responseCode);
                    }
                    
                    connection.disconnect();
                    
                } catch (Exception e) {
                    Log.e(TAG, "Error fetching all posts: " + e.getMessage());
                    e.printStackTrace();
                    showError("Lỗi: " + e.getMessage());
                }
            }
        }).start();
    }

    /**
     * Đọc InputStream thành String
     */
    private String readInputStream(InputStream inputStream) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder stringBuilder = new StringBuilder();
        String line;
        
        while ((line = reader.readLine()) != null) {
            stringBuilder.append(line);
        }
        
        reader.close();
        return stringBuilder.toString();
    }

    /**
     * Hiển thị/ẩn loading indicator
     */
    private void showLoading(final boolean show) {
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
                buttonFetchData.setEnabled(!show);
                buttonFetchAll.setEnabled(!show);
            }
        });
    }

    /**
     * Hiển thị lỗi
     */
    private void showError(final String message) {
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                textViewResult.setText("❌ " + message);
                textViewAllPosts.setText("");
                showLoading(false);
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}