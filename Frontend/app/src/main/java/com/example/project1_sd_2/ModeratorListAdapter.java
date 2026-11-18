package com.example.project1_sd_2;

import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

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
    }

    @NonNull
    @Override
    public ModeratorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        ModeratorTaskCard taskCard = new ModeratorTaskCard(parent.getContext(),null);
        return new ModeratorViewHolder(taskCard);
    }

    @Override
    public void onBindViewHolder(@NonNull ModeratorViewHolder holder, int position) {

        ModeratorTask task = taskList.get(position);

        
    }

    @Override
    public int getItemCount() {
        return 0;
    }
}
