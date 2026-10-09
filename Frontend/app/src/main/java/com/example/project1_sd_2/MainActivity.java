package com.example.project1_sd_2;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.preference.PreferenceManager;

import org.osmdroid.config.Configuration;

//WelcomePage
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        // -- END OF MAP CACHE STUFF
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Button login_button = findViewById(R.id.login_button);
        Button signup_button = findViewById(R.id.signup_button);

//        Button string_req_button = findViewById(R.id.string_req);
//        Button image_req_button = findViewById(R.id.image_req);
//        Button json_arr_button = findViewById(R.id.json_arr_req);
//        Button json_obj_button = findViewById(R.id.json_obj_req);
         Button admin_button = findViewById(R.id.admin_button);
         Button map_button = findViewById(R.id.map_activity);
         Button notes_button = findViewById(R.id.notes_button);

        Intent goToLogIn = new Intent(MainActivity.this, LogInActivity.class);

        Intent goToSignUp = new Intent(MainActivity.this, SignUpActivity.class);

        Intent goToNotes = new Intent(MainActivity.this, AddNoteActivity.class);


       // Intent stringReq = new Intent(MainActivity.this, StringReqActivity.class);
       // Intent imageReq = new Intent(MainActivity.this, ImageReqActivity.class);
       // Intent jsonarrReq = new Intent(MainActivity.this, JsonArrReqActivity.class);
        //Intent jsonobjReq = new Intent(MainActivity.this, JsonObjReqActivity.class);

        Intent goToAdmin = new Intent(MainActivity.this, AdminActivity.class);

        Intent goToMap = new Intent(MainActivity.this, MapActivity.class);


        login_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(goToLogIn);
            }
        });


        signup_button.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                startActivity(goToSignUp);
            }
        });

        notes_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(goToNotes);
            }
        });

//        string_req_button.setOnClickListener(new View.OnClickListener(){
//            @Override
//            public void onClick(View v){startActivity(stringReq);}
//        });
//
//        image_req_button.setOnClickListener(new View.OnClickListener(){
//            @Override
//            public void onClick(View v){startActivity(imageReq); }
//        });
//
//        json_arr_button.setOnClickListener(new View.OnClickListener(){
//            @Override
//            public void onClick(View v){startActivity(jsonarrReq); }
//        });
//        json_obj_button.setOnClickListener(new View.OnClickListener(){
////            @Override
////            public void onClick(View v){startActivity(jsonobjReq); }
////        });
////
        admin_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(goToAdmin);
            }
        });


        map_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(goToMap);
            }
        });

        //getWindow().setStatusBarColor(Color.TRANSPARENT);

        WindowInsetsControllerCompat insetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());

        insetsController.setAppearanceLightStatusBars(false);

//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
    }
}