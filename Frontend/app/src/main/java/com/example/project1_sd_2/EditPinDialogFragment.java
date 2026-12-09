package com.example.project1_sd_2;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class EditPinDialogFragment extends BottomSheetDialogFragment {

    /** Listen for this on the MapActivity to refresh the pins after an edit. */
    public static final String RESULT_KEY = "edit_pin_result";

    private static final String ARG_PIN_ID = "pin_id";
    private static final String ARG_PIN_NAME = "pin_name";
    private static final String ARG_ALLOW_EXTEND = "allow_extend";

    private int pinId;
    private String originalName;
    private boolean allowExtend;

    private EditText nameField;
    private EditText hoursField;
    private Button saveButton;

    public static EditPinDialogFragment newInstance(int pinId, String pinName, boolean allowExtend) {
        EditPinDialogFragment fragment = new EditPinDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_PIN_ID, pinId);
        args.putString(ARG_PIN_NAME, pinName);
        args.putBoolean(ARG_ALLOW_EXTEND, allowExtend);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = getArguments();
        if (args != null) {
            pinId = args.getInt(ARG_PIN_ID, -1);
            originalName = args.getString(ARG_PIN_NAME, "");
            allowExtend = args.getBoolean(ARG_ALLOW_EXTEND, false);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_pin_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        nameField = view.findViewById(R.id.edit_pin_name);
        hoursField = view.findViewById(R.id.edit_pin_hours);
        saveButton = view.findViewById(R.id.edit_pin_save_button);
        Button cancelButton = view.findViewById(R.id.edit_pin_cancel_button);

        nameField.setText(originalName);
        hoursField.setVisibility(allowExtend ? View.VISIBLE : View.GONE);

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                save();
            }
        });
    }

    private void save() {
        if (pinId == -1) {
            dismiss();
            return;
        }

        final String newName = nameField.getText().toString().trim();
        if (newName.isEmpty()) {
            nameField.setError("Name can't be empty");
            return;
        }
        // An encoded slash in a URL path is rejected by the server
        if (newName.contains("/")) {
            nameField.setError("Name can't contain '/'");
            return;
        }

        double hours = 0;
        if (allowExtend) {
            String hoursText = hoursField.getText().toString().trim();
            if (!hoursText.isEmpty()) {
                try {
                    hours = Double.parseDouble(hoursText);
                } catch (NumberFormatException e) {
                    hoursField.setError("Enter a number");
                    return;
                }
                if (hours <= 0) {
                    hoursField.setError("Must be more than 0");
                    return;
                }
            }
        }

        boolean nameChanged = !newName.equals(originalName);
        if (!nameChanged && hours == 0) {
            dismiss();   // nothing to do
            return;
        }

        saveButton.setEnabled(false);
        final double extendHours = hours;
        if (nameChanged) {
            patch("/pinName/" + Uri.encode(newName), new Runnable() {
                @Override
                public void run() {
                    extendThenFinish(extendHours);
                }
            });
        } else {
            extendThenFinish(extendHours);
        }
    }

    private void extendThenFinish(double hours) {
        if (hours > 0) {
            patch("/currentTime/offset/" + hours, new Runnable() {
                @Override
                public void run() {
                    finish();
                }
            });
        } else {
            finish();
        }
    }

    private void finish() {
        if (!isAdded()) {
            return;
        }
        Bundle result = new Bundle();
        result.putInt("pin_id", pinId);
        result.putString("pin_name", nameField.getText().toString().trim());   // add this
        getParentFragmentManager().setFragmentResult(RESULT_KEY, result);
        dismiss();
    }

    /** PATCH /pins/{id}{suffix}. The server may reply with an empty body, so use StringRequest. */
    private void patch(String suffix, final Runnable onSuccess) {
        if (!isAdded()) {
            return;
        }
        String url = ApiConfig.BASE_URL + "/pins/" + pinId + suffix;
        final android.content.Context appContext = requireContext().getApplicationContext();

        StringRequest req = new StringRequest(Request.Method.PATCH, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        onSuccess.run();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        int status = error.networkResponse != null
                                ? error.networkResponse.statusCode : -1;
                        Toast.makeText(appContext, "Couldn't save (HTTP " + status + ")",
                                Toast.LENGTH_SHORT).show();
                        if (isAdded()) {
                            saveButton.setEnabled(true);
                        }
                    }
                }) {
            @Override
            public byte[] getBody() {
                return new byte[0];
            }
        };
        req.setRetryPolicy(new DefaultRetryPolicy(10000, 0, 1f));
        VolleySingleton.getInstance(appContext).addToRequestQueue(req);
    }
}