package com.example.project1_sd_2;

import static java.sql.Types.NULL;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.preference.PreferenceManager;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.ITileSource;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Sort of imagining this as the "main hub" after successful login of a user
 *
 *
 * Open to feedback on the details of that later, but for now going to build it out as the place
 * where "CREATE PIN" happens
 *
 */

public class MapActivity extends AppCompatActivity {

    private GeoPoint selectedLocation = null;
    private Marker tempMarker = null;

    private MyLocationNewOverlay myLocationOverlay;

    private final List<Marker> pinMarkers = new ArrayList<>();


    private final ActivityResultLauncher<String[]> locationPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                boolean granted =
                        Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION)) || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                if (granted){
                    enableMyLocation();
                }
            });





    private static final org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase OPENTOPOMAP =
            new XYTileSource(
                    "OpenTopoMap",
                    0, 17,
                    256,
                    ".png",
                    new String[]{
                            "https://a.tile.opentopomap.org/",
                            "https://b.tile.opentopomap.org/",
                            "https://c.tile.opentopomap.org/"
                    },
                    "© OpenStreetMap contributors, SRTM | © OpenTopoMap (CC-BY-SA)"
            );

    private static final org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase CARTO_VOYAGER = new XYTileSource(
            "CartoDB_Voyager",
            0, 19,
            256,
            ".png",
            new String[]{
                    "https://a.basemaps.cartocdn.com/rastertiles/voyager/",
                    "https://b.basemaps.cartocdn.com/rastertiles/voyager/",
                    "https://c.basemaps.cartocdn.com/rastertiles/voyager/", "https://d.basemaps.cartocdn.com/rastertiles/voyager/"


            },
            "© OpenStreetMap contributors, © CARTO"
    );

    private static final org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase OSM_HUMANITARIAN =
            new XYTileSource(
                    "OSM_HOT",
                    0, 19,
                    256,
                    ".png",
                    new String[]{
                            "https://a.tile.openstreetmap.fr/hot/",
                            "https://b.tile.openstreetmap.fr/hot/",
                            "https://c.tile.openstreetmap.fr/hot/"
                    },
                    "© OpenStreetMap contributors, Tiles style by Humanitarian OpenStreetMap Team hosted by OpenStreetMap France"
            );
    private static final ITileSource MAPNIK = TileSourceFactory.MAPNIK;
    private MapView main_map = null;
    private TextView testing_text;
    private String URL_JSON_OBJECT = ApiConfig.BASE_URL + "/pins";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        //MAP CACHE STUFF
        Context ctx = getApplicationContext();
        org.osmdroid.config.IConfigurationProvider config = Configuration.getInstance();

        config.load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));

        String customUA = "SpacesInPlacesApp/1.0 (contact: shawnr@iastate.edu)";
        config.setUserAgentValue(customUA);
        // config.setUserAgentHttpHeader(customUA);


        //Set custom User-Agent
        // config.setUserAgentValue("spacesinplaces_user/1.0 (shawnr@iastate.edu)");

        //Set map cahce path to internal app storage
        //config.setOsmdroidBasePath(ctx.getCacheDir());
        //config.setOsmdroidTileCache(new java.io.File(ctx.getCacheDir(), "osmdroid/tiles_v7"));



