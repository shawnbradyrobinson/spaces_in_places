package com.example.project1_sd_2;

import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Objects;

public class ModeratorMenuActivity extends AppCompatActivity {
    private RecyclerView recycler;
    private ModeratorListAdapter recyclerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_moderator_menu);

        recycler =  findViewById(R.id.mod_task_list_recycler);
        recyclerAdapter = new ModeratorListAdapter(new ArrayList<ModeratorTask>());

        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(recyclerAdapter);

        int filterId = Objects.requireNonNull(getIntent().getExtras()).getInt("filterId");

        requestTasksByFilter(filterId);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /**
     * Requests all ModeratorTasks for this moderator's assigned filter, to be placed in the recycler
     * @param filterId this Moderator's assigned filter
     */
    public void requestTasksByFilter(int filterId) {
        JsonArrayRequest allTasksByFilter = new JsonArrayRequest(
                Request.Method.GET,
                ApiConfig.BASE_URL + "/moderatorTasks/filter/" + filterId,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray jsonArray) {
                        for (int i = 0; i < jsonArray.length(); i++) {
                            try {
                                JSONObject nextTask = jsonArray.getJSONObject(i);
                                recyclerAdapter.addItem(new ModeratorTask(nextTask));
                            } catch (JSONException e) {
                                Log.d("JSONException on GET response for filter tasks", e.toString());
                            }
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.d("Error getting tasks by filter.", volleyError.toString());
                    }
                }
        );

        //TODO: add sort bar and sorting functionality
    }
}