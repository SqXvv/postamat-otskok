package com.otskok.cellmanager;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONArray;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class HeartbeatManager {

    private static final String TAG = "HeartbeatManager";
    private Context context;
    private OkHttpClient httpClient;
    private ScheduledExecutorService scheduler;
    private String apiBaseUrl;
    private boolean isConnected = false;
    private SafeModeListener safeModeListener;

    public interface SafeModeListener {
        void onSafeModeChanged(boolean safeMode);
    }

    public HeartbeatManager(Context context, String apiBaseUrl, SafeModeListener listener) {
        this.context = context;
        this.apiBaseUrl = apiBaseUrl;
        this.safeModeListener = listener;
        this.httpClient = new OkHttpClient();
        this.scheduler = Executors.newScheduledThreadPool(2);
    }

    public void startHeartbeat() {

        scheduler.scheduleAtFixedRate(this::sendHeartbeat, 0, 15, TimeUnit.SECONDS);


    }

    private void sendHeartbeat() {
        try {
            JSONObject json = new JSONObject();
            json.put("device_id", "android_device_1");
            json.put("timestamp", System.currentTimeMillis());

            MediaType JSON = MediaType.get("application/json; charset=utf-8");
            RequestBody body = RequestBody.create(json.toString(), JSON);

            Request request = new Request.Builder()
                .url(apiBaseUrl + "/hardware/heartbeat")
                .post(body)
                .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.code() == 200) {
                    JSONObject responseJson = new JSONObject(response.body().string());


                    JSONArray commands = responseJson.optJSONArray("commands");
                    if (commands != null && commands.length() > 0) {
                        processCommands(commands);
                    }

                    if (!isConnected) {
                        isConnected = true;
                        Log.i(TAG, "Соединение с сервером установлено");
                        showToast("Соединение с сервером установлено");
                    }


                    updateSafeMode(false);

                } else {
                    handleConnectionError("Ошибка отправки heartbeat: " + response.code());
                }
            }

        } catch (Exception e) {
            handleConnectionError("Ошибка heartbeat: " + e.getMessage());
        }
    }

    private void processCommands(JSONArray commands) {
        try {
            for (int i = 0; i < commands.length(); i++) {
                JSONObject command = commands.getJSONObject(i);
                String type = command.getString("type");

                if ("open_cell".equals(type)) {
                    int cellNumber = command.getInt("cell_number");
                    Log.i(TAG, "Получена команда открытия ячейки: " + cellNumber);


                    executeOpenCellCommand(cellNumber);
                }
            }
        } catch (JSONException e) {
            Log.e(TAG, "Ошибка обработки команд", e);
        }
    }

    private void executeOpenCellCommand(int cellNumber) {

        if (context instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) context;
            boolean success = mainActivity.openCellFromApi(cellNumber);


            sendCellOpenedConfirmation(cellNumber, success);
        }
    }

    private void sendCellOpenedConfirmation(int cellNumber, boolean success) {
        new Thread(() -> {
            try {
                JSONObject json = new JSONObject();
                json.put("cellNumber", cellNumber);
                json.put("success", success);
                json.put("timestamp", System.currentTimeMillis());

                MediaType JSON = MediaType.get("application/json; charset=utf-8");
                RequestBody body = RequestBody.create(json.toString(), JSON);

                Request request = new Request.Builder()
                    .url(apiBaseUrl + "/hardware/cells/" + cellNumber + "/opened")
                    .post(body)
                    .build();

                try (Response response = httpClient.newCall(request).execute()) {
                    Log.d(TAG, "Подтверждение отправлено: " + response.body().string());
                }

            } catch (Exception e) {
                Log.e(TAG, "Ошибка отправки подтверждения", e);
            }
        }).start();
    }


    private void handleConnectionError(String error) {
        if (isConnected) {
            isConnected = false;
            Log.w(TAG, "Соединение с сервером потеряно: " + error);
            showToast("Соединение с сервером потеряно");
        }


        updateSafeMode(true);
    }

    private void updateSafeMode(boolean newSafeMode) {
        if (safeModeListener != null) {
            safeModeListener.onSafeModeChanged(newSafeMode);
        }
    }

    private void showToast(String message) {

        ((MainActivity) context).runOnUiThread(() ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        );
    }

    public void stopHeartbeat() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
            }
        }
    }

    public boolean isConnected() {
        return isConnected;
    }
}
