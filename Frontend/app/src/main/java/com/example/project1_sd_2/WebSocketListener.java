package com.example.project1_sd_2;

import org.java_websocket.handshake.ServerHandshake;

public interface WebSocketListener {
    void onWebSocketOpen(ServerHandshake handshakedata);
    void onWebSocketMessage(String message);
    void onWebSocketClose(int code, String reason, boolean remote);
    void onWebSocketError(Exception ex);
}