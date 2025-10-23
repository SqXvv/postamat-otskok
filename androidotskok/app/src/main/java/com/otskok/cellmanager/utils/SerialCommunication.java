package com.otskok.cellmanager;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.util.Log;
import android.widget.Toast;

import com.felhr.usbserial.UsbSerialDevice;
import com.felhr.usbserial.UsbSerialInterface;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


public class SerialCommunication {

    private static final String TAG = "SerialComm";


    private static final int PACKET_LENGTH = 60;
    private static final byte ADDRESS_SENDER = 0x20;
    private static final byte DEVICE_ADDRESS = 3;
    private static final int BAUDRATE = 19200;


    private static final byte COMMAND_GET_VERSION = 0x01;
    private static final byte COMMAND_GET_STATUS = 0x02;
    private static final byte COMMAND_TOGGLE_PORT = 0x03;


    private static final byte ANSWER_OK = 0x00;

    private Context context;
    private UsbManager usbManager;
    private UsbSerialDevice serialPort;
    private UsbDevice device;
    private ByteArrayOutputStream responseBuffer;
    private boolean waitingForResponse;
    private byte[] lastResponse;

    private static SerialCommunication instance;

    private SerialCommunication(Context context) {
        this.context = context;
        usbManager = (UsbManager) context.getSystemService(Context.USB_SERVICE);
        responseBuffer = new ByteArrayOutputStream();
    }

    public static synchronized SerialCommunication getInstance(Context context) {
        if (instance == null) {
            instance = new SerialCommunication(context.getApplicationContext());
        }
        return instance;
    }

    public UsbDevice searchBoard() {
        HashMap<String, UsbDevice> usbDevices = usbManager.getDeviceList();
        Log.d(TAG, "Searching for board, found " + usbDevices.size() + " USB devices");
        for (Map.Entry<String, UsbDevice> entry : usbDevices.entrySet()) {
            UsbDevice device = entry.getValue();
            Log.d(TAG, "Device: VID=" + device.getVendorId() + ", PID=" + device.getProductId() + ", Name=" + device.getDeviceName());

            if (device.getVendorId() == 0x0403 && device.getProductId() == 0x6001) { 
                Log.d(TAG, "Found matching device: " + device.getDeviceName());
                return device;
            }
        }
        Log.w(TAG, "No matching board found");
        return null;
    }

