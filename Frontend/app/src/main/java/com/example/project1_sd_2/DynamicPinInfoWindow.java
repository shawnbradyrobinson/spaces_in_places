package com.example.project1_sd_2;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.FragmentActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONObject;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.infowindow.InfoWindow;



public class DynamicPinInfoWindow extends InfoWindow{

    private final int userId;
    public DynamicPinInfoWindow(/*int layoutResId, */ MapView mapView, int userId) {
        //Passing in the static pin xml to the constructor
        super(R.layout.dynamic_pin, mapView);
        this.userId = userId;
    }

    @Override
    public void onOpen(Object item){



        //The item passed is the Marker that was clicked
        final Marker marker = (Marker) item;

        //This is how we get the specific content for this specific marker
        //MyMarkerData data = (MyMarkerData) marker.getRelatedObject();

        //Object relatedObject = marker.getRelatedObject();
        final JSONObject pin = (JSONObject) marker.getRelatedObject();
        final int pinId = pin.optInt("id", -1);
        final JSONObject lobby = pin.optJSONObject("Lobby");



        //Java mapping to xml elements
        View m_view = getView();
        TextView dynamic_pin_title_field = m_view.findViewById(R.id.dynamic_pin_title_text);
        TextView dynamic_pin_description_field = m_view.findViewById(R.id.dynamic_pin_description_text);

        ImageView edit_icon = m_view.findViewById(R.id.dynamic_pin_editIcon);
        ImageView delete_icon = m_view.findViewById(R.id.dynamic_pin_deleteIcon);
        Button join_button = m_view.findViewById(R.id.dynamic_pin_join);
        dynamic_pin_title_field.setText(pin.optString("PinName", "pin_fallback"));
        dynamic_pin_description_field.setText((pin.optString("PinDescription", "description_fallback")));


        edit_icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //edit dialog fragment/activity using relatedObject / ID

                //This is needed for the support fragment manager
                Context ctx = getMapView().getContext();

                if (ctx instanceof FragmentActivity && pinId != -1){
                    FragmentActivity activity = (FragmentActivity) ctx;
                    EditPinDialogFragment edit_fragment = EditPinDialogFragment.newInstance(pinId);

                    edit_fragment.show(activity.getSupportFragmentManager(), "EditPinDialogFragment");
                }

                close();
            }
        });


        delete_icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //DELETE OBJ REQUEST
                if (pinId == -1) {
                    return;
                }

                String url = ApiConfig.BASE_URL + "/dynamicPins/" + pinId;
                Context ctx = getMapView().getContext().getApplicationContext();

                StringRequest delete_req = new StringRequest(
                        Request.Method.DELETE,
                        url,
                        response -> {
                            //Remove the marker from map overlay and refresh
                            MapView mapView = getMapView();
                            mapView.getOverlays().remove(marker);
                            mapView.invalidate();
                            close();

                        },
                        error -> Log.e("Volley error on pin delete", error.toString()));

                VolleySingleton.getInstance(ctx).addToRequestQueue(delete_req);
            };

        });

        join_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int lobbyId;
                if(lobby != null){
                    lobbyId = lobby.optInt("id", -1);
                }else{
                    lobbyId = -1;
                }
                if (lobbyId == -1){
                    return;
                }

                Context ctx = getMapView().getContext();
                Intent goToChat = new Intent(ctx, ChatActivity.class);
                goToChat.putExtra(ChatActivity.EXTRA_LOBBY_ID, lobbyId);
                goToChat.putExtra(ChatActivity.EXTRA_USER_ID, userId);
                goToChat.putExtra(ChatActivity.EXTRA_TITLE, lobby.optString("Title", pin.optString("PinName", "Chat")));
                ctx.startActivity(goToChat);
                close();
            }
        });


    }

    @Override
    public void onClose() {

    }
}
