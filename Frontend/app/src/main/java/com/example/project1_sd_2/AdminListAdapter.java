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

public class AdminListAdapter extends RecyclerView.Adapter<AdminListAdapter.RowHolder> {

    public interface OnDeleteClickListener {
        void onDeleteClick(JSONObject item);
    }

    private final List<JSONObject> items = new ArrayList<>();
    private String labelKey = "name";
    private final OnDeleteClickListener deleteListener;

    public AdminListAdapter(OnDeleteClickListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    /** Replace the rows and choose which JSON field is shown as the label. */
    public void setItems(List<JSONObject> newItems, String labelKey) {
        this.labelKey = labelKey;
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

        String label = item.optString(labelKey, "(no name)");
        if (item.optJSONObject("Lobby") != null) {
            label += "  [dynamic]";      // only dynamic pins carry a Lobby object
        }

        holder.idView.setText("#" + item.optInt("id", -1));
        holder.labelView.setText(label);
        holder.deleteIcon.setOnClickListener(v -> deleteListener.onDeleteClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class RowHolder extends RecyclerView.ViewHolder {
        final TextView idView, labelView;
        final ImageView deleteIcon;

        RowHolder(@NonNull View itemView) {
            super(itemView);
            idView = itemView.findViewById(R.id.admin_row_id);
            labelView = itemView.findViewById(R.id.admin_row_label);
            deleteIcon = itemView.findViewById(R.id.admin_row_delete);
        }
    }
}