package com.example.project1_sd_2;

import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.FragmentActivity;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONObject;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.infowindow.InfoWindow;

import java.util.Optional;

public class PollPinInfoWindow extends InfoWindow {
    private static final String[] EXTEND_LABELS = {"+1 hour", "+6 hours", "+24 hours", "+3 days"};
    private static final double[] EXTEND_HOURS = {1.0,6.0,24.0,72.0};

    private final int userId;

    public PollPinInfoWindow(MapView mapView, int userId){
        super(R.layout.poll_pin, mapView);
        this.userId = userId;
    }
    @Override
    public void onOpen(Object item){
        final Marker marker = (Marker) item;
        final JSONObject pin = (JSONObject) marker.getRelatedObject();
        final int pinId = pin.optInt("id", -1);
        final String question = pin.optString(PollResults.KEY_QUESTION, pin.optString("PinName", "Poll"));
        final boolean isAuthor = PinUtilities.creatorIdOf(pin) == userId;

        View view = getView();
        TextView questionView = view.findViewById(R.id.poll_pin_question_text);
        final TextView summaryView = view.findViewById(R.id.poll_pin_summary_text);
        ImageView editIcon = view.findViewById(R.id.poll_pin_editIcon);
        ImageView deleteIcon = view.findViewById(R.id.poll_pin_deleteIcon);
        final Button mainButton = view.findViewById(R.id.poll_pin_main_button);
        Button cancelButton = view.findViewById(R.id.poll_pin_cancel_button);


        questionView.setText(question);
        summaryView.setText("Loading votes...");
        mainButton.setEnabled(false);
        if (isAuthor){
            mainButton.setText("View results");
            editIcon.setVisibility(View.VISIBLE);
            deleteIcon.setVisibility(View.VISIBLE);
        }else{
            mainButton.setText("Vote");
            editIcon.setVisibility(View.GONE);
            deleteIcon.setVisibility(View.GONE);
        }

        //Decide the main button label based on live results
        PollControls.getResults(getMapView().getContext().getApplicationContext(), pinId, userId,
                new PollControls.Callback<PollResults>() {
                    @Override
                    public void onSuccess(PollResults results) {
                        if (!isOpen()){
                            return;
                        }
                        String summary = results.totalVotes + "vote(s)";
                        if(results.closed){
                            summary += " - closed";
                        }
                        summaryView.setText(summary);

                        //three steps to determining if you can vote or not
                        boolean canVote = !isAuthor && results.myVote == -1 && !results.closed;
                        if (canVote){
                            mainButton.setText("Vote");
                        }else{
                            mainButton.setText("View results");
                        }
                        mainButton.setEnabled(true);

                    }

                    @Override
                    public void OnError(String message) {
                        if (!isOpen()){
                            return;
                        }
                        summaryView.setText("Couldn't load votes");
                        mainButton.setEnabled(true);
                    }
                });


        mainButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Context ctx = getMapView().getContext();
                if (ctx instanceof FragmentActivity && pinId != -1){
                    FragmentActivity activity = (FragmentActivity) ctx;
                    PollDialogFragment.newInstance(pinId, userId, isAuthor, question).show(activity.getSupportFragmentManager(), "PollDialogFragment");
                }
                close();
            }
        });


        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                close();
            }
        });

        //edit is for the author only!
        editIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showExtendDialog(pinId);
            }
        });

        deleteIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pinId == -1){
                    return;
                }


                StringRequest deleteReq = new StringRequest(
                        Request.Method.DELETE,
                        ApiConfig.BASE_URL + "/pins/" + pinId,
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String s) {
                                MapView mapView = getMapView();
                                mapView.getOverlays().remove(marker);
                                mapView.invalidate();
                                close();
                            }
                        },
                        new Response.ErrorListener(){

                            @Override
                            public void onErrorResponse(VolleyError volleyError) {
                                Log.e("Poll delete", volleyError.toString());
                                int status = -1;
                                if (volleyError.networkResponse != null){
                                    status = volleyError.networkResponse.statusCode;
                                }
                            }
                        });
                VolleySingleton.getInstance(getMapView().getContext().getApplicationContext()).addToRequestQueue(deleteReq);
            }
        });
    }

    @Override
    public void onClose(){

    }

    private void showExtendDialog(final int pinId){
        Context ctx = getMapView().getContext();
        new MaterialAlertDialogBuilder(ctx).setTitle("Extend poll by...").setItems(EXTEND_LABELS, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                PollControls.extendDuration(
                        getMapView().getContext().getApplicationContext(), pinId, EXTEND_HOURS[which],
                        new PollControls.Callback<Void>() {
                            @Override
                            public void onSuccess(Void result) {

                            }

                            @Override
                            public void OnError(String message) {

                            }
                        }
                );
            }
        }).setNegativeButton("Cancel", null).show();
    }




}
