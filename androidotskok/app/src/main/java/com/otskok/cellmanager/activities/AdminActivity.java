package com.otskok.cellmanager;

import static com.otskok.cellmanager.USBBroadcastReceiver.ACTION_USB_PERMISSION;

import android.app.PendingIntent;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AdminActivity extends BaseActivity {

    private SerialCommunication serialComm;
    private TextView statusText;
    private TextView statusTextTop;
    private KioskModeManager kioskModeManager;

    private UsbManager usbManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        serialComm = SerialCommunication.getInstance(this);
        usbManager = (UsbManager) getSystemService(USB_SERVICE);
        statusText = findViewById(R.id.statusText);
        statusTextTop = findViewById(R.id.statusTextTop);
        updateConnectionStatus();




        Button backButton = findViewById(R.id.backButton);
        Button searchButton = findViewById(R.id.searchButton);
        Button statusButton = findViewById(R.id.statusButton);
        Button locksButton = findViewById(R.id.locksButton);
        Button cellsButton = findViewById(R.id.cellsButton);

        backButton.setOnClickListener(v -> finish());

        searchButton.setOnClickListener(v -> {

            UsbDevice device = serialComm.searchBoard();
            if (device != null) {
                PendingIntent permissionIntent = PendingIntent.getBroadcast(this, 0, new Intent(ACTION_USB_PERMISSION), PendingIntent.FLAG_IMMUTABLE);
                usbManager.requestPermission(device, permissionIntent);
                serialComm.connectToDevice(device);
                updateConnectionStatus();
                Toast.makeText(this, "Плата найдена", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Плата не найдена, выберите порт вручную", Toast.LENGTH_SHORT).show();
            }
        });

        statusButton.setOnClickListener(v -> {
            String status = serialComm.getBoardStatus();
            statusText.setText(status);
        });

        locksButton.setOnClickListener(v -> {
            String locks = serialComm.getLocksStatus();
            statusText.setText(locks);
        });

        cellsButton.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, CellManagerActivity.class);
            startActivity(intent);
        });
    }

    private void updateConnectionStatus() {
        statusTextTop.setText("Статус: " + (serialComm.isConnected() ? "Подключено" : "Не подключено"));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

    }
}
