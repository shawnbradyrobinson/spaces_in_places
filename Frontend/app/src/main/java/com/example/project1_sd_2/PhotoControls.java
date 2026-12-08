package com.example.project1_sd_2;

import android.content.Context;
import android.graphics.Bitmap;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import android.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


public class PhotoControls {
    private static final String KEY_ID = "id";
    private static final String KEY_DATA = "Data";
    private static final String KEY_USER = "User";

    private static final String PHOTOS_URL = ApiConfig.BASE_URL + "/photos";
    private static final int THUMBNAIL_SIDE = 256;;

    //Looking online, if we increase Volley's timeout, it should be able to upload the whole thing
    private static final int EXTENDED_TIMEOUT = 20000;


    /**
     *
     *
     *
     * @param <T>
     */
    public interface Callback<T>{
        void onSuccess(T result);
        void onError(String message);
    }


    //GETS every photo a given user owns (by bytes)
    public static void list(Context ctx, int userId, final Callback<JSONArray> callback){
        JsonArrayRequest req = new JsonArrayRequest(
                PHOTOS_URL + "/users/" + userId,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray jsonArray) {
                        callback.onSuccess(jsonArray);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        callback.onError(describe(volleyError));
                    }
                });

                req.setRetryPolicy(new DefaultRetryPolicy(EXTENDED_TIMEOUT, 1, 1f));
                VolleySingleton.getInstance(ctx.getApplicationContext()).addToRequestQueue(req);
    }

    //POSTs one JPEG
    public static void upload(Context ctx, int userId, byte[] JPEG, final Callback<Void> callback){
        final byte[] bodyBytes;
        try {
            JSONObject user = new JSONObject();
            user.put("id", userId);
            JSONObject body = new JSONObject();
            body.put(KEY_DATA, Base64.encodeToString(JPEG, Base64.NO_WRAP));
            body.put(KEY_USER, user);
            bodyBytes = body.toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException e) {
            callback.onError("Couldn't prepare the photo");
            return;
        }

        StringRequest req = new StringRequest(
                Request.Method.POST,
                PHOTOS_URL,
                new Response.Listener<String>(){

                    @Override
                    public void onResponse(String s) {
                        callback.onSuccess(null);
                    }
                },
                new Response.ErrorListener(){

                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        callback.onError(describe(volleyError));
                    }
                }){
            @Override
            public byte[] getBody(){
                return bodyBytes;
            }

            @Override
            public String getBodyContentType(){
                return "application/json; charset=utf-8";
            }
        };
        //we have to change our handling of "retries" so that a POST doesn't do the same photo twice
        req.setRetryPolicy(new DefaultRetryPolicy(EXTENDED_TIMEOUT, 0, 1f));
        VolleySingleton.getInstance(ctx.getApplicationContext()).addToRequestQueue(req);

    }

    public static void delete(Context ctx, int photoId, final Callback<Void> callback){
        StringRequest req = new StringRequest(
                Request.Method.DELETE,
                PHOTOS_URL + "/" + photoId,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String s) {
                        callback.onSuccess(null);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        callback.onError(describe(volleyError));
                    }
                });
        VolleySingleton.getInstance(ctx.getApplicationContext()).addToRequestQueue(req);
    }

    public static List<PhotoObject> parse(JSONArray array){
        List<PhotoObject> photo_objects = new ArrayList<PhotoObject>();
        for (int i = 0; i < array.length(); i++){
            JSONObject json = array.optJSONObject(i);
            if (json == null){
                continue;
            }
            String encoded = json.optString(KEY_DATA, "");
            if (encoded.isEmpty()){
                continue;
            }
            try {
                byte[] data = Base64.decode(encoded, Base64.DEFAULT);
                Bitmap thumbnail = ImageUtilities.decodeBytes(data, THUMBNAIL_SIDE);
                if (thumbnail != null){
                    photo_objects.add(new PhotoObject(json.optInt(KEY_ID, -1), data, thumbnail));
                }
            } catch (IllegalArgumentException e){
                //
            }
        }

        //We'll show the newest first with this Collections.sort
        Collections.sort(photo_objects, new Comparator<PhotoObject>() {
            @Override
            public int compare(PhotoObject a, PhotoObject b) {
                return Integer.compare(b.id, a.id);
            }
        });
        return photo_objects;
    }

    //Looked up a resource on what each of these 404s would mean
    private static String describe(VolleyError error) {
        int status = -1;
        if (error.networkResponse != null) {
            status = error.networkResponse.statusCode;
        }
        if (status == 404) {
            return "Photo not found";
        } else if (status == 413) {
            return "That photo is too large for the server";
        } else if (status == 500) {
            return "Server error (the photo may be too big for the database)";
        }
        return "Request failed (HTTP " + status + ")";
    }








}
