package com.example.shawnr_exp2_3;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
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




        CheckBox firstBox = findViewById(R.id.option_one);
        CheckBox secondBox = findViewById(R.id.option_two);

        if (firstBox.isChecked()){
            firstBox.setChecked(false);

        }

        if (secondBox.isChecked()){
            secondBox.setChecked(false);
        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}