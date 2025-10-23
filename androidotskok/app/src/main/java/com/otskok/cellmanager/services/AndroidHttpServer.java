package com.otskok.cellmanager;

import android.content.Context;
import android.util.Log;

import fi.iki.elonen.NanoHTTPD;
import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;


public class AndroidHttpServer extends NanoHTTPD {

    private static final String TAG = "AndroidHttpServer";
    private Context context;
    private MainActivity mainActivity;
    private OkHttpClient httpClient;
    private String apiBaseUrl = "http":

    public AndroidHttpServer(Context context, MainActivity mainActivity) {
        super(8080);
        this.context = context;
        this.mainActivity = mainActivity;
        this.httpClient = new OkHttpClient();
    }

    @Override
    public Response serve(IHTTPSession session) {
        Log.d(TAG, "Request: " + session.getMethod() + " " + session.getUri());

        if (session.getMethod() == Method.POST && "/openCell".equals(session.getUri())) {
            return handleOpenCell(session);
        } else if (session.getMethod() == Method.GET && "/heartbeat".equals(session.getUri())) {
            return handleHeartbeat(session);
        }

        return newFixedLengthResponse(Response.Status.NOT_FOUND, "application/json",
            "{\"error\":\"Endpoint not found\"}");
    }

    private Response handleOpenCell(IHTTPSession session) {
        try {

            session.parseBody(null);
            String body = session.getQueryParameterString();


            JSONObject json = new JSONObject(body);
            int cellNumber = json.getInt("cellNumber");

            Log.d(TAG, "Opening cell: " + cellNumber);


            boolean success = mainActivity.openCellFromApi(cellNumber);

            JSONObject response = new JSONObject();
            response.put("success", success);
            if (success) {
                response.put("message", "Cell " + cellNumber + " opened successfully");


                sendCellOpenedToApi(cellNumber, true);
            } else {
                response.put("message", "Failed to open cell " + cellNumber);


                sendCellOpenedToApi(cellNumber, false);
            }

            return newFixedLengthResponse(Response.Status.OK, "application/json", response.toString());

        } catch (Exception e) {
            Log.e(TAG, "Error handling openCell request", e);
            try {
                JSONObject errorResponse = new JSONObject();
                errorResponse.put("success", false);
                errorResponse.put("error", e.getMessage());
                return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "application/json", errorResponse.toString());
            } catch (JSONException je) {
                return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "application/json",
                    "{\"success\":false,\"error\":\"Internal server error\"}");
            }
        }
    }

    private void sendCellOpenedToApi(int cellNumber, boolean success) {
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

                try (okhttp3.Response response = httpClient.newCall(request).execute()) {
                    Log.d(TAG, "API response: " + response.body().string());
                }

            } catch (Exception e) {
                Log.e(TAG, "Error sending cell opened to API", e);
            }
        }).start();
    }

    private Response handleHeartbeat(IHTTPSession session) {
        try {
            JSONObject response = new JSONObject();
            response.put("status", "ok");
            response.put("timestamp", System.currentTimeMillis());
            response.put("device_id", "android_device_1");

            return newFixedLengthResponse(Response.Status.OK, "application/json", response.toString());

        } catch (JSONException e) {
            Log.e(TAG, "Error handling heartbeat request", e);
            return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "application/json",
                "{\"error\":\"Internal server error\"}");
        }
    }

    public void setApiBaseUrl(String url) {
        this.apiBaseUrl = url;
    }
}
