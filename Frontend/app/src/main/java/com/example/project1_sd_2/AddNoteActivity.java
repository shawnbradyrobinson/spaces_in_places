package com.example.project1_sd_2;

import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

public class AddNoteActivity extends AppCompatActivity {
    // Buttons
    private Button getButton, postButton, deleteButton, updateButton;
    private TextView getNoteView, errBox;
    private EditText noteIdText, createNoteText, deleteIdText, updateIdText, updateNoteText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_note);

        //initializing buttons
        getButton = findViewById(R.id.getNoteButton);
        postButton = findViewById(R.id.postNoteButton);
        deleteButton = findViewById(R.id.deleteNoteButton);
        updateButton = findViewById(R.id.updateNoteButton);
        getNoteView = findViewById(R.id.getNoteText);
        //pinIdText = findViewById(R.id.pinIdText);
        noteIdText = findViewById(R.id.noteIdText);
        createNoteText = findViewById(R.id.createNoteText);
        deleteIdText = findViewById(R.id.deleteIdText);
        updateIdText = findViewById(R.id.updateIdText);
        updateNoteText = findViewById(R.id.updateNoteText);
        errBox = findViewById(R.id.notesErrBox);

        //listeners

        getButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getRequest();
            }
        });

        postButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //String pinId = pinIdText.getText().toString();
                String noteId = noteIdText.getText().toString();
                String noteText = createNoteText.getText().toString();

                JSONObject body = new JSONObject();
                JSONObject user = new JSONObject();
                try {
                    //body.put("parentId", noteId);
                    body.put("note", noteText);
                    //body.put("user_id", noteId);

                    //sending the user to backend
                    user.put("id", noteId);
                    body.put("user", user);
                    postRequest(body);
                } catch (JSONException e) {
                    e.printStackTrace();
                }

            }
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String noteId = deleteIdText.getText().toString();

                JSONObject body = new JSONObject();
                try {
                    body.put("id", noteId);
                    deleteRequest(body);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String noteId = updateIdText.getText().toString();
                String noteText = updateNoteText.getText().toString();

                JSONObject body = new JSONObject();
                try {
                    body.put("id", noteId);
                    body.put("note", noteText);
                    updateRequest(body);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

    }

    //requests
    private void getRequest() {
        JsonObjectRequest noteRequest = new JsonObjectRequest(
                Request.Method.GET,
                ApiConfig.BASE_URL + "/notes/1",
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        errBox.setVisibility(INVISIBLE);
                        getNoteView.setText(jsonObject.toString());
                        Log.d("success", jsonObject.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        errBox.setVisibility(VISIBLE);
                        errBox.setText("GET Error");
                        Log.d("failure", volleyError.toString());
                    }
                }
        ){};

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(noteRequest);
    }
    private void postRequest(JSONObject body) throws JSONException {
        JsonObjectRequest noteRequest = new JsonObjectRequest(
                Request.Method.POST,
                ApiConfig.BASE_URL + "/notes",
                body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        errBox.setVisibility(VISIBLE);
                        errBox.setText("New note created");
                        //errBox.setText(jsonObject.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        errBox.setVisibility(VISIBLE);
                        errBox.setText("POST Error");
                    }
                }
        ){};

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(noteRequest);
    }

    private void deleteRequest(JSONObject body) throws JSONException {
        JsonObjectRequest noteRequest = new JsonObjectRequest(
                Request.Method.DELETE,
                ApiConfig.BASE_URL + "/notes/" + body.get("id"),
                body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        errBox.setVisibility(VISIBLE);
                        errBox.setText("Note Deleted.");
                        errBox.setText(jsonObject.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        errBox.setVisibility(VISIBLE);
                        errBox.setText("DELETE Error");
                    }
                }
        ){};

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(noteRequest);

    }

    private void updateRequest(JSONObject body) throws JSONException {
        JsonObjectRequest noteRequest = new JsonObjectRequest(
                Request.Method.PATCH,
                ApiConfig.BASE_URL + "/notes/edit_note/" + body.get("id"),
                body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        errBox.setVisibility(VISIBLE);
                        errBox.setText("Note Updated.");
                        //errBox.setText(jsonObject.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        errBox.setVisibility(VISIBLE);
                        errBox.setText("PATCH Error");
                    }
                }
        ){};

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(noteRequest);
    }
}