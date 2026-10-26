package com.example.project1_sd_2;

import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

public class WebSocketManager {

    private static WebSocketManager instance;
    private MyWebSocketClient webSocketClient;
    private WebSocketListener webSocketListener;

    private WebSocketManager() {}

    public static synchronized WebSocketManager getInstance() {
        if (instance == null) {
            instance = new WebSocketManager();
        }
        return instance;
    }

    public void setWebSocketListener(WebSocketListener listener) {
        this.webSocketListener = listener;
    }

    public void removeWebSocketListener() {
        this.webSocketListener = null;
    }

    public void connectWebSocket(String serverUrl) {
        try {
            disconnectWebSocket();   // don't leak an earlier connection
            webSocketClient = new MyWebSocketClient(URI.create(serverUrl));
            webSocketClient.connect();
        } catch (Exception e) {
            Log.e("WebSocket", "connect failed", e);
            if (webSocketListener != null) {
                webSocketListener.onWebSocketError(e);
            }
        }
    }

    public boolean isOpen() {
        return webSocketClient != null && webSocketClient.isOpen();
    }

    public void sendMessage(String message) {
        if (isOpen()) {
            webSocketClient.send(message);
        }
    }

    public void disconnectWebSocket() {
        if (webSocketClient != null) {
            webSocketClient.close();
            webSocketClient = null;
        }
    }

    private class MyWebSocketClient extends WebSocketClient {

        private MyWebSocketClient(URI serverUri) {
            super(serverUri);
        }

        @Override
        public void onOpen(ServerHandshake handshakedata) {
            Log.d("WebSocket", "Connected");
            if (webSocketListener != null) webSocketListener.onWebSocketOpen(handshakedata);
        }

        @Override
        public void onMessage(String message) {
            Log.d("WebSocket", "Received: " + message);
            if (webSocketListener != null) webSocketListener.onWebSocketMessage(message);
        }

        @Override
        public void onClose(int code, String reason, boolean remote) {
            Log.d("WebSocket", "Closed: " + code + " " + reason);
            if (webSocketListener != null) webSocketListener.onWebSocketClose(code, reason, remote);
        }

        @Override
        public void onError(Exception ex) {
            Log.e("WebSocket", "Error", ex);
            if (webSocketListener != null) webSocketListener.onWebSocketError(ex);
        }
    }
}