package com.example.project1_sd_2;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.FragmentActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONObject;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.infowindow.InfoWindow;
import org.osmdroid.views.overlay.infowindow.MarkerInfoWindow;

import java.util.Optional;

public class StaticPinInfoWindow extends InfoWindow {
    
    public StaticPinInfoWindow(/*int layoutResId, */ MapView mapView) {
        //Passing in the static pin xml to the constructor
        super(R.layout.static_pin, mapView);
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

        //Java mapping to xml elements
        View m_view = getView();
        TextView static_pin_title_field = m_view.findViewById(R.id.static_pin_title_text);
        TextView static_pin_description_field = m_view.findViewById(R.id.static_pin_description_text);
        TextView static_pin_subfilter_field = m_view.findViewById(R.id.static_pin_subfilter);
        ImageView edit_icon = m_view.findViewById(R.id.static_pin_editIcon);
        ImageView delete_icon = m_view.findViewById(R.id.static_pin_deleteIcon);

        static_pin_title_field.setText(pin.optString("PinName", "pin_fallback"));
        static_pin_description_field.setText((pin.optString("PinDescription", "does this change?")));
        static_pin_subfilter_field.setText((pin.optString("subFilterId", "#fallback")));

        JSONObject note = pin.optJSONObject("Note");
        String description = (note != null) ? note.optString("note", "") : "";
        static_pin_description_field.setText(description.isEmpty() ? "No description" : description);

// Base filter name comes from the FilterId; the subfilter name needs a lookup
        final String baseName = baseFilterName(pin.optInt("FilterId", -1));
        static_pin_subfilter_field.setText(baseName);

        final int subFilterId = pin.optInt("subFilterId", -1);
        if (subFilterId != -1) {
            String url = ApiConfig.BASE_URL + "/subFilter/all";
            JsonArrayRequest req = new JsonArrayRequest(url,
                    response -> {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject sub = response.optJSONObject(i);
                            if (sub != null && sub.optInt("id", -1) == subFilterId) {
                                static_pin_subfilter_field.setText(baseName + " > " + sub.optString("name", ""));
                                break;
                            }
                        }
                    },
                    error -> Log.e("StaticPin", "subfilter lookup failed: " + error));
            VolleySingleton.getInstance(getMapView().getContext().getApplicationContext())
                    .addToRequestQueue(req);
        }




        edit_icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //edit dialog fragment/activity using relatedObject / ID

                //This is needed for the support fragment manager
                Context ctx = getMapView().getContext();

                if (ctx instanceof FragmentActivity && pinId != -1){
                    FragmentActivity activity = (FragmentActivity) ctx;
                    EditPinDialogFragment edit_fragment = EditPinDialogFragment.newInstance(
                            pinId, pin.optString("PinName", ""), true);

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

                String url = ApiConfig.BASE_URL + "/pins/" + pinId;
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


    }

    @Override
    public void onClose() {

    }

    private String baseFilterName(int filterId) {
        switch (filterId) {
            case 1: return "Sports";
            case 2: return "School";
            case 3: return "Hobbies";
            case 4: return "Social";
            default: return "";
        }
    }
}
