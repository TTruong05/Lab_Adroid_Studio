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

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MultiThreadApp";
    private ProgressBar progressBar;
    private TextView textViewProgress;
    private TextView textViewStatus;
    private Button buttonStart;
    private Button buttonStartHandler;
    
    private Handler handler;
    private Thread downloadThread;
    private boolean isRunning = false;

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

        // Khởi tạo các view
        progressBar = findViewById(R.id.progressBar);
        textViewProgress = findViewById(R.id.textViewProgress);
        textViewStatus = findViewById(R.id.textViewStatus);
        buttonStart = findViewById(R.id.buttonStart);
        buttonStartHandler = findViewById(R.id.buttonStartHandler);
        
        // Khởi tạo Handler
        handler = new Handler(Looper.getMainLooper());

        // Set click listener cho nút Start (sử dụng runOnUiThread)
        buttonStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startDownloadWithRunOnUiThread();
            }
        });

        // Set click listener cho nút Start Handler (sử dụng Handler)
        buttonStartHandler.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startDownloadWithHandler();
            }
        });
    }

    /**
     * Phương thức 1: Sử dụng runOnUiThread để cập nhật UI
     */
    private void startDownloadWithRunOnUiThread() {
        if (isRunning) {
            Toast.makeText(this, "Download đang chạy!", Toast.LENGTH_SHORT).show();
            return;
        }

        isRunning = true;
        buttonStart.setEnabled(false);
        buttonStartHandler.setEnabled(false);
        progressBar.setProgress(0);
        
        Log.d(TAG, "Bắt đầu download với runOnUiThread");

        // Tạo Thread riêng để xử lý tác vụ nền
        downloadThread = new Thread(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i <= 100; i++) {
                    final int progress = i;
                    
                    // Sử dụng runOnUiThread để cập nhật UI từ Worker Thread
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setProgress(progress);
                            textViewProgress.setText(progress + "%");
                            textViewStatus.setText("Đang tải... (runOnUiThread)");
                            
                            Log.d(TAG, "Progress: " + progress + "%");
                            
                            if (progress == 100) {
                                textViewStatus.setText("Hoàn thành! ✓");
                                Toast.makeText(MainActivity.this, 
                                        "Download hoàn tất!", Toast.LENGTH_SHORT).show();
                                buttonStart.setEnabled(true);
                                buttonStartHandler.setEnabled(true);
                                isRunning = false;
                            }
                        }
                    });
                    
                    try {
                        // Giả lập độ trễ (50ms mỗi bước)
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        Log.e(TAG, "Thread bị interrupt: " + e.getMessage());
                        break;
                    }
                }
            }
        });
        
        downloadThread.start();
    }

    /**
     * Phương thức 2: Sử dụng Handler để cập nhật UI
     */
    private void startDownloadWithHandler() {
        if (isRunning) {
            Toast.makeText(this, "Download đang chạy!", Toast.LENGTH_SHORT).show();
            return;
        }

        isRunning = true;
        buttonStart.setEnabled(false);
        buttonStartHandler.setEnabled(false);
        progressBar.setProgress(0);
        
        Log.d(TAG, "Bắt đầu download với Handler");

        // Tạo Thread riêng để xử lý tác vụ nền
        downloadThread = new Thread(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i <= 100; i++) {
                    final int progress = i;
                    
                    // Sử dụng Handler để post message lên UI Thread
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setProgress(progress);
                            textViewProgress.setText(progress + "%");
                            textViewStatus.setText("Đang tải... (Handler)");
                            
                            Log.d(TAG, "Progress (Handler): " + progress + "%");
                            
                            if (progress == 100) {
                                textViewStatus.setText("Hoàn thành! ✓");
                                Toast.makeText(MainActivity.this, 
                                        "Download hoàn tất!", Toast.LENGTH_SHORT).show();
                                buttonStart.setEnabled(true);
                                buttonStartHandler.setEnabled(true);
                                isRunning = false;
                            }
                        }
                    });
                    
                    try {
                        // Giả lập độ trễ (50ms mỗi bước)
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        Log.e(TAG, "Thread bị interrupt: " + e.getMessage());
                        break;
                    }
                }
            }
        });
        
        downloadThread.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Dọn dẹp thread khi Activity bị destroy
        if (downloadThread != null && downloadThread.isAlive()) {
            downloadThread.interrupt();
        }
    }
}