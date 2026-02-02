package com.example.lab_adroid_studio;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

/**
 * BroadcastReceiver để lắng nghe sự kiện thay đổi chế độ máy bay
 */
public class MyReceiver extends BroadcastReceiver {

    private static final String TAG = "MyReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        // Kiểm tra action của intent
        if (Intent.ACTION_AIRPLANE_MODE_CHANGED.equals(intent.getAction())) {
            // Lấy trạng thái chế độ máy bay
            boolean isAirplaneModeOn = isAirplaneModeOn(context);
            
            Log.d(TAG, "Airplane Mode changed: " + isAirplaneModeOn);
            
            // Hiển thị Toast thông báo
            if (isAirplaneModeOn) {
                Toast.makeText(context, "✈️ Chế độ máy bay: BẬT", Toast.LENGTH_LONG).show();
                Log.i(TAG, "Chế độ máy bay đã được BẬT");
            } else {
                Toast.makeText(context, "📱 Chế độ máy bay: TẮT", Toast.LENGTH_LONG).show();
                Log.i(TAG, "Chế độ máy bay đã được TẮT");
            }
        }
    }

    /**
     * Kiểm tra trạng thái chế độ máy bay
     */
    private boolean isAirplaneModeOn(Context context) {
        return Settings.Global.getInt(
                context.getContentResolver(),
                Settings.Global.AIRPLANE_MODE_ON,
                0
        ) != 0;
    }
}
