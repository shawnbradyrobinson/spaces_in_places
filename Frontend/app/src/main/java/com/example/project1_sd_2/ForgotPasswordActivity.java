package com.example.project1_sd_2;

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
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class ForgotPasswordActivity extends AppCompatActivity {
    private String URL = "http://10.0.2.2:8080/users";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        /* initiate buttons */
        EditText createNewPswd = findViewById(R.id.newPasswordBox);
        EditText confirmPswd = findViewById(R.id.confirmPasswordBox);
        Button resetPswd = findViewById(R.id.resetPasswordBtn);

        resetPswd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view){
                String newPswd = createNewPswd.getText().toString();
                if (!newPswd.equals(confirmPswd.getText().toString())){
                    //TODO: error message
                }
                else {
                    JSONObject body = new JSONObject();
                    try {
                        body.put("email", "TODO: email from email box");
                        body.put("password", newPswd);
                        makePasswordChangeRequest(body);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }
            }
        });

        /*
        TODO:
            - add email edittext
            - error message (add textview)
         */
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    //update request for password
    private void makePasswordChangeRequest(JSONObject body) throws JSONException {
        JsonObjectRequest fpReq = new JsonObjectRequest(
                Request.Method.PUT,
                URL + "/" + body.get("email"),
                body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        Log.d("Reset worked", jsonObject.toString());
                        //TODO: intent -> return to login page
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.e("Volley Error", volleyError.toString());
                        //TODO: error msg
                    }
                }
        ){};

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(fpReq);
    }
}