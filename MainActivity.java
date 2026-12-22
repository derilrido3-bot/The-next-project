package com.zen.ffoverlay;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.lody.virtual.client.core.VirtualCore;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
        }

        // init virtual space
        new Thread(() -> {
            try {
                VirtualCore.get().startup(getApplicationContext());
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }).start();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(56, 56, 56, 56);

        TextView tv = new TextView(this);
        tv.setText("FF Overlay + Virtual Space\n\n1. Izin overlay\n2. Start overlay\n3. Load FF APK\n4. Launch FF");
        root.addView(tv);

        Button perm = new Button(this);
        perm.setText("Minta izin overlay");
        perm.setOnClickListener(v -> startActivity(
                new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()))));
        root.addView(perm);

        Button overlay = new Button(this);
        overlay.setText("Start overlay");
        overlay.setOnClickListener(v -> {
            Intent svc = new Intent(this, OverlayService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc);
            else startService(svc);
        });
        root.addView(overlay);

        Button loadFF = new Button(this);
        loadFF.setText("Load FF APK");
        loadFF.setOnClickListener(v -> new Thread(() -> {
            try {
                // install FF APK dari storage ke virtual space
                String apkPath = "/sdcard/Download/FF.apk";
                VirtualCore.get().installPackage(apkPath, 0);
                runOnUiThread(() -> Toast.makeText(this, "FF loaded", Toast.LENGTH_SHORT).show());
            } catch (Throwable t) {
                t.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Gagal: " + t.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start());
        root.addView(loadFF);

        Button launchFF = new Button(this);
        launchFF.setText("Launch FF");
        launchFF.setOnClickListener(v -> new Thread(() -> {
            try {
                VirtualCore.get().launchApp("com.dts.freefireth", 0);
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }).start());
        root.addView(launchFF);

        setContentView(root);
    }
}
