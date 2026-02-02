package com.example.lab_adroid_studio;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_READ_CONTACTS = 100;
    private static final String TAG = "ContactsApp";
    private ListView listViewContacts;
    private ArrayList<String> contactsList;
    private ArrayAdapter<String> adapter;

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

        // Khởi tạo ListView
        listViewContacts = findViewById(R.id.listViewContacts);
        contactsList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, contactsList);
        listViewContacts.setAdapter(adapter);

        // Kiểm tra và xin quyền READ_CONTACTS
        checkAndRequestPermission();
    }

    private void checkAndRequestPermission() {
        // Kiểm tra xem đã có quyền READ_CONTACTS chưa
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            
            // Nếu chưa có quyền, yêu cầu quyền từ người dùng
            Log.d(TAG, "Chưa có quyền READ_CONTACTS, đang yêu cầu...");
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    REQUEST_READ_CONTACTS);
        } else {
            // Đã có quyền, đọc danh bạ
            Log.d(TAG, "Đã có quyền READ_CONTACTS");
            readContacts();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == REQUEST_READ_CONTACTS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Quyền được cấp, đọc danh bạ
                Log.d(TAG, "Quyền READ_CONTACTS đã được cấp");
                Toast.makeText(this, "Quyền đã được cấp", Toast.LENGTH_SHORT).show();
                readContacts();
            } else {
                // Quyền bị từ chối
                Log.d(TAG, "Quyền READ_CONTACTS bị từ chối");
                Toast.makeText(this, "Cần quyền truy cập danh bạ để hiển thị danh sách", 
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void readContacts() {
        contactsList.clear();
        
        // Sử dụng ContentResolver để query danh bạ
        Cursor cursor = getContentResolver().query(
                ContactsContract.Contacts.CONTENT_URI,
                null,
                null,
                null,
                ContactsContract.Contacts.DISPLAY_NAME + " ASC"
        );

        if (cursor != null && cursor.getCount() > 0) {
            Log.d(TAG, "Tìm thấy " + cursor.getCount() + " contacts");
            
            while (cursor.moveToNext()) {
                // Lấy ID và tên của contact
                int idIndex = cursor.getColumnIndex(ContactsContract.Contacts._ID);
                int nameIndex = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME);
                int hasPhoneIndex = cursor.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER);
                
                if (idIndex >= 0 && nameIndex >= 0 && hasPhoneIndex >= 0) {
                    String contactId = cursor.getString(idIndex);
                    String name = cursor.getString(nameIndex);
                    int hasPhone = cursor.getInt(hasPhoneIndex);
                    
                    String contactInfo = name;
                    
                    // Nếu contact có số điện thoại
                    if (hasPhone > 0) {
                        // Query số điện thoại
                        Cursor phoneCursor = getContentResolver().query(
                                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                                null,
                                ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                                new String[]{contactId},
                                null
                        );
                        
                        if (phoneCursor != null) {
                            StringBuilder phones = new StringBuilder();
                            while (phoneCursor.moveToNext()) {
                                int phoneIndex = phoneCursor.getColumnIndex(
                                        ContactsContract.CommonDataKinds.Phone.NUMBER);
                                if (phoneIndex >= 0) {
                                    String phoneNumber = phoneCursor.getString(phoneIndex);
                                    if (phones.length() > 0) {
                                        phones.append(", ");
                                    }
                                    phones.append(phoneNumber);
                                }
                            }
                            phoneCursor.close();
                            
                            if (phones.length() > 0) {
                                contactInfo = name + "\n" + phones.toString();
                            }
                        }
                    }
                    
                    // Thêm vào danh sách và log
                    contactsList.add(contactInfo);
                    Log.d(TAG, "Contact: " + contactInfo);
                }
            }
            cursor.close();
            
            // Cập nhật ListView
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Đã tải " + contactsList.size() + " contacts", 
                    Toast.LENGTH_SHORT).show();
        } else {
            Log.d(TAG, "Không tìm thấy contacts");
            Toast.makeText(this, "Không có contacts trong danh bạ", Toast.LENGTH_SHORT).show();
        }
    }
}