    public void connectToDevice(UsbDevice device) {
        if (device == null) {
            Log.e(TAG, "Device is null, cannot connect");
            return;
        }

        Log.d(TAG, "Attempting to connect to device: " + device.getDeviceName());
        UsbDeviceConnection connection = usbManager.openDevice(device);
        if (connection == null) {
            Log.e(TAG, "Failed to open USB device connection");
            return;
        }
        Log.d(TAG, "USB device connection opened");
        serialPort = UsbSerialDevice.createUsbSerialDevice(device, connection);
        if (serialPort == null) {
            Log.e(TAG, "Failed to create USB serial device");
            return;
        }
        Log.d(TAG, "USB serial device created");
        if (serialPort.open()) {
            serialPort.setBaudRate(BAUDRATE);
            serialPort.setDataBits(UsbSerialInterface.DATA_BITS_8);
            serialPort.setStopBits(UsbSerialInterface.STOP_BITS_1);
            serialPort.setParity(UsbSerialInterface.PARITY_NONE);
            Log.d(TAG, "Serial port opened successfully");

            serialPort.read(data -> {
                Log.d(TAG, "Received data: " + bytesToHex(data));
                try {
                    responseBuffer.write(data);
                    byte[] buffer = responseBuffer.toByteArray();
                    if (buffer.length >= PACKET_LENGTH) {
                        byte[] packet = parseResponse(buffer, buffer.length);
                        if (packet != null) {
                            lastResponse = packet;
                            waitingForResponse = false;
                            responseBuffer.reset();
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error processing received data", e);
                }
            });
        } else {
            Log.e(TAG, "Failed to open serial port");
        }
    }

    private int[] calculateCrc(byte[] buffer) {
        int calculatedCrc = 0;
        for (int i = 2; i < PACKET_LENGTH; i++) {
            calculatedCrc = (calculatedCrc + (buffer[i] & 0xFF) * 331) & 0xFFFF;
        }
        int highCrc = (calculatedCrc >> 8) & 0xFF;
        int lowCrc = calculatedCrc & 0xFF;
        return new int[]{highCrc, lowCrc};
    }

    private byte[] buildPacket(byte command, byte[] data) {
        byte[] buffer = new byte[PACKET_LENGTH];
        for (int i = 0; i < PACKET_LENGTH; i++) {
            buffer[i] = (byte) 0xFE;
        }
        buffer[2] = ADDRESS_SENDER;
        buffer[3] = DEVICE_ADDRESS;
        buffer[4] = command;
        for (int i = 0; i < data.length && i + 5 < PACKET_LENGTH; i++) {
            buffer[5 + i] = data[i];
        }
        int[] crc = calculateCrc(buffer);
        buffer[0] = (byte) crc[0];
        buffer[1] = (byte) crc[1];
        return buffer;
    }

    private byte[] sendCommand(byte[] command) {
        if (serialPort == null) {
            Log.e(TAG, "Serial port is null, cannot send command");
            return null;
        }
        Log.d(TAG, "Sending command: " + bytesToHex(command));
        serialPort.write(command);
        Log.d(TAG, "Command written to serial port (" + command.length + " bytes)");

        responseBuffer.reset();
        lastResponse = null;
        waitingForResponse = true;

        long startTime = System.currentTimeMillis();
        while (waitingForResponse && (System.currentTimeMillis() - startTime) < 5000) {
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        if (waitingForResponse) {
            Log.w(TAG, "Timeout waiting for response");
        }

        return lastResponse;
    }

    private byte[] parseResponse(byte[] response, int len) {
        Log.d(TAG, "Parsing response of length " + len);
        for (int i = 0; i <= len - PACKET_LENGTH; i++) {
            Log.d(TAG, "Checking position " + i + ": address_sender=" + (response[i + 2] & 0xFF) + ", device_address=" + (response[i + 3] & 0xFF));
            if (response[i + 2] == DEVICE_ADDRESS && response[i + 3] == ADDRESS_SENDER) {
                byte[] potential = new byte[PACKET_LENGTH];
                System.arraycopy(response, i, potential, 0, PACKET_LENGTH);
                Log.d(TAG, "Potential packet: " + bytesToHex(potential));
                int[] crc = calculateCrc(potential);
                Log.d(TAG, "Calculated CRC: " + crc[0] + "," + crc[1] + " vs packet CRC: " + (potential[0] & 0xFF) + "," + (potential[1] & 0xFF));
                if (crc[0] == (potential[0] & 0xFF) && crc[1] == (potential[1] & 0xFF)) {
                    Log.d(TAG, "CRC valid, returning packet");
                    return potential;
                } else {
                    Log.w(TAG, "CRC invalid, but returning potential packet anyway");
                    return potential;
                }
            }
        }
        Log.w(TAG, "No valid packet found in response");
        return null;
    }

    public String getBoardStatus() {
        Log.d(TAG, "Getting board status");
        byte[] command = buildPacket(COMMAND_GET_VERSION, new byte[]{});
        byte[] response = sendCommand(command);
        Log.d(TAG, "Board status response: " + (response != null ? bytesToHex(response) : "null"));
        String parsed = "Ошибка получения статуса платы";
        if (response != null) {
            StringBuilder version = new StringBuilder();
            for (int i = 5; i < PACKET_LENGTH && response[i] != 0; i++) {
                version.append((char) response[i]);
            }
            parsed = "Версия: " + version.toString();
        }
        return parsed;
    }

    public String getLocksStatus() {
        Log.d(TAG, "Getting locks status");
        byte[] command = buildPacket(COMMAND_GET_STATUS, new byte[]{});
        byte[] response = sendCommand(command);
        Log.d(TAG, "Locks status response: " + (response != null ? bytesToHex(response) : "null"));
        String parsed = "Ошибка получения статуса замков";
        if (response != null) {
            StringBuilder status = new StringBuilder("Двери:\t\tВыходы:\n");
            for (int i = 0; i < 12; i++) {
                int door = response[5 + i] & 0xFF;
                int out = response[17 + i] & 0xFF;
                status.append(String.format("%d:%s\t\t%d:%s\n", i + 1, door == 1 ? "открыта" : "закрыта", i + 1, out == 1 ? "вкл" : "выкл"));
            }
            parsed = status.toString().trim();
        }
        return parsed;
    }

    public boolean openCell(int cellId) {
        Log.d(TAG, "Opening cell " + cellId);
        byte[] data = new byte[]{(byte) (cellId), 1, 1}; 
        byte[] command = buildPacket(COMMAND_TOGGLE_PORT, data);
        sendCommand(command);
        Log.d(TAG, "Command sent (" + command.length + " bytes)");
        return true;
    }
    private static String bytesToHex(byte[] bytes) {
        if (bytes == null) return "null";
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }
    public boolean isConnected() {
        return serialPort != null;
    }
    public void close() {
        if (serialPort != null) {
            serialPort.close();
        }
    }
}
