package com.example.project1_sd_2;

import android.graphics.Bitmap;

public class PhotoObject {
    public final int id;
    public final byte[] data; //this represents what's stored on the server
    public final Bitmap thumbnail;

    public PhotoObject(int id, byte[] data, Bitmap thumbnail){
        this.id = id;
        this.data = data;
        this.thumbnail = thumbnail;
    }
}
