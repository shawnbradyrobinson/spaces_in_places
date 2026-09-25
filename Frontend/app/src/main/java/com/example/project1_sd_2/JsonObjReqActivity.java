package com.example.project1_sd_2;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class JsonObjReqActivity extends AppCompatActivity {


    //UI Components
    private Button btnJsonObjReq;
    private TextView msgResponse;

    //API URL to fetch JSON object data
//    private static final String URL_JSON_OBJECT = "https://jsonplaceholder.typicode.com/users/1";
//    String URL_JSON_OBJECT = "http://10.0.2.2:8080/template";
    String URL_JSON_OBJECT = "http://10.48.122.157:8080/template";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_json_obj_req);

        //Initializing UI components
        btnJsonObjReq = findViewById(R.id.btnJsonObj);
        msgResponse = findViewById(R.id.msgResponse);

        //Set a click listener to trigger JSON object request
        btnJsonObjReq.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                makeJsonObjReq();
            }
        });




//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
    }
    //Method to make a JSON object request using the Volley library
    private void makeJsonObjReq(){
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET, //HTTP method (GET request)
                URL_JSON_OBJECT, //API URL
                null, //Request body (null for GET request)
                new Response.Listener<JSONObject>(){
                    @Override
                    public void onResponse(JSONObject response){
                        //Log response for debugging
                        Log.d("Volley Response", response.toString());

                        //Display response in TextView
                        msgResponse.setText(response.toString());
                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError error){
                        //Log error details
                        Log.e("Volley Error", error.toString());
                        //Display an error message in UI
                        String err = "Failed to load data. Please try again";
                        msgResponse.setText(err);
                    }
                }
        ){
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                //Define headers if needed
//                HashMap<String, String> headers = new HashMap<>();
//                //Example headers (uncomment if needed)
//                //headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
//                //headers.put("Content-Type", "application/json");
//                return headers;
//            }

//            @Override
//            protected Map<String, String> getParams(){
//                //Define parameters if needed
//                Map<String, String> params = new HashMap<>();
//                //Example parameters (uncomment if needed)
//                //params.put("param1", "value1");
//                //params.put("param2", "value2");
//                return params;
//            }
        };

        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        //Adding request to the Volley request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }

}