package com.example.lockguard;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.UserHandle;

import androidx.annotation.NonNull;

public class LockGuardDeviceAdminReceiver extends DeviceAdminReceiver {

    @Override
    public void onPasswordFailed(@NonNull Context context, @NonNull Intent intent, @NonNull UserHandle user) {
        super.onPasswordFailed(context, intent, user);
        Intent captureIntent = new Intent(context, SilentCaptureActivity.class);
        captureIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(captureIntent);
    }
}
