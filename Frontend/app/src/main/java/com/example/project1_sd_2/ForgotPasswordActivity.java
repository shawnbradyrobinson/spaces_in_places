package com.example.project1_sd_2;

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

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * A Forgot Password page where the user can change their password
 */
public class ForgotPasswordActivity extends AppCompatActivity {
    private String URL = ApiConfig.BASE_URL;
    /**
     * The EditText for the user's email
     */
    private EditText emailBox;
    /**
     * The EditText for the user to create their new password
     */
    private EditText createNewPswd;
    /**
     * The EditText for the user to retype the new password that they just created
     */
    private EditText confirmPswd;
    /**
     * The confirmation button to reset their password
     */
    private Button resetPswd;
    /**
     * An error box similar to the one on LoginActivity
     */
    private TextView errBox;

    /**
     *
     * @param savedInstanceState Likely does not have anything, unless we change in the future to add authentication of some sort.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        /* initiate buttons */
        emailBox = findViewById(R.id.fpEmailBox);
        createNewPswd = findViewById(R.id.newPasswordBox);
        confirmPswd = findViewById(R.id.confirmPasswordBox);
        resetPswd = findViewById(R.id.resetPasswordBtn);
        errBox = findViewById(R.id.fpErrBox);

        resetPswd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view){
                String newPswd = createNewPswd.getText().toString();
                if (!newPswd.equals(confirmPswd.getText().toString())){
                    String err = "Passwords do not match. Please re-enter.";
                    errBox.setVisibility(VISIBLE);
                    errBox.setText(err);
                }
                else {
                    JSONObject body = new JSONObject();
                    try {
                        body.put("email", emailBox.getText().toString());
                        body.put("password", newPswd);
                        makePasswordChangeRequest(body);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
//    private void makeGetUserRequest(JSONObject body){
//        JsonObjectRequest req = new JsonObjectRequest((
//                Request.Method.GET,
//                URL + "/users/email/" + body.get("email"),
//                null,
//                new
//                )){};
//    }

    /**
     * Sends a PUT request to reset the password
     * @param body the assembled body with the user's email and new password
     * @throws JSONException if the JsonObjectRequest fails
     */
    private void makePasswordChangeRequest(JSONObject body) throws JSONException {
        JsonObjectRequest fpReq = new JsonObjectRequest(
                Request.Method.PUT,
                URL + "/users/" + body.get("email"),
                body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        Log.d("Reset worked", jsonObject.toString());
                        Intent resetIntent = new Intent(ForgotPasswordActivity.this, LogInActivity.class);
                        startActivity(resetIntent);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.e("Volley Error", volleyError.toString());
                        errBox.setVisibility(VISIBLE);
                        String err = "Error resetting password. Please try again.";
                        errBox.setText(err);
                    }
                }
        ){};

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(fpReq);
    }
}