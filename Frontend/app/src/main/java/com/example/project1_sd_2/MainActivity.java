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

/**
 * WelcomePage, which will eventually hold only the "LOGIN" and "SIGNUP" buttons...
 * also will eventually display a customizable wallpaper for the user
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        // -- END OF MAP CACHE STUFF
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);


        //Java representations of the xml buttons
        Button login_button = findViewById(R.id.login_button);
        Button signup_button = findViewById(R.id.signup_button);

//        //Temporary Buttons to access deeper features that aren't fully implemented in the user experience
//        Button admin_button = findViewById(R.id.admin_button);
//        Button map_button = findViewById(R.id.map_activity);
//        Button notes_button = findViewById(R.id.notes_button);
//        Button websocket_chat = findViewById(R.id.websocket_chat);


        //Intents set up screen to screen navigation
        Intent goToLogIn = new Intent(MainActivity.this, LogInActivity.class);
        Intent goToSignUp = new Intent(MainActivity.this, SignUpActivity.class);
//        Intent goToNotes = new Intent(MainActivity.this, AddNoteActivity.class);
//        Intent goToAdmin = new Intent(MainActivity.this, AdminActivity.class);
//        Intent goToMap = new Intent(MainActivity.this, MapActivity.class);


        //Button Listeners describe what should happen when that button is clicked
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

//        notes_button.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                startActivity(goToNotes);
//            }
//        });
//
//
//        admin_button.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                startActivity(goToAdmin);
//            }
//        });
//
//
//        map_button.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                startActivity(goToMap);
//            }
//        });

        //getWindow().setStatusBarColor(Color.TRANSPARENT);

        //This helps stretch the background wallpaper from edge to edge
        WindowInsetsControllerCompat insetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());

        //This gets the status bar with the battery and stuff at the top to be transparent
        insetsController.setAppearanceLightStatusBars(false);

    }
}