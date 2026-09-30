package com.example.project1_sd_2;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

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
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONException;
import org.json.JSONObject;

public class SignUpActivity extends AppCompatActivity {
    String URL_JSON_OBJECT = ApiConfig.BASE_URL +"/users/signup";
    JSONObject userBody;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        //SETTING UP UI ELEMENTS

        EditText user_name = findViewById(R.id.user_name);
        EditText email_field = findViewById(R.id.email_field);
        EditText password_field = findViewById(R.id.password_field);
        EditText retype_password_field = findViewById(R.id.retype_password_field);
        Button signup_submit_button = findViewById(R.id.signup_submit_button);
        Button signup_back_button = findViewById(R.id.signup_back_button);


        signup_submit_button.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                String set_name = user_name.getText().toString();
                String set_email = email_field.getText().toString();
                String set_password = password_field.getText().toString();

                userBody = new JSONObject();
                try{
                    userBody.put("name", set_name);
                    userBody.put("email", set_email);
                    userBody.put("password", set_password);
                }catch(JSONException e){
                    e.printStackTrace();
                }
                signUpObjRequest(userBody);

                new MaterialAlertDialogBuilder(SignUpActivity.this).setTitle("signed up!").setMessage("Welcome to SpacesInPlaces, " +set_name).setPositiveButton("OK", new DialogInterface.OnClickListener(){

                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                }).setCancelable(false).show();
        }});

        signup_back_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void signUpObjRequest(JSONObject assembled_body){
        JsonObjectRequest signUpObjReq = new JsonObjectRequest(
                Request.Method.POST,
                URL_JSON_OBJECT,
                assembled_body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        Log.d("post worked", jsonObject.toString());
                    }
                },
                new Response.ErrorListener(){

                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.e("Volley Error", volleyError.toString());
                    }
                }


        ){};

       // signUpObjReq.setRetryPolicy(new DefaultRetryPolicy())

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(signUpObjReq);
    }




}