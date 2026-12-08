package com.example.project1_sd_2;

import android.provider.ContactsContract;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PhotoGridAdapter extends RecyclerView.Adapter<PhotoGridAdapter.Holder>{

    public interface OnPhotoClickListener{
        void onPhotoClick(PhotoObject photo_object);
    }

    static class Holder extends RecyclerView.ViewHolder {
        Holder(@NonNull View item_view){
            super(item_view);
        }
    }

    private final List<PhotoObject> photo_objects = new ArrayList<PhotoObject>();
    private final OnPhotoClickListener listener;
    private final int span;

    public PhotoGridAdapter(int span, OnPhotoClickListener listener){
        this.span = span;
        this.listener = listener;
    }


    public void setItems(List<PhotoObject> new_photos){
        photo_objects.clear();
        photo_objects.addAll(new_photos);
        notifyDataSetChanged(); //if I don't add this here it doesn't work right
    }



    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        float density = parent.getResources().getDisplayMetrics().density;
        int size = parent.getResources().getDisplayMetrics().widthPixels / span;
        int pad = (int) (2 * density);

        ImageView image_view = new ImageView(parent.getContext());
        image_view.setLayoutParams(new RecyclerView.LayoutParams(size, size));
        image_view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image_view.setPadding(pad, pad, pad, pad); //equal on all sides
        image_view.setContentDescription("it's a photo!");
        return new Holder(image_view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position){
        final PhotoObject photo_object = photo_objects.get(position);
        ((ImageView) holder.item_view).setImageBitmap(photo_object.thumbnail);
        holder.item_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onPhotoClick(photo_object);
            }
        });
    }

    @Override
    public int getItemCount(){
        return photo_objects.size();
    }
}
