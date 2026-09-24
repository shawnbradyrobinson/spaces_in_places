package com.example.project1_sd_2;

import android.os.Bundle;
import android.util.Log;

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

import org.json.JSONException;
import org.json.JSONObject;

public class SignUpActivity extends AppCompatActivity {
    String URL_JSON_OBJECT = "http://10.0.2.2:8080/user";
    JSONObject userBody;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        //SETTING UP UI ELEMENTS




        //CREATE JSON OBJECT FOR THE POST REQUEST
        userBody = new JSONObject();
        try{
            userBody.put("email", "email");
            userBody.put("password", "password");
        }catch(JSONException e){
            e.printStackTrace();
        }

        signUpObjRequest();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void signUpObjRequest(){
        JsonObjectRequest signUpObjReq = new JsonObjectRequest(
                Request.Method.POST,
                URL_JSON_OBJECT,
                userBody,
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