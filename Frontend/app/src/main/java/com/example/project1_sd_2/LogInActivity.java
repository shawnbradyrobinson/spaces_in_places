package com.example.project1_sd_2;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONObject;


public class LogInActivity extends AppCompatActivity {
    /*fields for layout and volley url*/
    private EditText emailBox;
    private EditText pswdBox;
    private TextView forgotPswd;
    private Button loginBtn;
    private String URL = "http://10.0.2.2:8080/user";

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
        /*
        TODO:
            - add intents/listeners for forgot password textview
         */
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void makeLoginRequest(){
        JsonObjectRequest loginObjReq = new JsonObjectRequest(
              Request.Method.GET,
              URL,
              null,
                new Response.Listener<JSONObject>(){
                    @Override
                    public void onResponse(JSONObject response){
                        Log.d("Volley Response", response.toString());
                        /*
                        TODO:
                            - check backend code to see which fields are username/pswd
                            - check if those credentials are the same as the inputed
                            - if so, "login successful"
                            - else, "wrong username or pswd. please try again" (add textview)
                         */

                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError error){
                        Log.e("Volley Error", error.toString());
                        String err = "Login Failed. Please try again.";

                    }
                }
        ){};
    }
}