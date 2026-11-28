package com.example.safemesh;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText phoneBox;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        phoneBox = findViewById(R.id.phoneBox);
        Button saveButton = findViewById(R.id.saveButton);
        Button sosButton = findViewById(R.id.sosButton);

        // Saved phone number is remembered even after closing the app
        prefs = getSharedPreferences("safemesh", MODE_PRIVATE);
        phoneBox.setText(prefs.getString("phone", ""));

        // Ask the user for permission to send SMS and read location
        ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.SEND_SMS,
                Manifest.permission.ACCESS_FINE_LOCATION}, 1);

        saveButton.setOnClickListener(v -> {
            String number = phoneBox.getText().toString().trim();
            prefs.edit().putString("phone", number).apply();
            Toast.makeText(this, "Contact saved", Toast.LENGTH_SHORT).show();
        });

        sosButton.setOnClickListener(v -> sendSos());
    }

    private void sendSos() {
        String phone = prefs.getString("phone", "");
        if (phone.isEmpty()) {
            Toast.makeText(this, "Please save a contact number first", Toast.LENGTH_LONG).show();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "SMS permission is not allowed", Toast.LENGTH_LONG).show();
            return;
        }

        // 1. Find the last known location
        String mapLink = "Location not found";
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            Location loc = null;
            try {
                loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (loc == null) {
                    loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                }
            } catch (SecurityException e) {
                // permission missing, ignore
            }
            if (loc != null) {
                mapLink = "https://maps.google.com/?q=" + loc.getLatitude() + "," + loc.getLongitude();
            }
        }

        // 2. Find the battery level
        BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE);
        int battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);

        // 3. Build and send the message
        String message = "SOS! I need help. Location: " + mapLink + " Battery: " + battery + "%";
        try {
            SmsManager sms;
            if (Build.VERSION.SDK_INT >= 31) {
                sms = getSystemService(SmsManager.class);
            } else {
                sms = SmsManager.getDefault();
            }
            ArrayList<String> parts = sms.divideMessage(message);
            sms.sendMultipartTextMessage(phone, null, parts, null, null);
            Toast.makeText(this, "SOS sent!", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not send SMS", Toast.LENGTH_LONG).show();
        }
    }
}
