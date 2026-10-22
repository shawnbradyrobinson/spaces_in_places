package com.example.project1_sd_2;

import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.content.Intent;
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
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;


public class LogInActivity extends AppCompatActivity {
    /*fields for layout and volley url*/
    private EditText emailBox;
    private EditText pswdBox;
    private TextView forgotPswd;
    private Button loginBtn;
    private String URL = "http://coms-3090-004.class.las.iastate.edu:8080/users/email";
    private TextView errBox;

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
        errBox = findViewById(R.id.loginErrBox);

        /*intents*/
        //Intent forgotPswdIntent = new Intent(LogInActivity.this, ForgotPasswordActivity.class);
        //TODO: possible return intent (on back (or equiv) listener)

        /*login button listener -> makes request*/
        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                makeLoginRequest();
            }
        });

        // forgot pswd listener -> to its page
        forgotPswd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LogInActivity.this, ForgotPasswordActivity.class));
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /*makes request to backend*/
private void makeLoginRequest(){
        String email = emailBox.getText().toString();
        String password = pswdBox.getText().toString();
        String route = URL + "/" + email;
        JsonObjectRequest loginObjReq = new JsonObjectRequest(
              Request.Method.GET,
              route,
              null,
                new Response.Listener<JSONObject>(){
                    @Override
                    public void onResponse(JSONObject response){
                        Log.d("Volley Response", response.toString());
                        try {
                            if (!password.equals(response.get("password"))) {
                            loginError("Wrong username or password. Please try again.");
                            } else {
                                //loginError("");
                                Intent goToMap = new Intent(LogInActivity.this, MapActivity.class);


                                Bundle bundle = new Bundle();
                                bundle.putString("user_id", response.getString("id"));
                                bundle.putString("user_name", response.getString("name"));
                                /*
                                More bundled things later?


                                 */
                                goToMap.putExtras(bundle);

                                LogInActivity.this.startActivity(goToMap);
                                //TODO: send JSONObject bundled with login (to get to right account)
                            }
                        }
                        catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError error){
                        Log.e("Volley Error", error.toString());
                        loginError("Login Failed. Please try again.");
                    }
                }
        ){};

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(loginObjReq);
    }
    //sets the text in the error box
    private void loginError(String err) {
        if (err.isEmpty()) errBox.setVisibility(INVISIBLE);
        else errBox.setVisibility(VISIBLE);
        errBox.setText(err);
    }
//    private void checkPassword(String pswd, String real_pswd) {
//        if (!pswd.equals(real_pswd)) {
//            String msg = "Wrong email or password. Please try again.";
//            Log.d("Password Check", msg);
//
//        }
//        else {
//            Log.d("Password Check", "Login Successful");
//        }
//    }
}

