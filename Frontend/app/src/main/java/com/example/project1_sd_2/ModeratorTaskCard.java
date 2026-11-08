package com.example.project1_sd_2;

import android.content.Context;
import android.util.AttributeSet;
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

    public ModeratorTaskCard(Context context, AttributeSet attrs) {
        super(context, attrs);
        //TODO: onClickListener
    }
}
