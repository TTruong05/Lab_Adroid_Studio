package com.example.lab_adroid_studio;

import android.app.Service;
import android.content.Intent;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.ToneGenerator;
import android.os.IBinder;
import android.util.Log;
import android.widget.Toast;

/**
 * Service để phát nhạc ở chế độ nền
 */
public class MusicService extends Service {

    private static final String TAG = "MusicService";
    private MediaPlayer mediaPlayer;
    private ToneGenerator toneGenerator;
    private boolean useToneGenerator = false;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Service onCreate()");
        
        try {
            // Thử khởi tạo MediaPlayer với file nhạc trong thư mục raw
            mediaPlayer = MediaPlayer.create(this, R.raw.sample_music);
            
            if (mediaPlayer != null) {
                mediaPlayer.setLooping(true); // Lặp lại khi hết bài
                mediaPlayer.setVolume(1.0f, 1.0f); // Set volume 100%
                
                // Thêm listener để theo dõi trạng thái
                mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                    @Override
                    public boolean onError(MediaPlayer mp, int what, int extra) {
                        Log.e(TAG, "MediaPlayer Error - what: " + what + ", extra: " + extra);
                        return false;
                    }
                });
                
                mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                    @Override
                    public void onPrepared(MediaPlayer mp) {
                        Log.d(TAG, "MediaPlayer prepared successfully");
                    }
                });
                
                Log.d(TAG, "MediaPlayer initialized successfully");
            } else {
                Log.e(TAG, "MediaPlayer is NULL - file might not exist or format error");
                initializeToneGenerator();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error creating MediaPlayer: " + e.getMessage());
            e.printStackTrace();
            initializeToneGenerator();
        }
    }

    /**
     * Khởi tạo ToneGenerator như phương án dự phòng
     */
    private void initializeToneGenerator() {
        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);
            useToneGenerator = true;
            Log.d(TAG, "ToneGenerator initialized as fallback");
            Toast.makeText(this, "Sử dụng âm thanh dự phòng (không có file MP3)", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.e(TAG, "Error creating ToneGenerator: " + e.getMessage());
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Service onStartCommand()");
        
        if (useToneGenerator && toneGenerator != null) {
            // Sử dụng ToneGenerator để phát âm thanh liên tục
            new Thread(new Runnable() {
                @Override
                public void run() {
                    for (int i = 0; i < 10; i++) {
                        if (toneGenerator != null) {
                            toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 500);
                            try {
                                Thread.sleep(600);
                            } catch (InterruptedException e) {
                                break;
                            }
                        }
                    }
                }
            }).start();
            
            Toast.makeText(this, "🔊 Phát âm thanh beep (dự phòng)", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Playing tone with ToneGenerator");
            
        } else if (mediaPlayer != null) {
            if (!mediaPlayer.isPlaying()) {
                try {
                    mediaPlayer.start();
                    Log.d(TAG, "Music started playing successfully");
                    Toast.makeText(this, "🎵 Bắt đầu phát nhạc MP3", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Log.e(TAG, "Error starting MediaPlayer: " + e.getMessage());
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            } else {
                Log.d(TAG, "Music is already playing");
            }
        } else {
            Log.e(TAG, "Cannot start music - both MediaPlayer and ToneGenerator are null");
            Toast.makeText(this, "Lỗi: Không thể phát nhạc. Kiểm tra file sample_music.mp3", Toast.LENGTH_LONG).show();
            stopSelf();
        }
        
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "Service onDestroy()");
        
        // Dừng và giải phóng MediaPlayer
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (Exception e) {
                Log.e(TAG, "Error releasing MediaPlayer: " + e.getMessage());
            }
            mediaPlayer = null;
            Log.d(TAG, "MediaPlayer released");
        }
        
        // Giải phóng ToneGenerator
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
            Log.d(TAG, "ToneGenerator released");
        }
        
        Toast.makeText(this, "⏹️ Dừng phát nhạc", Toast.LENGTH_SHORT).show();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
