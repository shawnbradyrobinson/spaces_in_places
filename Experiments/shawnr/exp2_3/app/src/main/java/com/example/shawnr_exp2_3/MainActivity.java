package com.example.shawnr_exp2_3;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        EditText firstText = findViewById(R.id.text_one);
        EditText secondText = findViewById(R.id.text_two);
        View MainActivityLayout = findViewById(R.id.main);


        CheckBox firstBox = findViewById(R.id.option_one);
        CheckBox secondBox = findViewById(R.id.option_two);
        boolean notifyOn = secondBox.isChecked();
        int defined_color = ContextCompat.getColor(this, R.color.soft_gray);
        String person_name = "null";
        Button button = findViewById(R.id.submit_button);


        TextView dynamicText = findViewById(R.id.dynamic_text);


        button.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
               String person_name = firstText.getText().toString() + " " + secondText.getText().toString();

                Intent intent = new Intent(MainActivity.this, secondActivity.class);
                intent.putExtra("EXTRA_NAME", person_name);
                intent.putExtra("EXTRA_NOTIFY", notifyOn);
                startActivity(intent);

            }
        });



        firstBox.setOnCheckedChangeListener((buttonView, isChecked) ->{
            if (isChecked) {
                MainActivityLayout.setBackgroundColor(Color.RED);
            }else{
                MainActivityLayout.setBackgroundColor(defined_color);
            }
        });

        secondBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked){
                dynamicText.setText("text changed");
                dynamicText.setVisibility(View.VISIBLE);
            }else{
                dynamicText.setText("Default");

            }
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}