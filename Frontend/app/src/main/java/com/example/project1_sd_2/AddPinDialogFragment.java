package com.example.project1_sd_2;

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
        void onPinSave(String title, String description /*other stuff needed too-Shawn*/);
    }

    private OnPinSaveListener listener;
    private String URL_JSON_OBJECT = ApiConfig.BASE_URL + "/pins";



    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public AddPinDialogFragment() {
        // Required empty public constructor
    }


    //Linking the listener variable to the actual listener instance
    public void setOnPinSaveListener(OnPinSaveListener listener){
        this.listener = listener;
    }
    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment AddPinDialogFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static AddPinDialogFragment newInstance(String param1, String param2) {
        AddPinDialogFragment fragment = new AddPinDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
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
                    pin_body.put("Pin_Long", "42");
                    pin_body.put("Pin_Lat", "52");
                    pin_body.put("UserId", "77");
                    pin_body.put("NoteParentId", "100");
                    pin_body.put("FilterId", convert_index);
                }catch(JSONException e){
                    e.printStackTrace();
                }


                createPinObjRequest(pin_body);
                dismiss();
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
//        if(getDialog() != null && getDialog().getWindow() != null){
//            getDialog().getWindow().setSoftInputMode(
//                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
//            );
//        }





        if(getDialog() != null && getDialog().getWindow() != null){
            //Make the blocky white box that shows up by default disappear
            getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            //hide toolbars
            getDialog().getWindow().setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
            );
        }
    }


//    //This is part 2 of the fix to that default tool bar showing up on top of the dialog
//    //Turns out android lets you dig into the details and modify some of this stuff
//    public void customAndroidToolbarPositionFor(EditText editText){
//        editText.setCustomInsertionActionModeCallback(new ActionMode.Callback2() {
//            @Override
//            public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
//                return false;
//            }
//
//            //was originally false
//            @Override
//            public boolean onCreateActionMode(ActionMode mode, Menu menu) {
//                return true;
//            }
//
//            @Override
//            public void onDestroyActionMode(ActionMode mode) {
//
//            }
//
//            //was originally false
//            @Override
//            public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
//                return true;
//            }
//
//            @Override
//            public void onGetContentRect(ActionMode mode, View view, Rect outRect){
//                //position the box to the top edge of the edit text instead
//                outRect.set(0,0, view.getWidth(), 1);
//            }
//        });
//    }

    public void disableFloatingToolBar(EditText editText){
        ActionMode.Callback noToolbar = new ActionMode.Callback(){

            @Override
            public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
                return false;
            }

            @Override
            public boolean onCreateActionMode(ActionMode mode, Menu menu) {
                return false;
            }

            @Override
            public void onDestroyActionMode(ActionMode mode) {

            }

            @Override
            public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
                return false;
            }
        };
    }


    private void createPinObjRequest(JSONObject assembled_body){
        JsonObjectRequest createPinObjReq = new JsonObjectRequest(
                Request.Method.POST,
                URL_JSON_OBJECT,
                assembled_body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        Log.d("pin post worked", jsonObject.toString());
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
