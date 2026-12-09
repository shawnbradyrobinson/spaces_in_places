package com.example.project1_sd_2;

import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * This is the adapter for the ModeratorMenu's Recycler
 */
public class ModeratorListAdapter extends RecyclerView.Adapter<ModeratorListAdapter.ModeratorViewHolder> {

    /**
     * The ArrayList of ModeratorTask objects
     */
    private ArrayList<ModeratorTask> taskList;

    /**
     * Constructor
     * @param list the collection of ModeratorTasks
     */
    public ModeratorListAdapter(ArrayList<ModeratorTask> list){
        taskList = list;
    }

    /**
     * View Holder
     */
    public static class ModeratorViewHolder extends RecyclerView.ViewHolder {

        ModeratorTaskCard taskCard;

        public ModeratorViewHolder(@NonNull View itemView) {
            super(itemView);
            taskCard = (ModeratorTaskCard) itemView;
        }

        public ModeratorTaskCard taskCard() { return taskCard; }
    }

    @NonNull
    @Override
    public ModeratorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        ModeratorTaskCard taskCard = new ModeratorTaskCard(parent.getContext());
        return new ModeratorViewHolder(taskCard);
    }

    @Override
    public void onBindViewHolder(@NonNull ModeratorViewHolder holder, int position) {

        ModeratorTask task = taskList.get(position);
        ModeratorTaskCard card = holder.taskCard();
        card.setTaskIdText(task.getTaskId(), task.getObjectType());
        //card.setUserPostedBy(task.getUserPostedBy());
        //card.setUserReportedBy(task.getUserReportedBy());
        card.setTimeStamp(task.getTimeStamp());
        //card.setReasonForReporting(task.getReason());
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //TODO: reroute (intent) to the note/chat that was reported,
                //      showing buttons to ignore (just delete the task) or
                //      delete (delete the task and the note)
                //TODO: send notifications to both users detailing that their
                //      post was flagged or that their report was looked at
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    /**
     * Adds a task to the recycler
     * @param task the ModeratorTask being added
     */
    public void addItem(ModeratorTask task) {
        int pos = taskList.size();
        taskList.add(task);
        notifyItemInserted(pos);
    }

    /**
     * Adds multiple tasks to the recycler
     * @param tasks the list of tasks being added all at once
     */
    public void addItems(List<ModeratorTask> tasks) {
        int pos = taskList.size();
        taskList.addAll(tasks);
        notifyItemRangeInserted(pos, tasks.size());
    }
}
