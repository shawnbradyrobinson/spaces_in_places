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
import com.android.volley.toolbox.StringRequest;

import org.json.JSONObject;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.infowindow.InfoWindow;

public class GamePinInfoWindow extends InfoWindow {

    // ---- JSON key: CHANGE HERE if the backend's spelling differs ----
    private static final String KEY_GAME = "GameSelect";

    private final int userId;

    public GamePinInfoWindow(MapView mapView, int userId) {
        super(R.layout.game_pin, mapView);
        this.userId = userId;
    }

    @Override
    public void onOpen(Object item) {
        final Marker marker = (Marker) item;
        final JSONObject pin = (JSONObject) marker.getRelatedObject();
        final int pinId = pin.optInt("id", -1);

        View m_view = getView();
        TextView titleField = m_view.findViewById(R.id.game_pin_title_text);
        TextView descriptionField = m_view.findViewById(R.id.game_pin_description_text);
        TextView statsField = m_view.findViewById(R.id.game_pin_stats_text);
        ImageView editIcon = m_view.findViewById(R.id.game_pin_editIcon);
        ImageView deleteIcon = m_view.findViewById(R.id.game_pin_deleteIcon);
        Button playButton = m_view.findViewById(R.id.game_pin_join);

        titleField.setText(pin.optString("PinName", "Game"));

        String description = "";
        JSONObject note = pin.optJSONObject("Note");
        if (note != null) {
            description = note.optString("note", "");
        }
        descriptionField.setText(description);

        final GameType game = GameType.fromKey(pin.optString(KEY_GAME, ""));
        final boolean isCreator = creatorIdOf(pin) == userId;

        // ---------- creator vs guesser ----------
        if (isCreator) {
            playButton.setVisibility(View.GONE);
            editIcon.setVisibility(View.VISIBLE);
            deleteIcon.setVisibility(View.VISIBLE);
            statsField.setVisibility(View.VISIBLE);
            refreshStats(pinId, statsField);
        } else {
            statsField.setVisibility(View.GONE);
            editIcon.setVisibility(View.GONE);
            deleteIcon.setVisibility(View.GONE);
            playButton.setVisibility(View.VISIBLE);
            if (game != null) {
                playButton.setText("Play " + game.label);
            }
        }

        // ---------- EDIT ----------
        editIcon.setOnClickListener(new View.OnClickListener() {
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
        deleteIcon.setOnClickListener(new View.OnClickListener() {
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

        // ---------- PLAY (guessers only) ----------
        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pinId == -1 || game == null) {
                    return;
                }
                Context ctx = getMapView().getContext();
                launchGame(ctx, game, pinId, pin.optString("PinName", "Game"));
                close();
            }
        });
    }

    @Override
    public void onClose() {
    }

    /** One place to decide which Activity each game opens. */
    private void launchGame(Context ctx, GameType game, int pinId, String title) {
        Intent intent;
        if (game == GameType.HANGMAN) {
            intent = new Intent(ctx, HangmanActivity.class);
        } else {
            return;     // future games get their own branch
        }
        intent.putExtra(HangmanActivity.EXTRA_PIN_ID, pinId);
        intent.putExtra(HangmanActivity.EXTRA_USER_ID, userId);
        intent.putExtra(HangmanActivity.EXTRA_TITLE, title);
        ctx.startActivity(intent);
    }

    /** The creator is whoever owns the pin's Note. */
    private int creatorIdOf(JSONObject pin) {
        JSONObject note = pin.optJSONObject("Note");
        if (note == null) {
            return -1;
        }
        JSONObject user = note.optJSONObject("user");
        if (user == null) {
            user = note.optJSONObject("User");
        }
        if (user == null) {
            return -1;
        }
        return user.optInt("id", -1);
    }

    private String formatStats(int[] counts) {
        return "Wins: " + counts[0] + "   Losses: " + counts[1] + "   Quits: " + counts[2];
    }

    /** Fetches fresh numbers, since the marker's JSON is only a snapshot from map load. */
    private void refreshStats(int pinId, TextView statsField) {
        if (pinId == -1) {
            return;
        }
        int[] counts = {0, 0, 0};   // wins, loses, rage quits
        statsField.setText(formatStats(counts));
        fetchCount("wins", pinId, 0, counts, statsField);
        fetchCount("loses", pinId, 1, counts, statsField);
        fetchCount("rageQuits", pinId, 2, counts, statsField);
    }

    private void fetchCount(String path, int pinId, final int slot,
                            final int[] counts, final TextView statsField) {
        Context ctx = getMapView().getContext().getApplicationContext();

        StringRequest req = new StringRequest(
                Request.Method.GET,
                ApiConfig.BASE_URL + "/gamePins/" + path + "/" + pinId,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            counts[slot] = Integer.parseInt(response.trim());
                        } catch (NumberFormatException e) {
                            return;
                        }
                        if (isOpen()) {
                            statsField.setText(formatStats(counts));
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Game stats", error.toString());
                    }
                });
        VolleySingleton.getInstance(ctx).addToRequestQueue(req);
    }
}