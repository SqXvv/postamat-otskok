package com.otskok.cellmanager;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;


public class KioskModeManager {

    private static final String TAG = "KioskModeManager";
    private Context context;
    private DevicePolicyManager devicePolicyManager;
    private ComponentName adminComponent;

    public KioskModeManager(Context context) {
        this.context = context;
        this.devicePolicyManager = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        this.adminComponent = new ComponentName(context, AdminReceiver.class);
    }

    public void enableKioskMode(Activity activity) {
        try {
            if (devicePolicyManager.isDeviceOwnerApp(context.getPackageName())) {

                IntentFilter homeIntentFilter = new IntentFilter(Intent.ACTION_MAIN);
                homeIntentFilter.addCategory(Intent.CATEGORY_HOME);
                homeIntentFilter.addCategory(Intent.CATEGORY_DEFAULT);

                devicePolicyManager.addPersistentPreferredActivity(
                    adminComponent,
                    homeIntentFilter,
                    new ComponentName(context, MainActivity.class)
                );


                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    devicePolicyManager.setStatusBarDisabled(adminComponent, true);
                }


                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    devicePolicyManager.setKeyguardDisabled(adminComponent, true);
                }


                hideSystemUI(activity);

                Log.i(TAG, "Kiosk mode enabled");
            } else {
                Log.w(TAG, "App is not device owner, kiosk mode not available");

                hideSystemUI(activity);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error enabling kiosk mode", e);

            hideSystemUI(activity);
        }
    }

    public void disableKioskMode(Activity activity) {
        try {
            if (devicePolicyManager.isDeviceOwnerApp(context.getPackageName())) {

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    devicePolicyManager.setStatusBarDisabled(adminComponent, false);
                }


                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    devicePolicyManager.setKeyguardDisabled(adminComponent, false);
                }


                showSystemUI(activity);

                Log.i(TAG, "Kiosk mode disabled");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error disabling kiosk mode", e);
        }
    }

    private Intent getHomeIntentFilter() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        intent.addCategory(Intent.CATEGORY_DEFAULT);
        return intent;
    }

    private void hideSystemUI(Activity activity) {
        if (activity != null) {
            activity.getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );


            activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
    }

    private void showSystemUI(Activity activity) {
        if (activity != null) {
            activity.getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
            activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
    }


}
