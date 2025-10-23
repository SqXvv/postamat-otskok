package com.otskok.cellmanager;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.widget.Toast;

import java.io.DataOutputStream;

public class USBBroadcastReceiver extends BroadcastReceiver {
    private SerialCommunication serialComm;
    private static final String ACTION_USB_DEVICE_ATTACHED = "android.hardware.usb.action.USB_DEVICE_ATTACHED";
    public static final String ACTION_USB_PERMISSION = "com.otskok.cellmanager.USB_PERMISSION";
    private UsbManager usbManager;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (null == context) {
            return;
        }
        serialComm = SerialCommunication.getInstance(context);
        usbManager = (UsbManager) context.getSystemService(Context.USB_SERVICE);

        String action = intent.getAction();
        if (ACTION_USB_DEVICE_ATTACHED.equals(action)) {
            synchronized (this) {
                UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                    if (device != null) {
                        PendingIntent accessIntent = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);

                        usbManager.requestPermission(device, accessIntent);
                        serialComm.connectToDevice(device);
                        Toast.makeText(context, "подключился к адаптеру", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }
}
