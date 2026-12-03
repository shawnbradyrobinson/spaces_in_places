package com.example.project1_sd_2;

import android.graphics.Typeface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link PollDialogFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class PollDialogFragment extends BottomSheetDialogFragment {

    private static final String ARG_PIN_ID = "pin_id";
    private static final String ARG_USER_ID = "user_id";
    private static final String ARG_AUTHOR = "is_author";
    private static final String ARG_QUESTION = "question";

    private int pinId;
    private int userId;
    private boolean isAuthor;
    private String question;

    private TextView statusView;
    private LinearLayout container;







    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public PollDialogFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment PollDialogFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static PollDialogFragment newInstance(int pinId, int userId, boolean isAuthor, String question) {
        PollDialogFragment fragment = new PollDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_PIN_ID, pinId);
        args.putInt(ARG_USER_ID, userId);
        args.putBoolean(ARG_AUTHOR, isAuthor);
        args.putString(ARG_QUESTION, question);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            pinId = getArguments().getInt(ARG_PIN_ID);
            userId = getArguments().getInt(ARG_USER_ID);
            isAuthor = getArguments().getBoolean(ARG_AUTHOR);
            question = getArguments().getString(ARG_QUESTION, "");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_poll_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        TextView questionView = view.findViewById(R.id.poll_dialog_question);
        statusView = view.findViewById(R.id.poll_dialog_status);
        container = view.findViewById(R.id.poll_dialog_container);
        Button closeButton = view.findViewById(R.id.poll_dialog_close_button);

        questionView.setText(question);
        statusView.setText("Loading...");

        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        load();
    }

    private void load(){
        PollControls.getResults(requireContext().getApplicationContext(), pinId, userId, new PollControls.Callback<PollResults>(){
            @Override
            public void onSuccess(PollResults results){
                if (isAdded()){
                    render(results);
                }
            }

            @Override
            public void OnError(String message){
                if (isAdded()){
                    statusView.setText(message);
                }
            }


        });
    }

    private void render(PollResults results){
        container.removeAllViews();

        boolean canVote = !isAuthor && results.myVote == -1 && !results.closed;
        if(canVote){
            statusView.setText("choose carefully! you can only vote once");
            showVoting(results);
        }else{
            String summary = results.totalVotes + "vote(s)";
            if (results.closed){
                summary += " - poll closed";
            } else if(isAuthor){
                summary += " - you can't vote on your own poll, silly goose";
            }
            statusView.setText(summary);
            showResults(results);
        }
    }

    private void showVoting(PollResults results){
        for (int i = 0; i < results.optionIds.size(); i++){
            final int optionId = results.optionIds.get(i);

            Button optionButton = new Button(requireContext());
            optionButton.setText(results.labels.get(i));
            optionButton.setAllCaps(false);
            optionButton.setOnClickListener(new View.OnClickListener(){

                @Override
                public void onClick(View v) {
                    submitVote(optionId);
                }
            });

            LinearLayout.LayoutParams layout_params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            layout_params.bottomMargin = dp(8);
            container.addView(optionButton, layout_params);

        }
    }

    private void showResults(PollResults results){
        for (int i=0; i < results.optionIds.size(); i++){
            View row = getLayoutInflater().inflate(R.layout.item_poll_bar, container, false);
            TextView labelView = row.findViewById(R.id.poll_bar_label);
            TextView countView = row.findViewById(R.id.poll_bar_count);
            ProgressBar bar = row.findViewById(R.id.poll_bar_progress);

            int votes = results.votes.get(i);
            int percent = 0;
            if (results.totalVotes > 0){
                percent = Math.round(100f * votes / results.totalVotes);
            }

            String label = results.labels.get(i);
            if (results.optionIds.get(i) == results.myVote){
                label = label + " (your vote)";
                labelView.setTypeface(null, Typeface.BOLD);
            }
            labelView.setText(label);
            countView.setText(percent +"%");
            bar.setProgress(percent);

            container.addView(row);
        }
    }

    private void submitVote(int optionId){
        //apparently this will help avoid double taps
        for (int i = 0; i < container.getChildCount(); i++){
            container.getChildAt(i).setEnabled(false);
        }

        statusView.setText("sending vote!");

        PollControls.vote(requireContext().getApplicationContext(), pinId, userId, optionId,
                new PollControls.Callback<PollResults>(){
                    @Override
                    public void onSuccess(PollResults results){
                        if (isAdded()){
                            render(results);
                        }
                    }

                    @Override
                    public void OnError(String message) {
                        if(isAdded()){
                        load(); //resync with server!
                        }
                    }
                });
    }

    private int dp(int value){
        return (int) (value * getResources().getDisplayMetrics().density);
    }


}