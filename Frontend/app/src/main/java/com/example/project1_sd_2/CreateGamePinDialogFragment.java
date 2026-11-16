package com.example.project1_sd_2;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CreateGamePinDialogFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CreateGamePinDialogFragment extends BottomSheetDialogFragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private AddPinDialogFragment.OnPinSaveListener listener;

    private String URL_JSON_OBJECT = ApiConfig.BASE_URL + "/gamePins";

    private static final String ARG_LAT = "lat";

    private static final String ARG_LONG = "long";

    private static final String ARG_USERID = "user_id";

    private String mLat;
    private String mLong;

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
            mLat = getArguments().getString(ARG_LAT);
            mLong = getArguments().getString(ARG_LONG);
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

        /**
         *
         * createGamePinObjRequest
         *
         * ADD MORE HERE AFTER XML IS FIGURED OUT
         *
         *
         */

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

    /**
     *
     * ADD CREATE GAME PIN OBJ REQUEST
     *
     *
     */




}