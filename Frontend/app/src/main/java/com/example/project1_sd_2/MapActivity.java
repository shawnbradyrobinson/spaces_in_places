package com.example.project1_sd_2;


import static android.view.View.VISIBLE;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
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
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The "main hub" after successful login of a user
 * Holds the logic for GET and POST of pins, as well as filtering and all of that
 * Also handles navigation to bascially every other aspect of the system including...
 * User views
 * Admin Views
 * [Developer Views -- once that's implemented lol]
 * Notifications and Saved Pins
 * And so on...
 *
 */

public class MapActivity extends AppCompatActivity implements AddPinDialogFragment.OnPinSaveListener{

    //selectedLocation is the "GeoPoint" you've done a single-tap on, on the map
    private GeoPoint selectedLocation = null;
    //tempMarker shows on the screen where a pin will be dropped, before it's offically POSTed.
    private Marker tempMarker = null;

    //This Overlay is necessary for persisting pins ON TOP OF the map view.
    private MyLocationNewOverlay myLocationOverlay;

    //Where all of the GET pins are stored.
    private final List<Marker> pinMarkers = new ArrayList<>();


    //Dynamic pins have a different marker than static pins
    private Drawable dynamicPinIcon;


    private Drawable gamePinIcon;

    private Drawable rsvPinIcon;

    private Drawable pollPinIcon;


    /**
     * Fields that hold values related to the "create pin" animation and sub menus
     *
     */
    private boolean button_submenu_open = false;

    private final boolean[] filterVisible = {true, true, true, true, true};

    private static final float SUBMENU_RADIUS_DP = 90f;

    private static final float STATIC_ANGLE_DEG = 80f;
    private static final float DYNAMIC_ANGLE_DEG = 115f;

    private static final float GAME_ANGLE_DEG = 150f;

    private static final float POLL_ANGLE_DEG = 185f;

    private static final float RSVPIN_ANGLE_DEG = 215f;

    Button add_pin_button;
    Button static_pin_subbutton;
    Button dynamic_pin_subbutton;

    Button game_pin_subbutton;

    Button poll_pin_subbutton;

    Button rsvpin_subbutton;

    Button filterToggleButton;
    LinearLayout filterOptions;

    ImageButton userProfileToggleButton;
    LinearLayout profileOptions;
    Button logout_button;
    TextView userProfileUsername;
    Button tasks_button;



    /**
     * We ask the user if its okay we use their location upon first opening the app
     *
     *
     */
    private final ActivityResultLauncher<String[]> locationPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                boolean granted =
                        Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION)) || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                if (granted){
                    enableMyLocation();
                }
            });


    /**
     * One map style from Open Street Maps (OSM)...leaving this commented-out but in the code
     * for future test/debug purposes, but this is topographical and not what we want long term
     */
//    private static final org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase OPENTOPOMAP =
//            new XYTileSource(
//                    "OpenTopoMap",
//                    0, 17,
//                    256,
//                    ".png",
//                    new String[]{
//                            "https://a.tile.opentopomap.org/",
//                            "https://b.tile.opentopomap.org/",
//                            "https://c.tile.opentopomap.org/"
//                    },
//                    "© OpenStreetMap contributors, SRTM | © OpenTopoMap (CC-BY-SA)"
//            );

    /**
     * Another map tile source, which I'm leaving here for now just for debug purposes
     *
     *
     */
