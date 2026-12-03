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

    //TODO: setters and getters for views and data
}
