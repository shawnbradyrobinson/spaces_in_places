package com.example.project1_sd_2;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class PollControls {
    //true = fake data with no server -- false will be once Mar is ready

    public static final boolean SAMPLE_DATA = false;

    public static final String POLL_URL = ApiConfig.BASE_URL + "/pollpins";

    public interface Callback<T>{
        void onSuccess(T result);
        void OnError(String message);
    }

    // ----- REAL DATA STUFF
    public static void getResults(Context ctx, int pinId, int userId, final Callback<PollResults> callback){
        if (SAMPLE_DATA){
            callback.onSuccess(sampleResults(pinId, userId));
            return;
        }

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.GET,
                POLL_URL + "/" + pinId + "/results?userId=" + userId,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response){
                        callback.onSuccess(PollResults.fromJson(response));
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        callback.OnError(describe(volleyError));
                    }
                });
        VolleySingleton.getInstance(ctx.getApplicationContext()).addToRequestQueue(req);
    }

    /**
     * Send the vote, then re-read the results so the caller gets fresh ones
     *
     */

    public static void vote(final Context ctx, final int pinId, final int userId, int optionId, final Callback<PollResults> callback){
        if (SAMPLE_DATA){
            applySampleVote(pinId, userId, optionId);
            callback.onSuccess(sampleResults(pinId, userId));
            return;
        }

        StringRequest req = new StringRequest(
                Request.Method.POST,
                POLL_URL + "/" + pinId + "/vote/" + userId + "/" + optionId,
                new Response.Listener<String>(){
                    @Override
                    public void onResponse(String response){
                        getResults(ctx, pinId, userId, callback);
                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError error){
                        callback.OnError(describe(error));
                    }
                }){
            @Override
            public byte[] getBody(){
                return new byte[0];
            }
        };
        VolleySingleton.getInstance(ctx.getApplicationContext()).addToRequestQueue(req);
    }

    //adding hours for EDIT PURPOSES
    public static void extendDuration(Context ctx, int pinId, double hours, final Callback<Void> callback){
        if(SAMPLE_DATA){
            callback.onSuccess(null);
            return;
        }

        StringRequest req = new StringRequest(
                Request.Method.PATCH,
                POLL_URL + "/" + pinId + "/duration/" + hours,
                new Response.Listener<String>(){
                    @Override
                    public void onResponse(String response){
                        callback.onSuccess(null);
                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError error){
                        callback.OnError(describe(error));
                    }
                }){
            @Override
            public byte[] getBody(){
                return new byte[0];
            }
        };
        VolleySingleton.getInstance(ctx.getApplicationContext()).addToRequestQueue(req);
    }

    //in case this has bugs, hopefully this makes it easier to figure otu what they are
    private static String describe(VolleyError error){
        int status = -1;
        if (error.networkResponse != null){
            status = error.networkResponse.statusCode;
        }
        if (status == 409){
            return "already voted or poll is closed";
        }else if (status == 403){
            return "Not allowed";
        }else if (status == 404){
            return "poll not found";
        }
        return "Request failed " + status;
    }






    // ---- SAMPLE DATA STUFF
    private static final String[] SAMPLE_LABELS = {"Pizza", "Tacos", "Lasagna", "Burger"};
    private static final Map<Integer, int[]> sampleCounts = new HashMap<Integer, int[]>();
    private static final Map<String, Integer> sampleMyVotes = new HashMap<String, Integer>();

    private static PollResults sampleResults(int pinId, int userId){
        int[] counts = sampleCounts.get(pinId);
        if (counts == null){
            counts = new int[]{5,3,2,0};
            sampleCounts.put(pinId, counts);
        }

        PollResults results = new PollResults("Sample poll");
        int total = 0;
        for (int i = 0; i < SAMPLE_LABELS.length; i++){
            results.optionIds.add(i);
            results.labels.add(SAMPLE_LABELS[i]);
            results.votes.add(counts[i]);
            total += counts[i];
        }
        results.totalVotes = total;

        Integer mine = sampleMyVotes.get(pinId + ":" + userId);
        if (mine == null){
            results.myVote = -1;
        }else{
            results.myVote = mine;
        }
        results.closed = false;
        return results;
    }

    private static void applySampleVote(int pinId, int userId, int optionId){
        //make sure counts exist
        sampleResults(pinId, userId);
        String key = pinId + ":" + userId;
        if (sampleMyVotes.containsKey(key)){
            return;
        }
        sampleCounts.get(pinId)[optionId]++;
        sampleMyVotes.put(key, optionId);
    }
}