//    private static final org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase CARTO_VOYAGER = new XYTileSource(
//            "CartoDB_Voyager",
//            0, 19,
//            256,
//            ".png",
//            new String[]{
//                    "https://a.basemaps.cartocdn.com/rastertiles/voyager/",
//                    "https://b.basemaps.cartocdn.com/rastertiles/voyager/",
//                    "https://c.basemaps.cartocdn.com/rastertiles/voyager/", "https://d.basemaps.cartocdn.com/rastertiles/voyager/"
//
//
//            },
//            "© OpenStreetMap contributors, © CARTO"
//    );


    /**
     * Our current map tileset comes from here. osmdroid is like a handler for the tiles, and
     * Humanitarian is like an API that provides the resource for us, for free since we're students!
     */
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
    private MapView main_map = null;
    private String URL_JSON_OBJECT = ApiConfig.BASE_URL + "/pins";

    private int currentUserId = -5;


    /**
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        //MAP CACHE STUFF
        Context ctx = getApplicationContext();
        org.osmdroid.config.IConfigurationProvider config = Configuration.getInstance();

        config.load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));

        String customUA = "SpacesInPlacesApp/1.0 (contact: shawnr@iastate.edu)";
        config.setUserAgentValue(customUA);


        //NOTE: Map Config  always has to go before "setContentView" in osmdroid
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_map);

        //building the dynamic pic icon
        dynamicPinIcon = buildScaledIcon(R.drawable.exclamation_2, 16);
        gamePinIcon = buildScaledIcon(R.drawable.game_pin_marker, 16);
        rsvPinIcon = buildScaledIcon(R.drawable.clipboard, 16);
        pollPinIcon = buildScaledIcon(R.drawable.growth, 16);


        //Now initializing the map
        main_map = findViewById(R.id.map_view);


        main_map.setTileSource(OSM_HUMANITARIAN);
        main_map.setMultiTouchControls(true);


        //This is like a controller in the truest sense of the word...to do stuff to the map, you use this
        IMapController mapController = main_map.getController();

        mapController.setZoom(19.5);
        mapController.setCenter(new GeoPoint(42.0143, -93.64994));

        //force map to refresh
        main_map.invalidate();

        //MAP RECEIVER STUFF
        MapEventsReceiver mapEventsReceiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {

                /**
                 * When you tap on some random part of the map, the info window you were looking at should close
                 */
                DynamicPinInfoWindow.closeAllInfoWindowsOn(main_map);
                StaticPinInfoWindow.closeAllInfoWindowsOn(main_map);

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


            //We currently don't do anything with a "long press" by the user
            @Override
            public boolean longPressHelper(GeoPoint p) {
                return false;
            }
        };

        MapEventsOverlay overlay = new MapEventsOverlay(mapEventsReceiver);
        main_map.getOverlays().add(0, overlay);


        //USER BUNDLE FROM LOGIN ACTIVITY
        Bundle bundleFromLogin = getIntent().getExtras();
        String username = "empty bundle?";
        int user_id;
        //it says to always check if the bundle exists first so the app doesn't crash lol
        if (bundleFromLogin != null){
            username = bundleFromLogin.getString("user_name");
            user_id = bundleFromLogin.getInt("user_id");

        } else {
            user_id = -5;
        }

        currentUserId = user_id;

        //Only admins get the ADMIN button; the login screen passes the type along as "user_type"
        final boolean isAdmin = bundleFromLogin != null
                && isAdminType(bundleFromLogin.getString("user_type"));


        //XML layout stuff
        add_pin_button = findViewById(R.id.map_act_add_pin_button);
        static_pin_subbutton = findViewById(R.id.map_act_static_pin_sub_button);
        dynamic_pin_subbutton = findViewById(R.id.map_act_dynamic_pin_sub_button);
        game_pin_subbutton = findViewById(R.id.map_act_game_pin_sub_button);
        poll_pin_subbutton = findViewById(R.id.map_act_poll_pin_sub_button);
        rsvpin_subbutton = findViewById(R.id.map_act_rsvpin_sub_button);
        //

        //Filtering both static and dynamic by base filters
        CheckBox[] filterBoxes = {
                findViewById(R.id.filter_checkbox_sports),
                findViewById(R.id.filter_checkbox_school),
                findViewById(R.id.filter_checkbox_hobbies),
                findViewById(R.id.filter_checkbox_social),
                findViewById(R.id.filter_checkbox_games)
        };

        for (int i = 0; i < filterBoxes.length; i++){
            final int filterId = i;
            filterBoxes[i].setChecked(filterVisible[i]);
            filterBoxes[i].setOnCheckedChangeListener((box, isChecked) -> {
                filterVisible[filterId] = isChecked;
                applyFilters();
            });

        }


        filterToggleButton = findViewById(R.id.filter_toggle_button);
        filterOptions = findViewById(R.id.filter_options);

        userProfileToggleButton = findViewById(R.id.user_profile_toggle_button);
        profileOptions = findViewById(R.id.map_act_user_profile_options);
        logout_button = findViewById(R.id.map_act_logout_button);
        userProfileUsername = findViewById(R.id.map_act_user_profile_username);
        tasks_button = findViewById(R.id.map_act_mod_tasks_button);

        Button photos_button = findViewById(R.id.map_act_my_photos_button);
        Button admin_button = findViewById(R.id.map_act_admin_button);

        if (isAdmin){
            admin_button.setVisibility(VISIBLE);
            admin_button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent goToAdmin = new Intent(MapActivity.this, AdminActivity.class);
                    if (bundleFromLogin != null){
                        goToAdmin.putExtras(bundleFromLogin);
                    }
                    startActivity(goToAdmin);
                }
            });
        }


        userProfileUsername.setText(username);

        Intent goToWelcomePage = new Intent(MapActivity.this, MainActivity.class);


        photos_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MapActivity.this, PhotoLibraryActivity.class);
                intent.putExtra(PhotoLibraryActivity.EXTRA_USER_ID, user_id);
                startActivity(intent);
            }
        });


        logout_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // in the future, we'll need to add wiping out user session stuff here


                startActivity(goToWelcomePage);
            }
        });

        checkForModStatus(user_id);


        userProfileToggleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(profileOptions.getVisibility() == View.GONE){
                    //Expanding
                    profileOptions.setVisibility(VISIBLE);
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
                    filterOptions.setVisibility(VISIBLE);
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

        add_pin_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(button_submenu_open == true){
                    closeButtonSubmenu();
                }else{
                    openButtonSubmenu();
                }
            }
        });


        static_pin_subbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                GeoPoint local_location_variable;

                if (selectedLocation == null){
                    local_location_variable = (GeoPoint) main_map.getMapCenter();
                }else{
                    local_location_variable = selectedLocation;
                }

                AddPinDialogFragment fragment = AddPinDialogFragment.newInstance(
                        local_location_variable.getLatitude(),
                        local_location_variable.getLongitude(),
                        user_id);

                fragment.show(getSupportFragmentManager(), "AddPinDialogFragment");
            }


        });

        dynamic_pin_subbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                GeoPoint local_location_variable;
                if (selectedLocation == null){
                    local_location_variable = (GeoPoint) main_map.getMapCenter();
                }else{
                    local_location_variable = selectedLocation;
                }

                CreateDynamicPinDialogFragment fragment = CreateDynamicPinDialogFragment.newInstance(local_location_variable.getLatitude(), local_location_variable.getLongitude(), user_id);
                Log.d("STATIC_PIN_REQ", "MapActivity user_id=" + user_id);
                fragment.show(getSupportFragmentManager(), "CreateDynamicPinDialogFragment");
            }
        });


        game_pin_subbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                GeoPoint local_location_variable;
                if(selectedLocation == null){
                    local_location_variable = (GeoPoint) main_map.getMapCenter();
                }else{
                    local_location_variable = selectedLocation;
                }

                CreateGamePinDialogFragment fragment = CreateGamePinDialogFragment.newInstance(local_location_variable.getLatitude(), local_location_variable.getLongitude(), user_id);

                fragment.show(getSupportFragmentManager(), "CreateGamePinDialogFragment");
            }
        });

        rsvpin_subbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                GeoPoint local_location_variable;
                if(selectedLocation == null){
                    local_location_variable = (GeoPoint) main_map.getMapCenter();
                }else{
                    local_location_variable = selectedLocation;
                }

                CreateRsvpinDialogFragment fragment = CreateRsvpinDialogFragment.newInstance(local_location_variable.getLatitude(), local_location_variable.getLongitude(), user_id);

                fragment.show(getSupportFragmentManager(), "CreateRsvpinDialogFragment");
            }
        });

        poll_pin_subbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                GeoPoint local_location_variable;
                if(selectedLocation == null){
                    local_location_variable = (GeoPoint) main_map.getMapCenter();
                }else{
                    local_location_variable = selectedLocation;
                }

                CreatePollPinDialogFragment fragment = CreatePollPinDialogFragment.newInstance(local_location_variable.getLatitude(), local_location_variable.getLongitude(), user_id);
                fragment.show(getSupportFragmentManager(), "CreatePollPinDialogFragment");
                closeButtonSubmenu();
            }
        });

        //Just like in MainActivity, these two lines have the top bar be transparent, and have the map view go end-to-end
        WindowInsetsControllerCompat insetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(true);


        //This is location permission stuff
        boolean hasPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (hasPermission){
            enableMyLocation();
        }else{
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }

        //loadPins();

        //After a pin is edited (rename / extend), reload the pins so the markers carry the new data
        getSupportFragmentManager().setFragmentResultListener(
                EditPinDialogFragment.RESULT_KEY, this,
                (requestKey, bundle) -> loadPins());

    }

    /**
     * have the map show back up if you resume the activity, bring it back to the correct location
     */
    @Override
    protected void onResume(){
        super.onResume();
        if (main_map != null){
            main_map.onResume();
        }

        if(myLocationOverlay != null){
            myLocationOverlay.enableMyLocation();
        }

        loadPins();

    }

    /**
     * disable location when the activity is paused, don't load map in the background
     */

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


    /**
     *
     *  When the pin is being saved, remove the temporary marker stuff, and refresh the pins on screen
     *
     * @param title - title of the pin being created
     * @param lat - passed in latitude where its being dropped
     * @param lng - passed in longitude where its being dropped
     */
    @Override
    public void onPinSave(String title, double lat, double lng){
        GeoPoint point = new GeoPoint(lat, lng);

        if (tempMarker != null){
            main_map.getOverlays().remove(tempMarker);
            tempMarker = null;
        }

        selectedLocation = null;
        loadPins();

    }

    /**
     * Location permission stuff, I will provide the documentation links if you want to dive deeper
     * before Demo 3
     *
     */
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

    /**
     *  Marker is a built in utility with a default look -- maybe we want to change or adapt eventually?
     * @param point
     * @param title
     * @return
     */

    private Marker buildPinMarker(GeoPoint point, String title,  JSONObject pinJsonObject) {
        Marker m = new Marker(main_map);
        m.setPosition(point);
        m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        m.setTitle(title);
        //m.setSubDescription("hello world");

        if(isPollPin(pinJsonObject)){
            m.setIcon(pollPinIcon);
            m.setInfoWindow(new PollPinInfoWindow(main_map, currentUserId));
        }else if(isRsvpin(pinJsonObject)){
            m.setIcon(rsvPinIcon);
            m.setInfoWindow(new RsvpinInfoWindow(main_map, currentUserId));
        } else if(isGamePin(pinJsonObject)){
            m.setIcon(gamePinIcon);
            m.setInfoWindow( new GamePinInfoWindow(main_map, currentUserId));
        }else if(isDynamicPin(pinJsonObject)){
            m.setIcon(dynamicPinIcon);
            m.setInfoWindow(new DynamicPinInfoWindow(main_map, currentUserId));
        }else{
            m.setIcon(ContextCompat.getDrawable(this, org.osmdroid.library.R.drawable.marker_default));
            m.setInfoWindow( new StaticPinInfoWindow(main_map));
        }



        //adding our custom pop up window stuff (edit button, delete button)
        // m.setInfoWindow(new StaticPinInfoWindow(main_map));
        int pin_id = pinJsonObject.optInt("id", -1);
        int filter_id = pinJsonObject.optInt("FilterId", 5000);
        //m.setRelatedObject(pin_id);

        //Note to self...if we want the whole JSON object
        m.setRelatedObject(pinJsonObject);
        m.setEnabled(isPinVisible(pinJsonObject));
        return m;

    }

    /**
     * GET operation that both retrieves all current pins and displays them on the map overlay
     */
    private void loadPins(){
        JsonArrayRequest req = new JsonArrayRequest(
                URL_JSON_OBJECT,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray jsonArray) {
                        //Remove old poin markers before redrawing
                        main_map.getOverlays().removeAll(pinMarkers);
                        pinMarkers.clear();
                        // The response can arrive after the user has left this screen;
                        // the map is torn down by then, so drawing pins would crash.
                        if (isFinishing() || isDestroyed() || main_map == null) {
                            return;
                        }

                        //Remove old poin markers before redrawing
                        main_map.getOverlays().removeAll(pinMarkers);


                        for(int i = 0; i <jsonArray.length(); i++){
                            JSONObject pin = jsonArray.optJSONObject(i);

                            if (pin == null){
                                continue;
                            }

                            double lat = pin.optDouble("Pin_Lat", Double.NaN);

                            double lng = pin.optDouble("Pin_Long", Double.NaN);

                            if(Double.isNaN(lat) || Double.isNaN(lng)){
                                continue;
                            }

                            Marker m = buildPinMarker(
                                    new GeoPoint(lat, lng),
                                    pin.optString("PinName", "Pin"),
                                    //pin.optInt("FilterId", 1000),
                                    pin);
                            pinMarkers.add(m);
                            main_map.getOverlays().add(m);
                        }
                        main_map.invalidate();
                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.e("Volley error - pin get", volleyError.toString());
                    }
                }

        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);
    }

    /**
     * Button Submenu animation functions
     *
     *
     */
    private void openButtonSubmenu(){
        button_submenu_open = true;
        buttonsExpanding(static_pin_subbutton, STATIC_ANGLE_DEG);
        buttonsExpanding(dynamic_pin_subbutton, DYNAMIC_ANGLE_DEG);
        buttonsExpanding(game_pin_subbutton, GAME_ANGLE_DEG);
        buttonsExpanding(rsvpin_subbutton, RSVPIN_ANGLE_DEG);
        buttonsExpanding(poll_pin_subbutton, POLL_ANGLE_DEG);
        add_pin_button.animate().rotation(45f).setDuration(200).start();
    }

    private void closeButtonSubmenu(){
        if(button_submenu_open == false){
            return;
        }else{
            button_submenu_open = false;
            buttonsContracting(static_pin_subbutton);
            buttonsContracting(dynamic_pin_subbutton);
            buttonsContracting(game_pin_subbutton);
            buttonsContracting(poll_pin_subbutton);
            buttonsContracting(rsvpin_subbutton);
            add_pin_button.animate().rotation(0f).setDuration(200).start();
        }
    }

    private void buttonsExpanding(Button button, float angle){
        float radius = SUBMENU_RADIUS_DP * getResources().getDisplayMetrics().density;
        //According to Claude: "Math angles run counter-clockwise with y up; screen y is down, so negate your sine"
        float dx = (float) (radius * Math.cos(Math.toRadians(angle)));
        float dy = (float) (-radius * Math.sin(Math.toRadians(angle)));

        button.setVisibility(VISIBLE);
        button.setAlpha(0f);
        button.setScaleX(0.6f);
        button.setScaleY(0.6f);
        //wow this line is complicated and I hope it works as described in the tutorial
        button.animate().translationX(dx).translationY(dy).alpha(1f).scaleX(1f).scaleY(1f).setDuration(220).setInterpolator(new OvershootInterpolator()).start();

    }

    private void buttonsContracting(Button button){
        button.animate().translationX(0f).translationY(0f).alpha(0f).scaleX(0.6f).scaleY(0.6f).setDuration(150).setInterpolator(null).withEndAction(() -> button.setVisibility(View.GONE)).start();
    }


    /**
     * Loads a drawable resource and scales it to the given width in dp, keeping aspect ratio.
     * Falls back to the unscaled drawable if the resource isn't a bitmap.
     */
    private Drawable buildScaledIcon(int resId, int widthDp) {
        Drawable raw = ContextCompat.getDrawable(this, resId);
        if (!(raw instanceof BitmapDrawable)) {
            return raw;
        }
        Bitmap bmp = ((BitmapDrawable) raw).getBitmap();

        int widthPx = (int) (widthDp * getResources().getDisplayMetrics().density);
        int heightPx = widthPx * bmp.getHeight() / bmp.getWidth();

        Bitmap scaled = Bitmap.createScaledBitmap(bmp, widthPx, heightPx, true);
        return new BitmapDrawable(getResources(), scaled);
    }

    /**
     * The backend's userType for admins. The value seen so far for a regular user is "U",
     * so "A" is likely too; confirm what the server actually sends for an admin.
     */
    private boolean isAdminType(String userType){
        return userType != null
                && (userType.equalsIgnoreCase("ADMIN") || userType.equalsIgnoreCase("A"));
    }

    private boolean isDynamicPin(JSONObject pin){
        return pin.optJSONObject("Lobby") != null;
    }

    private boolean isPollPin(JSONObject pin){return pin.has(PollResults.KEY_QUESTION);}
    private boolean isRsvpin(JSONObject pin){
        return pin.has("maxParticipants");
    }

    private boolean isPinVisible(JSONObject pin){
        int filterId = pin.optInt("FilterId", -1);
        if (filterId < 0 || filterId >= filterVisible.length){
            return true;
        }
        return filterVisible[filterId];
    }

    private void applyFilters(){
        for (Marker marker : pinMarkers){
            Object related = marker.getRelatedObject();
            if ((related instanceof JSONObject) == false){
                continue;
            }
            boolean visible = isPinVisible((JSONObject) related);

            if(visible == false){
                marker.closeInfoWindow();
            }

            marker.setEnabled(visible);
        }
        main_map.invalidate();
    }

    private boolean isGamePin(JSONObject pin){
        return pin.has("GameSelect") && !pin.isNull("GameSelect");
    }


    //TEMPRORARY
    private void addSamplePollMarker() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", 9999);
        json.put("PinName", "Where should we eat?");
        json.put(PollResults.KEY_QUESTION, "Where should we eat?");
        JSONObject user = new JSONObject().put("id", 1);          // not you -> voter view
        json.put("Note", new JSONObject().put("note", "").put("user", user));

        Marker marker = new Marker(main_map);
        marker.setPosition(new GeoPoint(42.0285, -93.6455));      // somewhere on your map
        marker.setRelatedObject(json);
        marker.setInfoWindow(new PollPinInfoWindow(main_map, currentUserId));
        main_map.getOverlays().add(marker);
        main_map.invalidate();
    }
    /**
     * Checks if the user passed in to this activity is a mod
     * @param userId the id of the current user
     * @return true if the backend determines it is a mod, false if not
     */
    private void checkForModStatus(int userId){
        String url = ApiConfig.BASE_URL + "/moderator/userId/" + userId + "/modCheck";
        //final boolean[] modFound = {false};

        Bundle bundle = getIntent().getExtras();
        Bundle b = new Bundle();
        b.putAll(bundle);
        //show the tasks button
        Runnable showTasksButton = () -> {
            tasks_button.setVisibility(VISIBLE);
            tasks_button.setOnClickListener(new View.OnClickListener() {
                /**
                 * activate the mod tasks button
                 *
                 * @param view tasks_button
                 */
                @Override
                public void onClick(View view) {
                    Intent goToMod = new Intent(MapActivity.this, ModeratorMenuActivity.class);
                    b.putAll(getIntent().getExtras());
                    goToMod.putExtras(b);
                    MapActivity.this.startActivity(goToMod);
                }
            });
        };

        JsonObjectRequest checkIfModRequest = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        //modFound[0] = true;
                        try {
                            b.putInt("modId", jsonObject.getInt("id"));
                            b.putInt("filterId", jsonObject.getInt("FilterId"));
                        } catch (JSONException e) {
                            Log.d("Mod Check JSONException when trying to load tasks button", e.toString());
                        }
                        showTasksButton.run();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.d("Mod Check Failed", volleyError.toString());
                    }
                }
        ){};
        //calls ModeratorController.checkIfMod(userId)
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(checkIfModRequest);
        //if this method always returns false, it may be because it
        // returned before the response was received (i.e. the request queue hadn't gotten to it)
        //return modFound[0];
    }



}