//        Configuration.getInstance().setUserAgentValue(getPackageName());

        //NOTE: Map Config  always has to go before "setContentView" in osmdroid
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_map);

        //Now initializing the map
        main_map = findViewById(R.id.map_view);

        //main_map.setTileSource(TileSourceFactory.MAPNIK);

        //main_map.setTileSource(CARTO_POSITRON);


       // main_map.setTileSource(MAPNIK);
       // main_map.setTileSource(CARTO_VOYAGER);

        main_map.setTileSource(OSM_HUMANITARIAN);
        main_map.setMultiTouchControls(true);

        IMapController mapController = main_map.getController();

        mapController.setZoom(19.5);
        mapController.setCenter(new GeoPoint(42.0143, -93.64994));

        //force map to refresh
        main_map.invalidate();

        //MAP RECEIVER STUFF
        MapEventsReceiver mapEventsReceiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                selectedLocation = p;

                if (tempMarker != null){
                    main_map.getOverlays().remove(tempMarker);
                }

                tempMarker = new Marker(main_map);
                tempMarker.setPosition(p);
                tempMarker.setIcon(ContextCompat.getDrawable(MapActivity.this, org.osmdroid.library.R.drawable.marker_default));
                tempMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                tempMarker.setTitle("Selected Location");
                tempMarker.setSnippet(String.format(Locale.US, "%.5f, %.5f", p.getLatitude(), p.getLongitude()));

                main_map.getOverlays().add(tempMarker);
                main_map.invalidate();
                return true;


            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                return false;
            }
        };

        MapEventsOverlay overlay = new MapEventsOverlay(mapEventsReceiver);
        main_map.getOverlays().add(0, overlay);



        //testing_text = findViewById(R.id.create_pin_testing_text);

        Button add_pin_button = findViewById(R.id.map_act_add_pin_button);
        Button filterToggleButton = findViewById(R.id.filter_toggle_button);
        LinearLayout filterOptions = findViewById(R.id.filter_options);

        ImageButton userProfileToggleButton = findViewById(R.id.user_profile_toggle_button);
        LinearLayout profileOptions = findViewById(R.id.map_act_user_profile_options);


        userProfileToggleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(profileOptions.getVisibility() == View.GONE){
                    //Expanding
                    profileOptions.setVisibility(View.VISIBLE);
                    profileOptions.setAlpha(0f);
                    profileOptions.animate().alpha(1f).setDuration(200).start();
                }else{
                    //Collapsing
                    profileOptions.animate().alpha(0f).setDuration(150).withEndAction(() ->{
                        profileOptions.setVisibility(View.GONE);
                    }).start();
                }
            }
        });


        filterToggleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (filterOptions.getVisibility() == View.GONE){
                    //EXPANDING
                    filterOptions.setVisibility(View.VISIBLE);
                    filterOptions.setAlpha(0f);
                    filterOptions.animate().alpha(1f).setDuration(200).start();
                    filterToggleButton.setText("Filters ^");
                }else{
                    //COLLAPSING
                    filterOptions.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                                filterOptions.setVisibility(View.GONE);
                            }).start();
                    filterToggleButton.setText("Filters v");
                }
            }
        });


        //EditText delete_pin_id_field = findViewById(R.id.pin_id_for_delete_field);

       // EditText edit_pin_id_field = findViewById(R.id.pin_id_for_edit_field);

        add_pin_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (selectedLocation == null){
                    selectedLocation = (GeoPoint) main_map.getMapCenter();
                }

                AddPinDialogFragment fragment = AddPinDialogFragment.newInstance(
                        selectedLocation.getLatitude(),
                        selectedLocation.getLongitude()
                );

                fragment.show(getSupportFragmentManager(), "AddPinDialogFragment");
            }
        });

        WindowInsetsControllerCompat insetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());

        insetsController.setAppearanceLightStatusBars(true);

        boolean hasPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (hasPermission){
            enableMyLocation();
        }else{
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }

    }
    @Override
    protected void onResume(){
        super.onResume();
        if (main_map != null){
            main_map.onResume();
        }

        if(myLocationOverlay != null){
            myLocationOverlay.enableMyLocation();
        }

//        if()
    }

    @Override
    protected void onPause(){
        super.onPause();
        if(main_map != null){
            main_map.onPause();
        }

        if(myLocationOverlay != null){
            myLocationOverlay.disableMyLocation();
        }
    }

    private void getPinsObjRequest(){
        JsonArrayRequest getPinsObjReq = new JsonArrayRequest(
                URL_JSON_OBJECT,
                //body empty for GET
                new Response.Listener<JSONArray>(){

                    @Override
                    public void onResponse(JSONArray jsonArray) {
                        Log.d("pin get worked", jsonArray.toString());

                        testing_text.setText(jsonArray.toString());

                    }
                },

                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError volleyError){
                        Log.e("Volley error - pin get", volleyError.toString());

                        testing_text.setText(volleyError.toString());
                    }
                }

        ){};
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(getPinsObjReq);
    }

    private void editPinObjRequest(String pin_id_to_edit, JSONObject patch_body){
        String full_URL = URL_JSON_OBJECT + "/" + pin_id_to_edit;

        Log.d("EDIT PIN URL", full_URL);

        JsonObjectRequest pinEditReq = new JsonObjectRequest(
                Request.Method.PUT,
                full_URL,
                patch_body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
//                        System.out.println("PATCH Success: " + response.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
//                        if (error.networkResponse != null) {
//                            System.out.println("Error Status Code: " + error.networkResponse.statusCode);
//                        }
                    }
                }

        ){};

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(pinEditReq);

    }
    private void deletePinObjRequest(String pin_id_to_delete){
        String full_URL = URL_JSON_OBJECT + "/" + pin_id_to_delete;

        Log.d("DELETE PIN URL", full_URL);
        JsonObjectRequest pinDeleteReq = new JsonObjectRequest(
                Request.Method.DELETE,
                full_URL,
                null,
                new Response.Listener<JSONObject>(){
                    @Override
                    public void onResponse(JSONObject jsonObject){
                        Log.d("Delete success", jsonObject.toString());
                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError volleyError){
                        Log.e("Delete Error", volleyError.toString());
                    }
                }

        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(pinDeleteReq);
    }

    public void addPermMarker(GeoPoint point, String title){
        //Remove temporary marker
        if(tempMarker != null){
            main_map.getOverlays().remove(tempMarker);
            tempMarker = null;
        }

        //Add permanent
        Marker permMarker = new Marker(main_map);
        permMarker.setPosition(point);
        permMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        permMarker.setTitle(title);

        main_map.getOverlays().add(permMarker);
        main_map.invalidate();

        //Reset selection state
        selectedLocation = null ;
    }

    public void onPinSave(String title, double lat, double lng){
        GeoPoint point = new GeoPoint(lat, lng);

        if (tempMarker != null){
            main_map.getOverlays().remove(tempMarker);
            tempMarker = null;
        }

        //Add permanent
        Marker permMarker = new Marker(main_map);
        permMarker.setPosition(point);
        permMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        permMarker.setTitle(title);


        permMarker.setIcon(ContextCompat.getDrawable(this, org.osmdroid.library.R.drawable.marker_default));
        permMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        main_map.getOverlays().add(permMarker);
        main_map.invalidate();

        //Reset selection state
        selectedLocation = (GeoPoint) main_map.getMapCenter() ;

    }

    private void enableMyLocation(){
        if (myLocationOverlay != null){
            return;
        }

        myLocationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), main_map);
        //recursive call to exit
        myLocationOverlay.enableMyLocation();

        myLocationOverlay.runOnFirstFix(() -> runOnUiThread(() -> {
            GeoPoint me = myLocationOverlay.getMyLocation();

            if(me != null){
                main_map.getController().animateTo(me);
                main_map.getController().setZoom(17);
            }
        }));

        main_map.getOverlays().add(myLocationOverlay);
    }

//    private Marker buildPinMarker(GeoPoint point, String title){
//        Marker m = new Marker(main_map);
//        m.setPosition(point);
//        m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
//        m.setTitle(title);
//        m.setIcon(ContextCompat.getDrawable(this, org.osmdroid.library.R.drawable.marker_default));
//    }



}