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

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CreatePollPinDialogFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CreatePollPinDialogFragment extends BottomSheetDialogFragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;



    private static final String KEY_OPTIONS = "Options";
    private static final int DEFAULT_FILTER_ID = 3; //social by default

    private static final String[] DURATION_LABELS = {"1 hour", "6 hours", "24 hours", "3 days"};
    private static final double[] DURATION_HOURS = {1.0, 6.0, 24.0, 72.0};

    private static final int DEFAULT_DURATION_INDEX = 2; //24 hours by default

    private static final int[] OPTION_IDS = {
            R.id.poll_option_1, R.id.poll_option_2, R.id.poll_option_3, R.id.poll_option_4
    };

    private static final String ARG_LAT = "lat";
    private static final String ARG_LONG = "long";
    private static final String ARG_USERID = "user_id";

    private AddPinDialogFragment.OnPinSaveListener listener;

    private double mLat;
    private double mLong;
    private int mUserId;
    private int visibleOptions = 2;




    public CreatePollPinDialogFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment CreatePollPinDialogFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static CreatePollPinDialogFragment newInstance(double lat, double lng, int user_id) {
        CreatePollPinDialogFragment fragment = new CreatePollPinDialogFragment();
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
        return inflater.inflate(R.layout.fragment_create_poll_pin_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        final EditText questionField = view.findViewById(R.id.poll_question_input);
        final EditText[] optionFields = new EditText[OPTION_IDS.length];
        for (int i =0; i < OPTION_IDS.length; i++){
            optionFields[i] = view.findViewById(OPTION_IDS[i]);
        }
        final Button addOptionButton = view.findViewById(R.id.poll_add_option_button);
        final ChipGroup durationChips = view.findViewById(R.id.poll_duration_chip_group);
        Button cancelButton = view.findViewById(R.id.poll_cancel_button);
        final Button createButton = view.findViewById(R.id.poll_create_button);

        for (int i =0; i < DURATION_LABELS.length; i++){
            Chip chip = new Chip(requireContext());
            chip.setId(View.generateViewId());
            chip.setText(DURATION_LABELS[i]);
            chip.setCheckable(true);
            chip.setTag(DURATION_HOURS[i]);
            durationChips.addView(chip);
            if (i == DEFAULT_DURATION_INDEX){
                chip.setChecked(true);
            }
        }

        addOptionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (visibleOptions < optionFields.length){
                    optionFields[visibleOptions].setVisibility(View.VISIBLE);
                    visibleOptions++;
                }
                if (visibleOptions >= optionFields.length){
                    addOptionButton.setVisibility(View.GONE);
                }
            }
        });

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        createButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String question = questionField.getText().toString().trim();
                if (question.isEmpty()){
                    return;
                }

                List<String> options = new ArrayList<String>();
                Set<String> seen = new HashSet<String>();
                for (int i =0; i < visibleOptions; i++){
                    String label = optionFields[i].getText().toString().trim();
                    if(label.isEmpty()){
                        continue;
                    }
                    if (!seen.add(label.toLowerCase())){
                        return;
                    }
                    options.add(label);
                }
                if (options.size() < 2){
                    return;
                }

                double hours = DURATION_HOURS[DEFAULT_DURATION_INDEX];
                int checkedId = durationChips.getCheckedChipId();
                if(checkedId != View.NO_ID){
                    Chip chip = durationChips.findViewById(checkedId);
                    hours = (Double) chip.getTag();
                }
                JSONObject body = new JSONObject();
                try {
                    JSONObject user_body = new JSONObject();
                    user_body.put("id", mUserId);
                    JSONObject note_body = new JSONObject();
                    note_body.put("note", question);
                    note_body.put("user", user_body);

                    JSONArray optionArray = new JSONArray();
                    for (String label : options) {
                        optionArray.put(label);
                    }

                    body.put("PinName", question);
                    body.put("Pin_Long", mLong);
                    body.put("Pin_Lat", mLat);
                    body.put("Duration", hours);
                    body.put("FilterId", DEFAULT_FILTER_ID);
                    body.put("Note", note_body);
                    body.put(PollResults.KEY_QUESTION, question);
                    body.put(KEY_OPTIONS, optionArray);
                } catch (JSONException e) {
                    Log.e("POLL_PIN_REQ", e.toString());
                    return;
                }

                Log.d("POLL_PIN_REQ", body.toString());

                if(PollControls.SAMPLE_DATA){
                    dismissAllowingStateLoss();
                    return;
                }

                createButton.setEnabled(false);
                postPoll(body, question, createButton);












            }
        });

    }

    private void postPoll(JSONObject body, final String question, final Button createButton) {
        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.POST,
                PollControls.POLL_URL,
                body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Poll pin post worked", response.toString());
                        if (listener != null) {
                            listener.onPinSave(question, mLat, mLong);
                        }
                        dismissAllowingStateLoss();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        int status = -1;
                        String responseBody = "";
                        if (error.networkResponse != null) {
                            status = error.networkResponse.statusCode;
                            if (error.networkResponse.data != null) {
                                responseBody = new String(error.networkResponse.data,
                                        StandardCharsets.UTF_8);
                            }
                        }
                        Log.e("Poll pin POST", "status=" + status + " body=" + responseBody);
                        createButton.setEnabled(true);
                    }
                });
        VolleySingleton.getInstance(requireContext().getApplicationContext()).addToRequestQueue(req);
    }



    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }


















}