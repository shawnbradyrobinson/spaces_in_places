package com.example.project1_sd_2;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class PollResults {
    //JSON KEYS -- change this when mar's backend is fully ready

    public static final String KEY_QUESTION = "Question";
    private static final String KEY_OPTIONS = "Options";
    private static final String KEY_ID = "id";

    private static final String KEY_LABEL = "label";

    private static final String KEY_VOTES = "votes";

    private static final String KEY_TOTAL = "totalVotes";

    private static final String KEY_MY_VOTE = "myVote";

    private static final String KEY_CLOSED = "closed";

    public final String question;

    public final List<Integer> optionIds = new ArrayList<Integer>();
    public final List<String> labels = new ArrayList<String>();

    public final List<Integer> votes = new ArrayList<Integer>();

    public int totalVotes = 0;
    public int myVote = -1;
    public boolean closed = false;

    public PollResults(String question){
        this.question = question;
    }



    public static PollResults fromJson(JSONObject json){
        PollResults results = new PollResults(json.optString(KEY_QUESTION, ""));

        int sum = 0;
        JSONArray options = json.optJSONArray(KEY_OPTIONS);
        if(options != null){
            for (int i = 0; i < options.length(); i++){
                JSONObject option = options.optJSONObject(i);
                if (option == null){
                    continue;
                }
                int count = option.optInt(KEY_VOTES, 0);
                results.optionIds.add(option.optInt(KEY_ID, i));
                results.labels.add(option.optString(KEY_LABEL, ""));
                results.votes.add(count);
                sum += count;
            }
        }

        results.totalVotes = json.optInt(KEY_TOTAL, sum);

        if (json.isNull(KEY_MY_VOTE)){
            results.myVote = -1;
        }else{
            results.myVote = json.optInt(KEY_MY_VOTE, -1);
        }
        results.closed = json.optBoolean(KEY_CLOSED, false);
        return results;
    }

}
