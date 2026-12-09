package com.example.project1_sd_2;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.infowindow.InfoWindow;


public class DynamicPinInfoWindow extends InfoWindow {

    private final int userId;

    public DynamicPinInfoWindow(MapView mapView, int userId) {
        super(R.layout.dynamic_pin, mapView);
        this.userId = userId;
    }

    @Override
    public void onOpen(Object item) {

        // The item passed is the Marker that was clicked
        final Marker marker = (Marker) item;
        final JSONObject pin = (JSONObject) marker.getRelatedObject();
        final int pinId = pin.optInt("id", -1);
        final JSONObject lobby = pin.optJSONObject("Lobby");

        // Java mapping to xml elements
        View m_view = getView();
        TextView dynamic_pin_title_field = m_view.findViewById(R.id.dynamic_pin_title_text);
        TextView dynamic_pin_description_field = m_view.findViewById(R.id.dynamic_pin_description_text);
        ImageView edit_icon = m_view.findViewById(R.id.dynamic_pin_editIcon);
        ImageView delete_icon = m_view.findViewById(R.id.dynamic_pin_deleteIcon);
        Button join_button = m_view.findViewById(R.id.dynamic_pin_join);

        dynamic_pin_title_field.setText(pin.optString("PinName", "pin_fallback"));

        // Description lives in the pin's Note, not a "PinDescription" field
        String description = "";
        JSONObject note = pin.optJSONObject("Note");
        if (note != null) {
            description = note.optString("note", "");
        }
        dynamic_pin_description_field.setText(description);


        // ---------- EDIT ----------
        edit_icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Context ctx = getMapView().getContext();

                if (ctx instanceof FragmentActivity && pinId != -1) {
                    FragmentActivity activity = (FragmentActivity) ctx;
                    EditPinDialogFragment edit_fragment = EditPinDialogFragment.newInstance(
                            pinId, pin.optString("PinName", ""), false);
                    edit_fragment.show(activity.getSupportFragmentManager(), "EditPinDialogFragment");
                }

                close();
            }
        });


        // ---------- DELETE ----------
        delete_icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pinId == -1) {
                    return;
                }

                String url = ApiConfig.BASE_URL + "/pins/" + pinId;
                final Context ctx = getMapView().getContext().getApplicationContext();

                StringRequest delete_req = new StringRequest(
                        Request.Method.DELETE,
                        url,
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                // Remove the marker from the map overlay and refresh
                                MapView mapView = getMapView();
                                mapView.getOverlays().remove(marker);
                                mapView.invalidate();
                                close();
                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                Log.e("Volley error on pin delete", error.toString());
                                int status = -1;
                                if (error.networkResponse != null) {
                                    status = error.networkResponse.statusCode;
                                }
                                Toast.makeText(ctx, "Delete failed (HTTP " + status + ")",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });

                VolleySingleton.getInstance(ctx).addToRequestQueue(delete_req);
            }
        });


        // ---------- JOIN ----------
        join_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (lobby == null) {
                    return;
                }

                int lobbyId = lobby.optInt("id", -1);
                if (lobbyId == -1) {
                    return;
                }

                String title = lobby.optString("Title", pin.optString("PinName", "Chat"));
                Context ctx = getMapView().getContext();

                joinLobbyThenOpenChat(ctx, lobbyId, userId, title);
                close();
            }
        });
    }

    @Override
    public void onClose() {
    }

    /**
     * Adds the user to the lobby (POST /lobbyParticipants), and only opens the
     * chat once the server says "success". The server replies HTTP 200 even on
     * failure, so we have to read the "message" field.
     */
    private void joinLobbyThenOpenChat(final Context ctx, final int lobbyId,
                                       final int userId, final String title) {
        JSONObject body = new JSONObject();
        try {
            body.put("LobbyId", lobbyId);
            body.put("UserId", userId);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.POST,
                ApiConfig.BASE_URL + "/lobbyParticipants",
                body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        if ("success".equals(response.optString("message"))) {
                            Intent goToChat = new Intent(ctx, ChatActivity.class);
                            goToChat.putExtra(ChatActivity.EXTRA_LOBBY_ID, lobbyId);
                            goToChat.putExtra(ChatActivity.EXTRA_USER_ID, userId);
                            goToChat.putExtra(ChatActivity.EXTRA_TITLE, title);
                            ctx.startActivity(goToChat);
                        } else {
                            Toast.makeText(ctx,
                                    "Couldn't join: " + response.optString("reason", "unknown error"),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Join lobby", error.toString());
                        Toast.makeText(ctx, "Join request failed", Toast.LENGTH_SHORT).show();
                    }
                });

        VolleySingleton.getInstance(ctx.getApplicationContext()).addToRequestQueue(req);
    }
}