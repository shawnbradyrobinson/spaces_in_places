package com.example.project1_sd_2;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

public class CreateRsvpinDialogFragment extends BottomSheetDialogFragment {
    private static final String KEY_MAX = "maxParticipants";
    private static final int DEFAULT_FILTER_ID = 3; //social

    private static final String ARG_LAT = "lat";

    private static final String ARG_LONG = "long";
    private static final String ARG_USERID = "user_id";

    private final String URL_JSON_OBJECT = ApiConfig.BASE_URL + "/rsvpins";

    private AddPinDialogFragment.OnPinSaveListener listener;

    private double mLat;
    private double mLong;
    private int mUserId;

    public CreateRsvpinDialogFragment(){}

    public void setOnRsvpinSaveListener(AddPinDialogFragment.OnPinSaveListener listener){
        this.listener = listener;
    }

    public static CreateRsvpinDialogFragment newInstance(double lat, double lng, int user_id){
        CreateRsvpinDialogFragment fragment = new CreateRsvpinDialogFragment();
        Bundle args = new Bundle();
        args.putDouble(ARG_LAT, lat);
        args.putDouble(ARG_LONG, lng);
        args.putInt(ARG_USERID, user_id);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context){
        super.onAttach(context);
        if (context instanceof AddPinDialogFragment.OnPinSaveListener){
            listener = (AddPinDialogFragment.OnPinSaveListener) context;
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        if(getArguments() != null){
            mLat = getArguments().getDouble(ARG_LAT);
            mLong = getArguments().getDouble(ARG_LONG);
            mUserId = getArguments().getInt(ARG_USERID);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState){
        return inflater.inflate(R.layout.fragment_create_rsvpin_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        final EditText title_field = view.findViewById(R.id.create_rsvp_title);
        final EditText description_field = view.findViewById(R.id.create_rsvp_description);
        final EditText max_field = view.findViewById(R.id.create_rsvp_max);
        Button cancelButton = view.findViewById(R.id.create_rsvp_cancel_button);
        final Button createButton = view.findViewById(R.id.create_rsvp_create_button);

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });


        createButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String title = title_field.getText().toString().trim();
                String description = description_field.getText().toString().trim();

                if (title.isEmpty()){
                    return;
                }

                int maxSpots;

                try{
                    maxSpots = Integer.parseInt(max_field.getText().toString().trim());
                } catch(NumberFormatException e) {
                    maxSpots = 0;
                }
                if(maxSpots < 1){
                    return ;
                }

                JSONObject body = new JSONObject();
                try {
                    JSONObject user_body = new JSONObject();
                    user_body.put("id", mUserId);
                    JSONObject  note_body = new JSONObject();
                    note_body.put("note", description);
                    note_body.put("user", user_body);

                    body.put("PinName", title);
                    body.put("Pin_Long", mLong);
                    body.put("Pin_Lat", mLat);
                    body.put("Duration", 100.0);
                    body.put("FilterId", DEFAULT_FILTER_ID);
                    body.put("Note", note_body);
                    body.put(KEY_MAX, maxSpots);
                } catch (JSONException e){
                    Log.e("RSVP PIN REQ", e.toString());
                    return;
                }

                createButton.setEnabled(false);
                createRsvpinRequest(body, title, createButton);


            }
        });

    }

    private void createRsvpinRequest(JSONObject body, final String title, final Button createButton){
        Log.d("RSVP PIN REQ", body.toString());

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.POST,
                URL_JSON_OBJECT,
                body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("RSVP pin post worked", response.toString());
                        if (listener != null) {
                            listener.onPinSave(title, mLat, mLong);
                        }
                        dismissAllowingStateLoss();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        int status = -1;
                        String responseBody = "";
                        if (volleyError.networkResponse != null){
                            status = volleyError.networkResponse.statusCode;
                            if (volleyError.networkResponse.data != null){
                                responseBody = new String(volleyError.networkResponse.data, StandardCharsets.UTF_8);
                            }
                        }
                        Log.e("RSVP pin POST", "status=" + status + "body=" + responseBody);
                        createButton.setEnabled(true);
                        if (isAdded()){
                            //
                        }

                    }
                });

            VolleySingleton.getInstance(requireContext().getApplicationContext()).addToRequestQueue(req);
    }

    @Override
    public void onDetach(){
        super.onDetach();
        listener = null;
    }

    @Override
    public void onResume(){
        super.onResume();
        int width = (int) (getResources().getDisplayMetrics().widthPixels * .95);
        if (getDialog() != null && getDialog().getWindow() != null){
            getDialog().getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}
