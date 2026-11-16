package com.example.project1_sd_2;

import android.content.Context;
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
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.infowindow.InfoWindow;

public class GamePinInfoWindow extends InfoWindow {
    private final int userId;

    public GamePinInfoWindow(MapView mapView, int userId){
        super(R.layout.game_pin, mapView);
        this.userId = userId;
    }



    @Override
    public void onOpen(Object item) {
        final Marker marker = (Marker) item;
        final JSONObject pin = (JSONObject) marker.getRelatedObject();

        final int pinId = pin.optInt("id", -1);

        final JSONObject lobby = pin.optJSONObject("Lobby"); // do we still need this?
        // Java mapping to xml elements
        View m_view = getView();
        TextView game_pin_title_field = m_view.findViewById(R.id.game_pin_title_text);
        TextView game_pin_description_field = m_view.findViewById(R.id.game_pin_description_text);
        ImageView game_edit_icon = m_view.findViewById(R.id.game_pin_editIcon);
        ImageView game_delete_icon = m_view.findViewById(R.id.game_pin_deleteIcon);
        Button game_join_button = m_view.findViewById(R.id.game_pin_join);

        String description = "";
        JSONObject note = pin.optJSONObject("Note");
        if (note != null){
            description = note.optString("note", "");
        }
        game_pin_description_field.setText(description);

        // ---------- EDIT ----------
        game_edit_icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Context ctx = getMapView().getContext();

                if (ctx instanceof FragmentActivity && pinId != -1) {
                    FragmentActivity activity = (FragmentActivity) ctx;
                    EditPinDialogFragment edit_fragment = EditPinDialogFragment.newInstance(pinId);
                    edit_fragment.show(activity.getSupportFragmentManager(), "EditPinDialogFragment");
                }

                close();
            }
        });


        // ---------- DELETE ----------
        game_delete_icon.setOnClickListener(new View.OnClickListener() {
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
        game_join_button.setOnClickListener(new View.OnClickListener() {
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

                joinLobbyThenOpenGame(ctx, lobbyId, userId, title);
                close();
            }
        });





    }

    @Override
    public void onClose() {

    }


    private void joinLobbyThenOpenGame(final Context ct, final int lobbyId, final int userId, final String title){
        JSONObject body = new JSONObject();
        try {
            body.put("LobbyId", lobbyId);
            body.put("UserId", userId);
        } catch (JSONException e){
            e.printStackTrace();
            return;
        }
        /**
         *
         * NEED MORE STUFF HERE ONCE WE FIGURE OUT THE GAME SOCKET
         *
         */

    }




}
