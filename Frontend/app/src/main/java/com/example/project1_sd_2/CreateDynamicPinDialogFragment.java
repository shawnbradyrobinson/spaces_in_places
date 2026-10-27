package com.example.project1_sd_2;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.materialswitch.MaterialSwitch;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CreateDynamicPinDialogFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CreateDynamicPinDialogFragment extends BottomSheetDialogFragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    //Hopefully able to reuse from the first add pin dialog fragment
    private AddPinDialogFragment.OnPinSaveListener listener;

    private String URL_JSON_OBJECT = ApiConfig.BASE_URL + "/dynamicPins";

    //the fragment initialization parameters
    private static final String ARG_LAT = "lat";
    private static final String ARG_LONG = "long";

    private static final String ARG_USERID = "user_id";

    private double mLat;
    private double mLong;

    private int mUserId;


    public CreateDynamicPinDialogFragment() {
        // Required empty public constructor
    }

    public void setOnDynamicPinSaveListener(AddPinDialogFragment.OnPinSaveListener listener){
        this.listener = listener;
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment CreateDynamicPinDialogFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static CreateDynamicPinDialogFragment newInstance(double lat, double lng, int user_id) {
        CreateDynamicPinDialogFragment fragment = new CreateDynamicPinDialogFragment();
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
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mLat = getArguments().getDouble(ARG_LAT);
            mLong = getArguments().getDouble(ARG_LONG);
            mUserId = getArguments().getInt(ARG_USERID);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_create_dynamic_pin, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);
        //Java references to the xml layout
        EditText dynamic_pin_title_field = view.findViewById(R.id.create_dynamic_pin_title);
        EditText dynamic_pin_description_field = view.findViewById(R.id.create_dynamic_pin_description);
        EditText dynamic_pin_duration_field = view.findViewById(R.id.create_dynamic_pin_duration);
        EditText dynamic_pin_max_capacity_field = view.findViewById(R.id.create_dynamic_pin_max_capacity);
        MaterialSwitch invite_toggle_field = view.findViewById(R.id.create_dynamic_pin_invite_toggle);
        Button dynamic_pin_cancel = view.findViewById(R.id.create_dynamic_pin_cancel_button);
        Button dynamic_pin_create = view.findViewById(R.id.create_dynamic_pin_create_button);

        RadioGroup dynamic_pin_filter_options = view.findViewById(R.id.create_dynamic_pin_base_filter_radio_group);




        dynamic_pin_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        dynamic_pin_create.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String PinName = dynamic_pin_title_field.getText().toString();

                int checkedId = dynamic_pin_filter_options.getCheckedRadioButtonId();
                int selected_index = -1;

                if (checkedId != -1){
                    View radioButton = dynamic_pin_filter_options.findViewById(checkedId);
                    selected_index = dynamic_pin_filter_options.indexOfChild(radioButton);
                }

                String NoteFromDescrip = dynamic_pin_description_field.getText().toString();

                Integer set_capacity = Integer.parseInt((dynamic_pin_max_capacity_field.getText().toString()));

                Boolean invite_choice = invite_toggle_field.isChecked();

                Integer set_duration = Integer.parseInt((dynamic_pin_duration_field.getText().toString()));

                JSONObject dynamic_pin_body = new JSONObject();
                JSONObject user_innerbody = new JSONObject();
                JSONObject note_innerbody = new JSONObject();
                JSONObject lobby_innerbody = new JSONObject();
                try{
                    dynamic_pin_body.put("PinName", PinName);
                    dynamic_pin_body.put("Pin_Long", mLong);
                    dynamic_pin_body.put("Pin_Lat", mLat);
                    dynamic_pin_body.put("FilterId", selected_index);
                    dynamic_pin_body.put("Duration", set_duration);
                    note_innerbody.put("note", NoteFromDescrip);
                    user_innerbody.put("id", mUserId);
                    note_innerbody.put("user", user_innerbody);
                    lobby_innerbody.put("Capacity", set_capacity);
                    lobby_innerbody.put("Title", PinName);
                    lobby_innerbody.put("InviteOnly", invite_choice);

                    dynamic_pin_body.put("Note", note_innerbody);
                    dynamic_pin_body.put("Lobby", lobby_innerbody);



                }catch (JSONException e){
                    e.printStackTrace();
                }
                createDynamicPinObjRequest(dynamic_pin_body, "hardcode_name");
            }
        });

    }

    public void onDetach(){
        super.onDetach();
        listener = null;
    }

    public void onResume(){
        super.onResume();
        int width = (int) (getResources().getDisplayMetrics().widthPixels * .95);
        if(getDialog() != null && getDialog().getWindow() != null){
            getDialog().getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void createDynamicPinObjRequest(JSONObject assembled_body, String pinName){
        JsonObjectRequest createDynPinReq = new JsonObjectRequest(
                Request.Method.POST,
                URL_JSON_OBJECT,
                assembled_body,
                new Response.Listener<JSONObject>(){
                    @Override
                    public void onResponse(JSONObject jsonObject){
                        Log.d("pin post worked -- DYNAMIC PIN", jsonObject.toString());
                        if (listener != null){
                            listener.onPinSave(pinName, mLat, mLong);
                        }
                        dismissAllowingStateLoss();
                    }
                },
                new Response.ErrorListener(){

                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.e("volley error - dynamic pin", volleyError.toString());
                    }
                }

        ){};
        VolleySingleton.getInstance(getActivity().getApplicationContext()).addToRequestQueue(createDynPinReq);
    }

}