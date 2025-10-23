package com.otskok.cellmanager;

import androidx.appcompat.app.AppCompatActivity;

public class BaseActivity extends AppCompatActivity {

    protected KioskModeManager kioskModeManager;

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        kioskModeManager = new KioskModeManager(this);
        kioskModeManager.enableKioskMode(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (kioskModeManager != null) {
            kioskModeManager.disableKioskMode(this);
        }
    }
}
