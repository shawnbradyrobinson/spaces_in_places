package com.example.project1_sd_2;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.ActionMode;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.view.WindowManager;
import android.widget.RadioGroup;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AddPinDialogFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AddPinDialogFragment extends BottomSheetDialogFragment {

    //This is the bridge that sends the data from the fragment back out to the main map
    public interface OnPinSaveListener{
        void onPinSave(String title, double lat, double lng /*other stuff needed too-Shawn*/);
    }

    private OnPinSaveListener listener;
    private String URL_JSON_OBJECT = ApiConfig.BASE_URL + "/pins";



    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_LAT = "lat";
    private static final String ARG_LONG = "long";

    private double mLat;
    private double mLong;

    public AddPinDialogFragment() {
        // Required empty public constructor
    }


    //Linking the listener variable to the actual listener instance
    public void setOnPinSaveListener(OnPinSaveListener listener){
        this.listener = listener;
    }

    public static AddPinDialogFragment newInstance(double lat, double lng) {
        AddPinDialogFragment fragment = new AddPinDialogFragment();
        Bundle args = new Bundle();
        args.putDouble(ARG_LAT, lat);
        args.putDouble(ARG_LONG, lng);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context){
        super.onAttach(context);
        if (context instanceof OnPinSaveListener){
            listener = (OnPinSaveListener) context;
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mLat = getArguments().getDouble(ARG_LAT);
            mLong = getArguments().getDouble(ARG_LONG);
        }

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_pin_dialog, container, false);
    }


    //NOTE TO FUTURE SELF: THIS IS THE EQUIVALENT TO onCreate() in a lot of our base activities
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        EditText create_pin_title_field = view.findViewById(R.id.create_pin_pin_title);
        EditText create_pin_description_field = view.findViewById(R.id.create_pin_description_for_note);

        RadioGroup create_pin_base_filter_radio_group = view.findViewById(R.id.create_pin_base_filter_radio_group);



        create_pin_title_field.clearFocus();
        create_pin_description_field.clearFocus();
        view.requestFocus();


        if (android.os.Build.VERSION.SDK_INT >= 34) {
            create_pin_title_field.setHandwritingBoundsOffsets(0f, 0f, 0f, 0f);
            create_pin_title_field.setHandwritingDelegatorCallback(null);
            create_pin_description_field.setHandwritingBoundsOffsets(0f, 0f, 0f, 0f);
            create_pin_description_field.setHandwritingDelegatorCallback(null);
        }








        Button cancelButton = view.findViewById(R.id.add_pin_cancel_button);
        Button saveButton = view.findViewById(R.id.add_pin_create_button);

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Finally, inside the save button, it's mostly business as usual for saving data
                EditText create_pin_title_field = view.findViewById(R.id.create_pin_pin_title);
                EditText create_pin_description_field = view.findViewById(R.id.create_pin_description_for_note);

                int selected_index = create_pin_base_filter_radio_group.getCheckedRadioButtonId();

                String convert_index = String.valueOf(selected_index);
                String pin_name = create_pin_title_field.getText().toString();

                //Assembling the gathered information into a body request
                JSONObject pin_body = new JSONObject();
                try{
                    pin_body.put("PinName", pin_name);
                    pin_body.put("Pin_Long", String.valueOf(mLong));
                    pin_body.put("Pin_Lat", String.valueOf(mLat));
                    pin_body.put("UserId", "77");
                    pin_body.put("NoteParentId", "100");
                    pin_body.put("FilterId", convert_index);
                }catch(JSONException e){
                    e.printStackTrace();
                }


                createPinObjRequest(pin_body, pin_name);

            }
        });


        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {

            //The following lines are to make sure that the little built-in text overlay
            //doesn't block the "create pin" view...
            //ime = Input Method Editor
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());

            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), imeInsets.bottom);

            return insets;
        });


    }

    public void onDetach(){
     super.onDetach();
     listener = null;
    }

    public void onResume(){
        super.onResume();
        //NOTE: THIS!!! is how we should adjust to custom UI widths/heights if they go against
        //what Android's presets desire
        //get the resource, rescale it --> widthPixels * (%) of screen width
        int width = (int) (getResources().getDisplayMetrics().widthPixels * .95);
        if(getDialog() != null && getDialog().getWindow() != null){
            getDialog().getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    public void onStart(){
        super.onStart();

        if(getDialog() != null && getDialog().getWindow() != null){
            //Make the blocky white box that shows up by default disappear
            getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            //hide toolbars
            getDialog().getWindow().setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
            );
        }
    }



    private void createPinObjRequest(JSONObject assembled_body, String pinName){
        JsonObjectRequest createPinObjReq = new JsonObjectRequest(
                Request.Method.POST,
                URL_JSON_OBJECT,
                assembled_body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        Log.d("pin post worked", jsonObject.toString());
                        if (listener != null){
                            listener.onPinSave(pinName, mLat, mLong);
                        }
                        dismissAllowingStateLoss();
                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.e("Volley error - pin creation", volleyError.toString());
                    }
                }


        ){};
        VolleySingleton.getInstance(getActivity().getApplicationContext()).addToRequestQueue(createPinObjReq);
    }


}