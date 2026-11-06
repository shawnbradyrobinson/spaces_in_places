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
 * @author - Shawn Robinson
 *
 * This class models and functions as the "pop up" form for creating a pin on the Map Activity.
 * User info gets filled out, and then upon submission, cancellation, or pressing somewhere else on
 * screen, this dialog is dimissed.
 *
 */
public class AddPinDialogFragment extends BottomSheetDialogFragment {

    //This is the bridge that sends the data from the fragment back out to the main map
    public interface OnPinSaveListener{

        void onPinSave(String title, double lat, double lng /*other stuff needed too-Shawn*/);
    }

    //Create an instance of that interface we just defined
    private OnPinSaveListener listener;
    //The HTTP path for this specific set of functions, in communication with backend
    private String URL_JSON_OBJECT = ApiConfig.BASE_URL + "/pins";



    // the fragment initialization parameters
    private static final String ARG_LAT = "lat";
    private static final String ARG_LONG = "long";

    private static final String ARG_USERID = "user_id";


    //these are essentially local variable copies of the ARG_LAT, ARG_LONG, piped from the MapActivity
    private double mLat;
    private double mLong;

    private int mUserId;


    public AddPinDialogFragment() {
        // Required empty public constructor
    }


    //Linking the listener variable to the actual listener instance
    public void setOnPinSaveListener(OnPinSaveListener listener){
        this.listener = listener;
    }

    /**
     * Constructor for a new "Create Pin" dialog box
     * @param lat - latitude from selected_pin spot
     * @param lng - longitude from selected_pin spot
     * @return a "fragment" (pop up box) that is represented on MapActivity's screen
     */
    public static AddPinDialogFragment newInstance(double lat, double lng, int user_id) {
        AddPinDialogFragment fragment = new AddPinDialogFragment();
        Bundle args = new Bundle();
        args.putDouble(ARG_LAT, lat);
        args.putDouble(ARG_LONG, lng);
        args.putInt(ARG_USERID, user_id);
        fragment.setArguments(args);
        return fragment;
    }

    /**
     *
     * @param context from MapActivity
     */
    @Override
    public void onAttach(@NonNull Context context){
        super.onAttach(context);
        if (context instanceof OnPinSaveListener){
            listener = (OnPinSaveListener) context;
        }
    }

    /**
     *
     * @param savedInstanceState If the fragment is being re-created from
     * a previous saved state, this is the state.
     */

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mLat = getArguments().getDouble(ARG_LAT);
            mLong = getArguments().getDouble(ARG_LONG);
            mUserId = getArguments().getInt(ARG_USERID);
        }

    }

    /**
     *
     * @param inflater The LayoutInflater object that can be used to inflate
     * any views in the fragment,
     * @param container If non-null, this is the parent view that the fragment's
     * UI should be attached to.  The fragment should not add the view itself,
     * but this can be used to generate the LayoutParams of the view.
     * @param savedInstanceState If non-null, this fragment is being re-constructed
     * from a previous saved state as given here.
     *
     * @return
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_pin_dialog, container, false);
    }


    /**
     * As far as I'm concerned, this is the equivalent to onCreate() in a lot of the base activities
     * @param view The View returned by {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)}.
     * @param savedInstanceState If non-null, this fragment is being re-constructed
     * from a previous saved state as given here.
     */

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);


        //Java references to the xml layout
        EditText create_pin_title_field = view.findViewById(R.id.create_pin_pin_title);
        EditText create_pin_description_field = view.findViewById(R.id.create_pin_description_for_note);
        RadioGroup create_pin_base_filter_radio_group = view.findViewById(R.id.create_pin_base_filter_radio_group);


        //These function calls make sure that the text box doesn't start off selected with the cursor already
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


                int checkedId = create_pin_base_filter_radio_group.getCheckedRadioButtonId();
                int selected_index = -1;

                if (checkedId != -1){
                    View radioButton = create_pin_base_filter_radio_group.findViewById(checkedId);
                    selected_index = create_pin_base_filter_radio_group.indexOfChild(radioButton);
                }

                String pin_name = create_pin_title_field.getText().toString();
                String descriptionText = create_pin_description_field.getText().toString();


                //Assembling the gathered information into a body request
                JSONObject pin_body = new JSONObject();
                JSONObject user_body = new JSONObject();
                JSONObject note_body = new JSONObject();

                try{
                    user_body.put("id", mUserId);
                    note_body.put("note", descriptionText);
                    note_body.put("user", user_body);

                    pin_body.put("PinName", pin_name);
                    pin_body.put("Pin_Long", mLong);
                    pin_body.put("Pin_Lat", mLat);
                    pin_body.put("FilterId", selected_index);
                    pin_body.put("Note", note_body);
                    pin_body.put("Duration", 100.0);
                    Log.d("STATIC_PIN_REQ", "userId=" + mUserId + " body=" + pin_body);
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