package com.otskok.cellmanager;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import fi.iki.elonen.NanoHTTPD;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import java.io.IOException;


public class MainActivity extends BaseActivity {

    private SerialCommunication serialComm;
    private OkHttpClient client;
    private AndroidHttpServer httpServer;
    private HeartbeatManager heartbeatManager;
    private KioskModeManager kioskModeManager;
    private boolean safeMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        serialComm = SerialCommunication.getInstance(this);
        client = new OkHttpClient();


        Button btnAdmin = findViewById(R.id.btn_admin);


        btnAdmin.setVisibility(GONE);


        btnAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdminActivity.class);
            startActivity(intent);
        });

        setupApiUrl();


        startHeartbeatManager();
    }

    private void startHttpServer() {

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    httpServer = new AndroidHttpServer(MainActivity.this, MainActivity.this);
                    httpServer.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false);
                    android.util.Log.d("MainActivity", "HTTP сервер запущен на порту 8080");
                } catch (Exception e) {
                    android.util.Log.e("MainActivity", "Ошибка запуска HTTP-сервера", e);
                }
            }
        }).start();
    }


    public boolean openCellFromApi(int cellNumber) {
        return serialComm.openCell(cellNumber);
    }

    private void setupApiUrl() {


        String apiUrl = "http":
        if (httpServer != null) {
            httpServer.setApiBaseUrl(apiUrl);
        }
    }

    private void startHeartbeatManager() {
        String apiUrl = "http":
        heartbeatManager = new HeartbeatManager(this, apiUrl, new HeartbeatManager.SafeModeListener() {
            @Override
            public void onSafeModeChanged(boolean safeMode) {
                MainActivity.this.safeMode = safeMode;
                updateSafeModeUI(safeMode);
            }
        });
        heartbeatManager.startHeartbeat();
    }

    private void updateSafeModeUI(boolean safeMode) {
        runOnUiThread(() -> {

            String title = safeMode ? "ЗАЩИТНЫЙ РЕЖИМ" : "Управление ячейками";
            setTitle(title);



            findViewById(R.id.btn_admin).setVisibility(!safeMode ? VISIBLE : GONE);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (httpServer != null) {
            httpServer.stop();
        }
        if (heartbeatManager != null) {
            heartbeatManager.stopHeartbeat();
        }
        if (kioskModeManager != null) {
            kioskModeManager.disableKioskMode(this);
        }
    }
}
