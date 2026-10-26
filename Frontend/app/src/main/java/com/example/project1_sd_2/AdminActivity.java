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

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONException;
import org.json.JSONObject;

public class AdminActivity extends AppCompatActivity {

   //String URL_JSON_OBJECT = "http://10.0.2.2:8080/user";
    //String URL_JSON_OBJECT = ApiConfig.BASE_URL + "/user";

    String USER_JSON_URL = ApiConfig.BASE_URL + "/users";
    String PIN_JSON_URL = ApiConfig.BASE_URL + "/pins";

    String DYNAMIC_PIN_JSON_URL = ApiConfig.BASE_URL + "/dynamicPins";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);

        Button deleteUserButton = findViewById(R.id.admin_delete_button);
        EditText userid_todelete_field = findViewById(R.id.admin_user_id_todelete);

        EditText pinid_field = findViewById(R.id.pin_id_field);
        Button deletePinButton = findViewById(R.id.delete_pin_button_admin);
        Button deleteDynamicPinButton = findViewById(R.id.delete_dynamic_pin_button_admin);
        EditText changePinNameField = findViewById(R.id.new_pin_name_admin);
        Button changePinButton = findViewById(R.id.change_pin_button_admin);


        Button goBack = findViewById(R.id.admin_goback_button);


        /*
        * I'm adding in a two-step system for deleting people. I expect this admin page to be
        * way more robust sooner rather than later, but for now, it at least ensures that
        * we TRULY want that entry in the database removed (and obviously we'll probably have
        * a more sophisticated system than just searching an ID lol)
        * */
        deleteUserButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //This handles the "pop up" box making sure we want this to happen
                new MaterialAlertDialogBuilder(AdminActivity.this).setTitle("HEY!!!!").setMessage("This user will really be deleted! Are you sure?!").setPositiveButton("Oh, yeah. I'm sure.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //ACTUAL DELETE LOGIC STUFF NOW

                        String set_id = userid_todelete_field.getText().toString();
                        deleteUserRequest(set_id);
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                }).show();
            }
        });

        deletePinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //This handles the "pop up" box making sure we want this to happen
                new MaterialAlertDialogBuilder(AdminActivity.this).setTitle("HEY!!!!").setMessage("This pin will really be deleted! Are you sure?!").setPositiveButton("Oh, yeah. I'm sure.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //ACTUAL DELETE LOGIC STUFF NOW

                        String set_id = pinid_field.getText().toString();
                        deletePinRequest(set_id);
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                }).show();
            }
        });

        deleteDynamicPinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //This handles the "pop up" box making sure we want this to happen
                new MaterialAlertDialogBuilder(AdminActivity.this).setTitle("HEY!!!!").setMessage("This pin will really be deleted! Are you sure?!").setPositiveButton("Oh, yeah. I'm sure.", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //ACTUAL DELETE LOGIC STUFF NOW

                        String set_id = pinid_field.getText().toString();
                        deleteDynamicPinRequest(set_id);
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                }).show();
            }
        });

        goBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        changePinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String set_id = pinid_field.getText().toString();
                String new_name = changePinNameField.getText().toString();
                JSONObject new_body = new JSONObject();
                try{
                    new_body.put("PinName", new_name);
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                editPinObjRequest(set_id, new_body);

            }
        });








        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }


    private void deleteUserRequest(String user_todelete_id){
        String full_URL = USER_JSON_URL + "/" + user_todelete_id;
        Log.d("Delete URL", full_URL);
        JsonObjectRequest deleteReq = new JsonObjectRequest(
                Request.Method.DELETE,
                full_URL,
                null,
                new Response.Listener<JSONObject>(){
                    @Override
                    public void onResponse(JSONObject jsonObject){
                        Log.d("Delete success", jsonObject.toString());
                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError volleyError){
                        Log.e("Delete Error", volleyError.toString());
                    }
                }

        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(deleteReq);


    }


    private void deletePinRequest(String pin_todelete_id){
        String full_URL = PIN_JSON_URL + "/" + pin_todelete_id;
        Log.d("Delete URL", full_URL);
        JsonObjectRequest deleteReq = new JsonObjectRequest(
                Request.Method.DELETE,
                full_URL,
                null,
                new Response.Listener<JSONObject>(){
                    @Override
                    public void onResponse(JSONObject jsonObject){
                        Log.d("pin Delete success", jsonObject.toString());
                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError volleyError){
                        Log.e("pin Delete Error", volleyError.toString());
                    }
                }

        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(deleteReq);


    }

    private void deleteDynamicPinRequest(String pin_todelete_id) {
    String full_URL = DYNAMIC_PIN_JSON_URL + "/" + pin_todelete_id;
    Log.d("Dynamic pin delete URL", full_URL);
    JsonObjectRequest dynPinDeleteReq = new JsonObjectRequest(
            Request.Method.DELETE,
            full_URL,
            null,
            new Response.Listener<JSONObject>(){

                @Override
                public void onResponse(JSONObject jsonObject) {
                    Log.d("Dynamic Pin Delete success", jsonObject.toString());
                }
            },
            new Response.ErrorListener(){
                @Override
                public void onErrorResponse(VolleyError volleyError){
                    Log.e("dynamic pin delete error", volleyError.toString());
                }
            }



    );



    }

    private void editPinObjRequest(String pin_id_to_edit, JSONObject edited_body) {
        String full_URL = PIN_JSON_URL + "/" + pin_id_to_edit;

        Log.d("EDIT PIN URL", full_URL);

        JsonObjectRequest pinEditReq = new JsonObjectRequest(
                Request.Method.PUT,
                full_URL,
                edited_body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        Log.d("PUT SUCCESS", "success put");
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.d("PUT ERROR", "error putting");
                    }
                }

        ) {
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(pinEditReq);
    }

}