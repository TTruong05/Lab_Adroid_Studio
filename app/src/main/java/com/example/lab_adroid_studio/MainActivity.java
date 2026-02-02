package com.example.lab_adroid_studio;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private Button buttonPlayMusic;
    private Button buttonStopMusic;
    private MyReceiver airplaneModeReceiver;
    private boolean isServiceRunning = false;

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
        buttonPlayMusic = findViewById(R.id.buttonPlayMusic);
        buttonStopMusic = findViewById(R.id.buttonStopMusic);

        // Đăng ký BroadcastReceiver cho chế độ máy bay
        registerAirplaneModeReceiver();

        // Set click listener cho nút Play Music
        buttonPlayMusic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startMusicService();
            }
        });

        // Set click listener cho nút Stop Music
        buttonStopMusic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopMusicService();
            }
        });

        Log.d(TAG, "MainActivity created");
    }

    /**
     * Đăng ký BroadcastReceiver để lắng nghe sự kiện chế độ máy bay
     */
    private void registerAirplaneModeReceiver() {
        airplaneModeReceiver = new MyReceiver();
        IntentFilter filter = new IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED);
        registerReceiver(airplaneModeReceiver, filter);
        Log.d(TAG, "Airplane Mode Receiver registered");
        Toast.makeText(this, "📡 Đã đăng ký lắng nghe chế độ máy bay", Toast.LENGTH_SHORT).show();
    }

    /**
     * Khởi động Music Service
     */
    private void startMusicService() {
        Intent intent = new Intent(this, MusicService.class);
        startService(intent);
        isServiceRunning = true;
        
        buttonPlayMusic.setEnabled(false);
        buttonStopMusic.setEnabled(true);
        
        Log.d(TAG, "Music Service started");
        Toast.makeText(this, "🎵 Đang khởi động nhạc...", Toast.LENGTH_SHORT).show();
    }

    /**
     * Dừng Music Service
     */
    private void stopMusicService() {
        Intent intent = new Intent(this, MusicService.class);
        stopService(intent);
        isServiceRunning = false;
        
        buttonPlayMusic.setEnabled(true);
        buttonStopMusic.setEnabled(false);
        
        Log.d(TAG, "Music Service stopped");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        
        // Hủy đăng ký BroadcastReceiver
        if (airplaneModeReceiver != null) {
            unregisterReceiver(airplaneModeReceiver);
            Log.d(TAG, "Airplane Mode Receiver unregistered");
        }
        
        // Lưu ý: Service vẫn chạy ngầm ngay cả khi Activity bị destroy
        Log.d(TAG, "MainActivity destroyed (Music Service vẫn chạy nếu đã start)");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "MainActivity resumed");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "MainActivity paused (Music Service vẫn chạy)");
    }
}