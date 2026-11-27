package com.example.lockguard;

import android.Manifest;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private TextView tvStatus;
    private DevicePolicyManager dpm;
    private ComponentName adminComponent;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Toast.makeText(this, "تم منح صلاحية الكاميرا", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "تم رفض صلاحية الكاميرا", Toast.LENGTH_SHORT).show();
                }
                updateStatus();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        Button btnEnableAdmin = findViewById(R.id.btnEnableAdmin);
        Button btnRequestCamera = findViewById(R.id.btnRequestCamera);
        Button btnTestCapture = findViewById(R.id.btnTestCapture);

        dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        adminComponent = new ComponentName(this, LockGuardDeviceAdminReceiver.class);

        btnEnableAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
            intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent);
            intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, getString(R.string.admin_desc));
            startActivity(intent);
        });

        btnRequestCamera.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            } else {
                Toast.makeText(this, "صلاحية الكاميرا مفعلة مسبقاً", Toast.LENGTH_SHORT).show();
            }
        });

        btnTestCapture.setOnClickListener(v -> {
            Intent intent = new Intent(this, SilentCaptureActivity.class);
            startActivity(intent);
        });

        updateStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private void updateStatus() {
        boolean isAdmin = dpm != null && dpm.isAdminActive(adminComponent);
        boolean hasCamera = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
        tvStatus.setText("مسؤول الجهاز: " + (isAdmin ? "مفعل" : "غير مفعل")
                + " | الكاميرا: " + (hasCamera ? "ممنوحة" : "غير ممنوحة"));
    }
}
