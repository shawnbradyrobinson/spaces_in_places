package com.example.pet_cy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CreationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_creation);


        EditText cy_custom_name = findViewById(R.id.cy_custom_name);


        Button start_button = findViewById(R.id.start_button);




        start_button.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                String setName = cy_custom_name.getText().toString();
                Intent lifeIntent = new Intent(CreationActivity.this, LifeActivity.class);

                lifeIntent.putExtra("cy_name", setName);



                startActivity(lifeIntent);
            }
        });





        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}