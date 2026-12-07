package com.example.project1_sd_2;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;

/**
 * Appears on the ModeratorMenuActivity. There is one for each ModeratorTask
 */
public class ModeratorTaskCard extends MaterialCardView {
    //move to view holder
    private TextView taskId;
    private TextView userPostedBy;
    private TextView userReportedBy;
    private TextView timeStamp;
    private TextView reasonForReporting;

    public ModeratorTaskCard(Context context) {
        super(context);
        initialize(context);
    }

    //inflates the card and initializes the views
    private void initialize(Context context) {
        LayoutInflater.from(context).inflate(
                R.layout.card_moderator_task,
                this,
                true
        );

        taskId = findViewById(R.id.mod_task_card_id_text);
        userPostedBy = findViewById(R.id.mod_task_card_posted_text);
        userReportedBy = findViewById(R.id.mod_task_card_reported_user_text);
        timeStamp = findViewById(R.id.mod_task_card_reported_date_text);
        reasonForReporting = findViewById(R.id.mod_task_card_reason_text);
    }

    //TODO: setters for views and data
    public void setTaskIdText(int id, ModeratorTask.ObjectType objectType) {
        taskId.setText(ModeratorTask.objTypeAsString(objectType) + " #" + id);
    }
    //we currently don't keep track of the user who posted or reported flagged content
    public void setUserPostedBy(String user_name){
        userPostedBy.setText("Posted by: " + user_name);
    }
    public void setUserReportedBy(String user_name){
        userReportedBy.setText("Reported by: " + user_name);
    }

    public void setTimeStamp(String date_and_time){
        timeStamp.setText("Received at " + date_and_time);
    }

    public void setReasonForReporting(String reason){
        reasonForReporting.setText("Reason For Reporting: " + reason);
    }
}
