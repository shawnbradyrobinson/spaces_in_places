
package com.example.project1_sd_2;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link EditPinDialogFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class EditPinDialogFragment extends BottomSheetDialogFragment {




    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public EditPinDialogFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment EditPinDialogFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static EditPinDialogFragment newInstance(int pinId /*, String pinName, int current_capacity*/) {
        EditPinDialogFragment fragment = new EditPinDialogFragment();

        Bundle args = new Bundle();
        args.putInt("pin_id", pinId);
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
        return inflater.inflate(R.layout.fragment_edit_pin_dialog, container, false);
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        EditText capacity_changed_field = view.findViewById(R.id.edit_pin_capacity_changed);

        RadioGroup edit_pin_base_filter_radio_group = view.findViewById(R.id.edit_pin_base_filter_radio_group);


        Button edit_pin_cancel_button = view.findViewById(R.id.edit_pin_cancel_button);

        Button edit_pin_save_button = view.findViewById(R.id.edit_pin_save_button);


        edit_pin_cancel_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        edit_pin_save_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int checkedId = edit_pin_base_filter_radio_group.getCheckedRadioButtonId();
                int selected_index = -1;

                if (checkedId != -1){
                    View radioButton = edit_pin_base_filter_radio_group.findViewById(checkedId);
                    selected_index = edit_pin_base_filter_radio_group.indexOfChild(radioButton);
                }
                Integer set_capacity = Integer.parseInt((capacity_changed_field.getText().toString()));



            }
        });




    }
}