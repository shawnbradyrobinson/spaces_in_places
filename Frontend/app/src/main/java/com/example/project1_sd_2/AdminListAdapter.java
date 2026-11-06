package com.example.project1_sd_2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class AdminListAdapter extends RecyclerView.Adapter<AdminListAdapter.RowHolder> {

    public interface OnItemClickListener {
        void onItemClick(JSONObject item);
    }

    private final List<JSONObject> items = new ArrayList<>();
    private Function<JSONObject, String> labeler;
    private boolean editable = false;

    private final OnItemClickListener deleteListener;
    private final OnItemClickListener editListener;

    public AdminListAdapter(OnItemClickListener deleteListener, OnItemClickListener editListener) {
        this.deleteListener = deleteListener;
        this.editListener = editListener;
    }

    /** Replace the rows, say how to label each one, and whether to show the edit pencil. */
    public void setItems(List<JSONObject> newItems, Function<JSONObject, String> labeler, boolean editable) {
        this.labeler = labeler;
        this.editable = editable;
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_row, parent, false);
        return new RowHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder, int position) {
        final JSONObject item = items.get(position);

        holder.idView.setText("#" + item.optInt("id", -1));
        holder.labelView.setText(labeler.apply(item));

        if (editable) {
            holder.editIcon.setVisibility(View.VISIBLE);
        } else {
            holder.editIcon.setVisibility(View.GONE);
        }

        holder.editIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editListener.onItemClick(item);
            }
        });
        holder.deleteIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteListener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class RowHolder extends RecyclerView.ViewHolder {
        final TextView idView, labelView;
        final ImageView editIcon, deleteIcon;

        RowHolder(@NonNull View itemView) {
            super(itemView);
            idView = itemView.findViewById(R.id.admin_row_id);
            labelView = itemView.findViewById(R.id.admin_row_label);
            editIcon = itemView.findViewById(R.id.admin_row_edit);
            deleteIcon = itemView.findViewById(R.id.admin_row_delete);
        }
    }
}