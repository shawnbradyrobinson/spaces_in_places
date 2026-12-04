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
import android.widget.CheckBox;
import android.widget.EditText;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CreateGamePinDialogFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CreateGamePinDialogFragment extends BottomSheetDialogFragment {


    // --- JSON KEYS: change when the backendshape is final

    private static final String KEY_GAME = "GameSelect";

    private static final String KEY_WORD = "GameData";

    private static final String KEY_REPLAYABLE = "Replayable";

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private AddPinDialogFragment.OnPinSaveListener listener;

    private String URL_JSON_OBJECT = ApiConfig.BASE_URL + "/gamePins";

    private static final String ARG_LAT = "lat";

    private static final String ARG_LONG = "long";

    private static final String ARG_USERID = "user_id";

    private GameType selectedGame = GameType.HANGMAN;


    private double mLat;
    private double mLong;

    private int mUserId;

    public CreateGamePinDialogFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment CreateGamePinDialogFragment.
     */
    // TODO: Rename and change types and number of parameters

    public void setOnGamePinSaveListener(AddPinDialogFragment.OnPinSaveListener listener){
        this.listener = listener;
    }


    public static CreateGamePinDialogFragment newInstance(double lat, double lng, int user_id) {
        CreateGamePinDialogFragment fragment = new CreateGamePinDialogFragment();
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
        return inflater.inflate(R.layout.fragment_create_game_pin_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        final EditText game_pin_title_field = view.findViewById(R.id.create_game_pin_title);
        final EditText game_pin_description_field = view.findViewById(R.id.create_game_pin_description);
        final ChipGroup gameChips = view.findViewById(R.id.game_type_chip_group);
        final View hangmanSection = view.findViewById(R.id.hangman_section);
        final EditText wordField = view.findViewById(R.id.hangman_word_input);
        final CheckBox replayable_checkbox = view.findViewById(R.id.create_game_replayable);

        Button game_pin_cancel_button = view.findViewById(R.id.create_game_cancel_button);
        final Button game_pin_create_button = view.findViewById(R.id.create_game_create_button);

        //one chip per GameType ---- adding a game later will add a chip automatically with this
        for (GameType type : GameType.values()){
            Chip chip = new Chip(requireContext());
            chip.setId(View.generateViewId());
            chip.setText(type.label);
            chip.setCheckable(true);
            chip.setTag(type);
            gameChips.addView(chip);
            if (type == selectedGame){
                chip.setChecked(true);
            }
        }
        showSectionFor(selectedGame, hangmanSection);

        gameChips.setOnCheckedStateChangeListener(new ChipGroup.OnCheckedStateChangeListener(){

            @Override
            public void onCheckedChanged(@NonNull ChipGroup chipGroup, @NonNull List<Integer> list) {
                if (list.isEmpty()){
                    return;
                }
                Chip chip = chipGroup.findViewById(list.get(0));
                selectedGame = (GameType) chip.getTag();
                showSectionFor(selectedGame, hangmanSection);
            }
        });
        
        game_pin_cancel_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        game_pin_create_button.setOnClickListener((new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String title = game_pin_title_field.getText().toString().trim();
                String description = game_pin_description_field.getText().toString().trim();

                JSONObject game_pin_body = new JSONObject();
                try{
                    JSONObject lobby_body = new JSONObject();
                    lobby_body.put("Title", title);
                    game_pin_body.put("Lobby", lobby_body);
                    JSONObject user_body = new JSONObject();
                    user_body.put("id", mUserId);
                    JSONObject note_body = new JSONObject();
                    note_body.put("note", description);
                    note_body.put("user", user_body);

                    game_pin_body.put("PinName", title);
                    game_pin_body.put("Pin_Long", mLong);
                    game_pin_body.put("Pin_Lat", mLat);
                    game_pin_body.put("Duration", 100.0);
                    game_pin_body.put("FilterId", 4);
                    game_pin_body.put("Note", note_body);
                    game_pin_body.put("GameSelect", selectedGame.key); //Game Select
                    game_pin_body.put("Replayable", replayable_checkbox.isChecked()); //Replayable


                    if (selectedGame == GameType.HANGMAN){
                        String word = wordField.getText().toString().trim().toUpperCase();
//                        if(!word.matches("[A-Z]{3,20}")){
//                            //error
//                        }
                        game_pin_body.put(KEY_WORD, word);
                    }


                }catch(JSONException e){
                    Log.e("game_pin_error", e.toString());
                    return;
                }
                game_pin_create_button.setEnabled(false);
                createGamePinObjRequest(game_pin_body, title, game_pin_create_button);

            }
        }));


    }

    public void onDetach(){
        super.onDetach();
        listener = null;
    }

    public void onResume(){
        super.onResume();
        int width = (int) (getResources().getDisplayMetrics().widthPixels * .95);
        if (getDialog() != null && getDialog().getWindow() != null){
            getDialog().getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void showSectionFor(GameType type, View hangmanSection){
        if (type == GameType.HANGMAN){
            hangmanSection.setVisibility(View.VISIBLE);
        }else {
            hangmanSection.setVisibility(View.GONE);
        }
    }


    /**
     *
     * ADD CREATE GAME PIN OBJ REQUEST
     *
     *
     */

    private void createGamePinObjRequest(JSONObject game_body, final String title, final Button create_button){
        Log.d("GAME PIN REQ ----> ", game_body.toString());

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.POST,
                URL_JSON_OBJECT,
                game_body,
                new Response.Listener<JSONObject>() {
                    public void onResponse(JSONObject response) {
                        Log.d("game pin post worked", response.toString());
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
                        String body = "";
                        if (volleyError.networkResponse != null) {
                            status = volleyError.networkResponse.statusCode;
                            if (volleyError.networkResponse.data != null) {
                                body = new String(volleyError.networkResponse.data,
                                        java.nio.charset.StandardCharsets.UTF_8);
                            }
                        }
                        Log.e("Game pin POST", "status=" + status + " body=" + body);
                        create_button.setEnabled(true);
                        if (isAdded()) {
                            android.widget.Toast.makeText(requireContext(),
                                    "Couldn't create game pin (" + status + ")",
                                    android.widget.Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
        VolleySingleton.getInstance(requireContext().getApplicationContext()).addToRequestQueue(req);

    }




}