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

/**
 * The standard login page.
 * The user logs in with their email and password.
 * They can also select 'Forgot Password' if they wish to reset it.
 */
public class LogInActivity extends AppCompatActivity {
    /*fields for layout and volley url*/
    /**
        An EditText for the user to type their email
     */
    private EditText emailBox;
    /**
     * An EditText for the user to type their password
     */
    private EditText pswdBox;
    /**
     * A clickable TextView that sends the user to the ForgotPasswordActivity
     */
    private TextView forgotPswd;
    /**
     * The login submit button
     * On click, it sends a volley request to the server.
     * If the request fails or the login does not match the backend's info, an error message is displayed in errBox
     * Otherwise, the user is sent to MapActivity with their user data in a Bundle.
     */
    private Button loginBtn;
    private String URL = "http://coms-3090-004.class.las.iastate.edu:8080/users/email";
    /**
     * An error box that appears in the top left corner with Volley-related information
     */
    private TextView errBox;

    /**
     *
     * @param savedInstanceState there is no reason for this to ever contain anything
     */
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

    /**
     * Makes a GET request to the Backend. If a response is received, performs a password check (for now), then sends the info in a Bundle to MapActivity
     */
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
                                bundle.putInt("user_id", response.getInt("id"));
                                bundle.putString("user_name", response.getString("name"));
                                bundle.putString("user_type", response.optString("userType"));
                                /*
                                More bundled things later?


                                 */
                                goToMap.putExtras(bundle);

                                LogInActivity.this.startActivity(goToMap);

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

    /**
     * Sets the text in the error box
     * @param err The error string to be put in the box
     */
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

