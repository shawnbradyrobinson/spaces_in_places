package com.example.project1_sd_2;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.infowindow.InfoWindow;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RsvpinInfoWindow extends InfoWindow {
    private static final String RSVPIN_URL = ApiConfig.BASE_URL + "/rsvpins";

    private final int userId;

    //State for the guest buttons

    private boolean attending = false;
    private int spotsLeft = -1;

    private TextView spotsView;
    private Button rsvpButton;
    private Button declineButton;

    public RsvpinInfoWindow(MapView map_view, int userId){
        super(R.layout.rsvpin, map_view);rs
        this.userId = userId;

    }

    @Override
    public void onOpen(Object item){
        final Marker marker = (Marker) item;
        final JSONObject pin = (JSONObject) marker.getRelatedObject();
        final int pinId = pin.optInt("id", -1);

        View view = getView();
        TextView titleView = view.findViewById(R.id.rsvp_pin_title_text);
        TextView descriptionView = view.findViewById(R.id.rsvp_pin_description_text);
        spotsView = view.findViewById(R.id.rsvp_pin_spots_text);
        ImageView deleteIcon = view.findViewById(R.id.rsvp_pin_deleteIcon);
        View hostGroup = view.findViewById(R.id.rsvp_pin_host_group);
        View guestGroup = view.findViewById(R.id.rsvp_pin_guest_group);
        Button attendeesButton = view.findViewById(R.id.rsvp_pin_attendees_button);
        rsvpButton = view.findViewById(R.id.rsvp_pin_rsvp_button);
        declineButton = view.findViewById(R.id.rsvp_pin_decline_button);
        Button cancelButton = view.findViewById(R.id.rsvp_pin_cancel_button);

        titleView.setText(pin.optString("PinName", "RSVP"));

        String description = "";
        JSONObject note = pin.optJSONObject("Note");
        if (note != null){
            description = note.optString("note", "");
        }
        descriptionView.setText(description);

        attending = false;
        spotsLeft = -1;

        final boolean isHost = creatorIdOf(pin) == userId;

        if (isHost){
            hostGroup.setVisibility(View.VISIBLE);
            guestGroup.setVisibility(View.GONE);
            deleteIcon.setVisibility(View.VISIBLE);
        }else {
            hostGroup.setVisibility(View.GONE);
            guestGroup.setVisibility(View.VISIBLE);
            deleteIcon.setVisibility(View.GONE);
            updateGuestButtons();
            refreshAttending(pinId);
        }
        refreshSpots(pinId);

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                close();
            }
        });

        attendeesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAttendees(pinId);
            }
        });

        deleteIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(pinId == -1){
                    return;
                }
                send(Request.Method.DELETE, ApiConfig.BASE_URL + "/pins/" + pinId,
                        new Response.Listener<String>(){
                            @Override
                            public void onResponse(String response){
                                MapView map_view = getMapView();
                                map_view.getOverlays().remove(marker);
                                map_view.invalidate();
                                close();
                            }
                        },
                        new Response.ErrorListener(){
                            @Override
                            public void onErrorResponse(VolleyError error){
                                Log.d("RSVPIN DELETE ERROR", error.toString());
                                //toast("Delete failed");
                            }
                        });
            }
        });

        // ---------- GUEST: Decline (= leave the list) ----------
        declineButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (pinId == -1) {
                    return;
                }
                send(Request.Method.DELETE, RSVPIN_URL + "/" + pinId + "/leave/" + userId,
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                attending = false;
                                updateGuestButtons();
                                refreshSpots(pinId);
                               // toast("You've been removed from the list");
                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                               // toast("Couldn't update (HTTP " + statusOf(error) + ")");
                                refreshAttending(pinId);
                            }
                        });
            }
        });

        // ---------- GUEST: RSVP ----------
        rsvpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pinId == -1) {
                    return;
                }
                send(Request.Method.POST, RSVPIN_URL + "/" + pinId + "/join/" + userId,
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                attending = true;
                                updateGuestButtons();
                                refreshSpots(pinId);
                              //  toast("You're on the list");
                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                int status = statusOf(error);
                                if (status == 409) {
                                   // toast("The list is full, or you're already on it");
                                    refreshAttending(pinId);   // re-sync with the server
                                    refreshSpots(pinId);
                                } else if (status == 404) {
                                    //toast("User not found");
                                } else {
                                   // toast("RSVP failed (HTTP " + status + ")");
                                }
                            }
                        });
            }
        });

    }

    @Override
    public void onClose(){}

    private void updateGuestButtons() {
        if (rsvpButton == null || declineButton == null) {
            return;
        }
        rsvpButton.setEnabled(!attending && spotsLeft != 0);
        declineButton.setEnabled(attending);
        if (attending) {
            rsvpButton.setText("You're going");
        } else {
            rsvpButton.setText("RSVP");
        }
    }

    private void refreshSpots(int pinId) {
        if (pinId == -1) {
            return;
        }
        send(Request.Method.GET, RSVPIN_URL + "/" + pinId + "/available",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            spotsLeft = Integer.parseInt(response.trim());
                        } catch (NumberFormatException e) {
                            return;
                        }
                        if (!isOpen()) {
                            return;
                        }
                        if (spotsLeft == 0) {
                            spotsView.setText("Full");
                        } else {
                            spotsView.setText("Spots left: " + spotsLeft);
                        }
                        updateGuestButtons();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("RSVP spots", error.toString());
                    }
                });
    }

    private void refreshAttending(int pinId) {
        if (pinId == -1) {
            return;
        }
        send(Request.Method.GET, RSVPIN_URL + "/" + pinId + "/check/" + userId,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        attending = "true".equalsIgnoreCase(response.trim());
                        if (isOpen()) {
                            updateGuestButtons();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("RSVP check", error.toString());
                    }
                });
    }

    private void showAttendees(int pinId) {
        if (pinId == -1) {
            return;
        }
        Context appCtx = getMapView().getContext().getApplicationContext();

        JsonArrayRequest idsReq = new JsonArrayRequest(
                RSVPIN_URL + "/" + pinId + "/participants",
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray ids) {
                        lookUpNames(ids);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                       Log.d("ERROR-showattendeeds", error.toString());
                        //toast("Couldn't load attendees (HTTP " + statusOf(error) + ")");
                    }
                });
        VolleySingleton.getInstance(appCtx).addToRequestQueue(idsReq);
    }

    private void lookUpNames(final JSONArray ids) {
        if (ids.length() == 0) {
            showNameDialog(new ArrayList<String>());
            return;
        }
        Context appCtx = getMapView().getContext().getApplicationContext();

        JsonArrayRequest usersReq = new JsonArrayRequest(
                ApiConfig.BASE_URL + "/users",
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray users) {
                        Map<Integer, String> namesById = new HashMap<Integer, String>();
                        for (int i = 0; i < users.length(); i++) {
                            JSONObject user = users.optJSONObject(i);
                            if (user != null) {
                                namesById.put(user.optInt("id", -1), user.optString("name", ""));
                            }
                        }

                        List<String> names = new ArrayList<String>();
                        for (int i = 0; i < ids.length(); i++) {
                            int id = ids.optInt(i, -1);
                            String name = namesById.get(id);
                            if (name == null || name.isEmpty()) {
                                name = "User #" + id;
                            }
                            names.add(name);
                        }
                        Collections.sort(names);
                        showNameDialog(names);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.d("ERRORLOOKUP", error.toString());

                        //toast("Couldn't load names (HTTP " + statusOf(error) + ")");
                    }
                });
        VolleySingleton.getInstance(appCtx).addToRequestQueue(usersReq);
    }

    private void showNameDialog(List<String> names) {
        Context ctx = getMapView().getContext();      // the MapActivity
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(ctx)
                .setTitle("Attendees (" + names.size() + ")");
        if (names.isEmpty()) {
            builder.setMessage("Nobody has RSVP'd yet.");
        } else {
            builder.setItems(names.toArray(new String[0]), null);
        }
        builder.setPositiveButton("Close", null).show();
    }

    private int creatorIdOf(JSONObject pin) {
        JSONObject note = pin.optJSONObject("Note");
        if (note != null) {
            JSONObject noteUser = firstObject(note, "user", "User");
            if (noteUser != null) {
                return noteUser.optInt("id", -1);
            }
        }
        JSONObject pinUser = firstObject(pin, "user", "User");
        if (pinUser != null) {
            return pinUser.optInt("id", -1);
        }
        return -1;
    }

    private JSONObject firstObject(JSONObject parent, String keyA, String keyB) {
        JSONObject found = parent.optJSONObject(keyA);
        if (found == null) {
            found = parent.optJSONObject(keyB);
        }
        return found;
    }

    private int statusOf(VolleyError error) {
        if (error.networkResponse != null) {
            return error.networkResponse.statusCode;
        }
        return -1;
    }

    /** One StringRequest builder for all the plain GET/POST/DELETE calls. */
    private void send(int method, String url, Response.Listener<String> ok,
                      Response.ErrorListener failed) {
        final boolean needsEmptyBody = (method == Request.Method.POST);
        StringRequest req = new StringRequest(method, url, ok, failed) {
            @Override
            public byte[] getBody() {
                if (needsEmptyBody) {
                    return new byte[0];     // some HTTP stacks refuse a POST with no body
                }
                return null;
            }
        };
        Context appCtx = getMapView().getContext().getApplicationContext();
        VolleySingleton.getInstance(appCtx).addToRequestQueue(req);
    }
}
