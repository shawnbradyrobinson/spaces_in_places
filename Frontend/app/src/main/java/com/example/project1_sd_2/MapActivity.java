package com.example.project1_sd_2;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.preference.PreferenceManager;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;

/**
 * Sort of imagining this as the "main hub" after successful login of a user
 *
 *
 * Open to feedback on the details of that later, but for now going to build it out as the place
 * where "CREATE PIN" happens
 *
 */

public class MapActivity extends AppCompatActivity {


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

    private MapView main_map = null;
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
        config.setOsmdroidBasePath(ctx.getCacheDir());
        config.setOsmdroidTileCache(new java.io.File(ctx.getCacheDir(), "osmdroid/tiles_v6"));





        //NOTE: Map Config  always has to go before "setContentView" in osmdroid
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_map);

        //Now initializing the map
        main_map = findViewById(R.id.map_view);

        //main_map.setTileSource(TileSourceFactory.MAPNIK);

        //main_map.setTileSource(CARTO_POSITRON);

        main_map.setTileSource(OPENTOPOMAP);
        main_map.setMultiTouchControls(true);

        IMapController mapController = main_map.getController();

        mapController.setZoom(15.0);
        mapController.setCenter(new GeoPoint(42.0143, -93.64994));

        //force map to refresh
        main_map.invalidate();


        Button add_pin_button = findViewById(R.id.map_act_add_pin_button);
        Button get_pins_button = findViewById(R.id.map_act_get_pins_button);
        Button delete_pin_button = findViewById(R.id.map_act_delete_pin_button);
        Button change_pin_button = findViewById(R.id.map_act_edit_pin_button);



        add_pin_button.setOnClickListener(new View.OnClickListener() {
            AddPinDialogFragment fragment = new AddPinDialogFragment();
            @Override
            public void onClick(View v) {
//                public void onPinSave(String title){
//                    //Get the coords
//
//                    //Create osmdroid marker
//
//                    //add marker to map
//
//                }
                AddPinDialogFragment fragment = new AddPinDialogFragment();
                fragment.show(getSupportFragmentManager(), "AddPinDialogFragment");
            }
        });



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    @Override
    protected void onResume(){
        super.onResume();
        if (main_map != null){
            main_map.onResume();
        }
    }

    @Override
    protected void onPause(){
        super.onPause();
        if(main_map != null){
            main_map.onPause();
        }
    }

}