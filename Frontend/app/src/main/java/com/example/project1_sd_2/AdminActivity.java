package com.example.project1_sd_2;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private static final String USER_JSON_URL = ApiConfig.BASE_URL + "/users";
    private static final String PIN_JSON_URL = ApiConfig.BASE_URL + "/pins";

    private static final int TAB_USERS = 0;
    private static final int TAB_PINS = 1;

    private AdminListAdapter adapter;
    private TextView statusView;
    private int currentTab = TAB_USERS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);

        statusView = findViewById(R.id.admin_status);
        RecyclerView list = findViewById(R.id.admin_list);
        TabLayout tabs = findViewById(R.id.admin_tabs);
        Button goBack = findViewById(R.id.admin_goback_button);

        adapter = new AdminListAdapter(this::confirmDelete);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        goBack.setOnClickListener(v -> finish());

        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                loadCurrentTab();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                loadCurrentTab();   // tapping the active tab = refresh
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loadCurrentTab();
    }

    /** GETs the list for whichever tab is selected and shows it. */
    private void loadCurrentTab() {
        final int requestedTab = currentTab;
        final boolean users = requestedTab == TAB_USERS;
        final String url = users ? USER_JSON_URL : PIN_JSON_URL;
        final String labelKey = users ? "name" : "PinName";

        statusView.setVisibility(View.VISIBLE);
        statusView.setText("Loading...");
        adapter.setItems(new ArrayList<>(), labelKey);   // clear the other tab's rows right away

        JsonArrayRequest req = new JsonArrayRequest(
                url,
                (JSONArray response) -> {
                    if (requestedTab != currentTab) {
                        return;     // user switched tabs while this was loading
                    }

                    List<JSONObject> items = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        JSONObject o = response.optJSONObject(i);
                        if (o != null) {
                            items.add(o);
                        }
                    }
                    Collections.sort(items, (a, b) -> Integer.compare(a.optInt("id"), b.optInt("id")));

                    adapter.setItems(items, labelKey);
                    if (items.isEmpty()) {
                        statusView.setText("Nothing here yet.");
                    } else {
                        statusView.setVisibility(View.GONE);
                    }
                },
                error -> {
                    Log.e("Admin load", url + " -> " + error);
                    if (requestedTab == currentTab) {
                        statusView.setText("Couldn't load: " + error);
                    }
                });

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);
    }

    /** The two-step "are you sure" popup, now naming exactly what's about to go. */
    private void confirmDelete(JSONObject item) {
        final int id = item.optInt("id", -1);
        if (id == -1) {
            return;
        }

        final boolean users = currentTab == TAB_USERS;
        String label = item.optString(users ? "name" : "PinName", "#" + id);
        final String baseUrl = users ? USER_JSON_URL : PIN_JSON_URL;

        new MaterialAlertDialogBuilder(this)
                .setTitle("HEY!!!!")
                .setMessage("Really delete " + (users ? "user" : "pin") + " \"" + label
                        + "\" (id " + id + ")? This can't be undone.")
                .setPositiveButton("Oh, yeah. I'm sure.", (dialog, which) -> deleteItem(baseUrl, id))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteItem(String baseUrl, int id) {
        String url = baseUrl + "/" + id;
        Log.d("Admin delete URL", url);

        StringRequest req = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Log.d("Admin delete response", response);
                    // Their controllers return a failure string with HTTP 200, so check the body
                    if (response != null && response.contains("failure")) {
                        Toast.makeText(this, "Server refused: " + response, Toast.LENGTH_LONG).show();
                    }
                    loadCurrentTab();   // refetch so the list matches the server
                },
                error -> {
                    Log.e("Admin delete error", error.toString());
                    Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                });

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);
    }
}