package com.example.project1_sd_2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        /* initiate buttons */
        EditText createNewPswd = findViewById(R.id.newPasswordBox);
        EditText confirmPswd = findViewById(R.id.confirmPasswordBox);
        Button resetPswd = findViewById(R.id.resetPasswordBtn);

        /*
        TODO:
            - add email edittext
            - check if two password fields are the same (and if email valid)
            - if not, error message (add textview)
            - else -> post request -> "reset successful" -> back to login page
         */
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}