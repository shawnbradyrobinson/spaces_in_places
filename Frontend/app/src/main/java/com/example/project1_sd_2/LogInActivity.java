package com.example.project1_sd_2;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;


public class LogInActivity extends AppCompatActivity {
    /*fields for layout and volley url*/
    private EditText emailBox;
    private EditText pswdBox;
    private TextView forgotPswd;
    private Button loginBtn;
    private String URL = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_log_in);

        /* initiate buttons */
        emailBox = findViewById(R.id.emailTextBox);
        pswdBox = findViewById(R.id.passwordTextBox);
        forgotPswd = findViewById(R.id.forgotPasswordBtn);
        loginBtn = findViewById(R.id.loginBtn);

        /*login button listener*/
        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                makeLoginRequest();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void makeLoginRequest(){

    }
}