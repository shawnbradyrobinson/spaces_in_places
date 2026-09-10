package com.example.pet_cy;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LifeActivity extends AppCompatActivity {

    //https://developer.android.com/reference/android/os/Looper
    //https://medium.com/@swechhaprakash/understanding-handlerthreads-on-android-b7b842ab5cc4#:~:text=According%20to%20Android%20Developers%20documentation%2D%20Handy%20class,queue.%20This%20queue%20is%20called%20the%20MessageQueue.
    // https://developer.android.com/reference/android/os/Handler

    //https://developer.android.com/reference/java/lang/Runnable

    private HandlerThread lifeLoopThread;
    private Handler backgroundHandler;
    private Handler mainHandler;
    private boolean isRunning = false;

    private final long INTERVAL_MS = 16;


    private int cy_state = 0;
    private int cy_health = 25;
    private int cy_hunger = 0;
    private int cy_fun = 10;
    private int cy_hygiene = 10;
    private int cy_level = 0;

    private ImageView cy_image;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_life);

        TextView displayedName = findViewById(R.id.custom_name_sent);

        Intent calling_intent = getIntent();
        cy_image = findViewById(R.id.cy_image);
        String cy_custom_name = calling_intent.getStringExtra("cy_name");
        Log.d("extra", cy_custom_name);

        displayedName.setText(cy_custom_name);

        //HANDLER STUFF
        mainHandler = new Handler(Looper.getMainLooper());

        //Note to self --> can't put conditional logic stuff OTHER THAN LISTENERS here, because onCreate() only gets ran once...

        Button play_button = findViewById(R.id.play_button);
        Button feed_button = findViewById(R.id.feed_button);

        Intent backToStart = new Intent(LifeActivity.this, MainActivity.class);
        Log.d("testing", "testing");

        //FEED BUTTON LISTENER
        feed_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cy_level += 1;
                String cy_level_string = String.valueOf(cy_level);
                Log.d("cy_level", cy_level_string);
                checkForCyImageUpdate();

            }
        });


        //PLAY BUTTON LISTENER
        play_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(backToStart);
            }
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

    }

    private void startLifeLoop() {
        if (isRunning) {
            return;
        }
        isRunning = true;

        lifeLoopThread = new HandlerThread("LifeLoopThread");
        lifeLoopThread.start();

        backgroundHandler = new Handler(lifeLoopThread.getLooper());
        backgroundHandler.post(lifeLoopRunnable);
    }

    private final Runnable lifeLoopRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isRunning) {
                return;
            }

            //UPDATES TO LOOOPS

            //RESULTS GO TO THE MAIN UI THREAD


            //SCHEDULE NEXT LOOP
            backgroundHandler.postDelayed(this, INTERVAL_MS);

        }

    };


    private void checkForCyImageUpdate(){

        if (cy_level >= 11) {
            cy_image.setImageResource(R.drawable.adult_cy);
        } else if (cy_level >= 5) {
            cy_image.setImageResource(R.drawable.kid_cy);
        } else {
            cy_image.setImageResource(R.drawable.egg);
        }
    }
}