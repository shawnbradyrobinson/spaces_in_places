package com.example.project1_sd_2;

import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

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
    }

    @Override
    public void onClose() {

    }
}
