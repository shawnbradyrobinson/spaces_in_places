package com.example.project1_sd_2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.java_websocket.handshake.ServerHandshake;

/**
 * This holds the screen that comes up when a user joins a chat
 *
 * 
 *
 */
public class ChatActivity extends AppCompatActivity implements WebSocketListener {

    public static final String EXTRA_LOBBY_ID = "lobby_id";
    public static final String EXTRA_USER_ID = "user_id";
    public static final String EXTRA_TITLE = "title";

    private TextView statusView, logView;
    private ScrollView scrollView;
    private Button connectButton;
    private int lobbyId, userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        lobbyId = getIntent().getIntExtra(EXTRA_LOBBY_ID, -1);
        userId = getIntent().getIntExtra(EXTRA_USER_ID, -1);
        setTitle(getIntent().getStringExtra(EXTRA_TITLE));

        statusView = findViewById(R.id.chat_status);
        logView = findViewById(R.id.chat_log);
        scrollView = findViewById(R.id.chat_scroll);
        connectButton = findViewById(R.id.chat_connect_button);
        EditText input = findViewById(R.id.chat_input);
        Button sendButton = findViewById(R.id.chat_send_button);

        // Register as listener BEFORE connecting so the server's greeting isn't missed
        WebSocketManager.getInstance().setWebSocketListener(this);

        connectButton.setOnClickListener(v -> {
            if (WebSocketManager.getInstance().isOpen()) {
                WebSocketManager.getInstance().disconnectWebSocket();
            } else {
                connect();
            }
        });

        sendButton.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (!text.isEmpty()) {
                WebSocketManager.getInstance().sendMessage(text);
                input.setText("");
            }
        });

        if (lobbyId == -1 || userId == -1) {
            appendLine("Missing lobby or user id, can't connect.");
            connectButton.setEnabled(false);
            return;
        }

        connect();
    }

    private void connect() {
        // http://host:8080 -> ws://host:8080
        String wsUrl = ApiConfig.BASE_URL.replaceFirst("^http", "ws")
                + "/ws/chats/" + lobbyId + "/" + userId;
        appendLine("Connecting to " + wsUrl);
        statusView.setText("Connecting...");
        WebSocketManager.getInstance().connectWebSocket(wsUrl);
    }

    // ---- WebSocketListener (all called on a background thread) ----

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        runOnUiThread(() -> {
            statusView.setText("Connected");
            connectButton.setText("Disconnect");
        });
    }

    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> appendLine(message));
    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        String closedBy = remote ? "server" : "me";
        runOnUiThread(() -> {
            statusView.setText("Disconnected");
            connectButton.setText("Connect");
            appendLine("--- closed by " + closedBy + " (" + code + ") " + reason);
        });
    }

    @Override
    public void onWebSocketError(Exception ex) {
        runOnUiThread(() -> appendLine("Error: " + ex.getMessage()));
    }

    private void appendLine(String line) {
        logView.append(line + "\n");
        scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Detach first so the close callback doesn't touch destroyed views
        WebSocketManager.getInstance().removeWebSocketListener();
        WebSocketManager.getInstance().disconnectWebSocket();
    }
}