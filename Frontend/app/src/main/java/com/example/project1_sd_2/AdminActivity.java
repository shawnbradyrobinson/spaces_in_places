package com.example.project1_sd_2;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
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
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class AdminActivity extends AppCompatActivity {

    private static final String USER_JSON_URL = ApiConfig.BASE_URL + "/users";
    private static final String PIN_JSON_URL = ApiConfig.BASE_URL + "/pins";

    private static final String SUBFILTER_JSON_URL = ApiConfig.BASE_URL + "/subFilter";

    private static final int TAB_USERS = 0;
    private static final int TAB_PINS = 1;
    private static final int TAB_SUBFILTERS = 2;

    private static final String[] BASE_FILTERS = {"Sports", "School", "Hobbies", "Social"};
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

        AdminListAdapter.OnItemClickListener deleteClickListener = new AdminListAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(JSONObject item) {
                confirmDelete(item);
            }
        };
        AdminListAdapter.OnItemClickListener editClickListener = new AdminListAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(JSONObject item) {
                editSubfilter(item);
            }
        };

        // The adapter has to be created before anything calls adapter.setItems(...)
        adapter = new AdminListAdapter(deleteClickListener, editClickListener);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        goBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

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

    private String urlForTab(int tab) {
        if (tab == TAB_USERS) {
            return USER_JSON_URL;
        } else if (tab == TAB_PINS) {
            return PIN_JSON_URL;
        } else if (tab == TAB_SUBFILTERS) {
            return SUBFILTER_JSON_URL;
        } else {
            return USER_JSON_URL;
        }
    }

    private String listUrlForTab(int tab){
        if (tab == TAB_SUBFILTERS){
            return SUBFILTER_JSON_URL + "/all";
        }else {
            return urlForTab(tab);
        }
    }


    private String nameKeyForTab(int tab) {
        if (tab == TAB_PINS) {
            return "PinName";
        } else {
            return "name";
        }
    }

    private String nounForTab(int tab) {
        if (tab == TAB_USERS) {
            return "user";
        } else if (tab == TAB_PINS) {
            return "pin";
        } else if (tab == TAB_SUBFILTERS) {
            return "Sub Filter";
        } else {
            return "huh?";
        }
    }

    /** How each row's text is built for a tab. */
    private Function<JSONObject, String> labelerForTab(int tab) {
        if (tab == TAB_USERS) {
            return new Function<JSONObject, String>() {
                @Override
                public String apply(JSONObject object) {
                    return object.optString("name", "fallbacknoname");
                }
            };
        } else if (tab == TAB_PINS) {
            return new Function<JSONObject, String>() {
                @Override
                public String apply(JSONObject object) {
                    String label = object.optString("PinName", "fallback_noname");
                    //only dynamicPins have the lobby object
                    if (object.optJSONObject("Lobby") != null) {
                        label = label + " !!DYNAMIC";
                    }
                    return label;
                }
            };
        } else {
            //if we add more tabs, this else will get changed to an else if for subfilters
            return new Function<JSONObject, String>() {
                @Override
                public String apply(JSONObject object) {
                    String label = object.optString("name", "fallback_noname_");
                    int basenum = object.optInt("baseId", -1);
                    if (basenum >= 0 && basenum < BASE_FILTERS.length) {
                        label = label + " >> " + BASE_FILTERS[basenum];
                    }
                    return label;
                }
            };
        }
    }

    /** GETs the list for whichever tab is selected and shows it. */
    private void loadCurrentTab() {
        final int requestedTab = currentTab;
        final String url = listUrlForTab(requestedTab);
        final Function<JSONObject, String> labeler = labelerForTab(requestedTab);
        final boolean editable = requestedTab == TAB_SUBFILTERS;

        statusView.setVisibility(View.VISIBLE);
        statusView.setText("Loading...");
        adapter.setItems(new ArrayList<JSONObject>(), labeler, editable);   // clear the previous tab's rows

        JsonArrayRequest req = new JsonArrayRequest(
                url,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        if (requestedTab != currentTab) {
                            //this probably means the user switched tabs while it was still loading
                            return;
                        }

                        List<JSONObject> items = new ArrayList<JSONObject>();
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject object = response.optJSONObject(i);
                            if (object != null) {
                                items.add(object);
                            }
                        }

                        //Sort rows by id -- lowest to highest
                        Collections.sort(items, new Comparator<JSONObject>() {
                            @Override
                            public int compare(JSONObject a, JSONObject b) {
                                return Integer.compare(a.optInt("id"), b.optInt("id"));
                            }
                        });

                        adapter.setItems(items, labeler, editable);

                        if (items.isEmpty()) {
                            statusView.setText("Nothing here ... total ghost town.");
                        } else {
                            statusView.setVisibility(View.GONE);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Admin load", url + " -> " + error);
                        if (requestedTab == currentTab) {
                            statusView.setText("Couldn't load: " + error);
                        }
                    }
                });

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);
    }

    private void confirmDelete(JSONObject item) {
        final int id = item.optInt("id", -1);
        if (id == -1) {
            return;
        }

        final int tab = currentTab;

        String name = item.optString(nameKeyForTab(tab), "#" + id);
        final String baseUrl = urlForTab(tab);

        new MaterialAlertDialogBuilder(this)
                .setTitle("HEY!!!")
                .setMessage("Really delete " + nounForTab(tab) + " \"" + name + "\" (id " + id
                        + ")? This can't be undone.")
                .setPositiveButton("oh yeah, I'm sure", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteItem(baseUrl, id);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteItem(String baserUrl, int id) {
        String url = baserUrl + "/" + id;
        Log.d("ADMIN DELETE URL _______ ", url);

        StringRequest req = new StringRequest(
                Request.Method.DELETE,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String s) {
                        Log.d("admin delete response", String.valueOf(s));
                        // Some backend controllers answer "failure" with a normal 200 status
                        if (s != null && s.contains("failure")) {
                            Toast.makeText(AdminActivity.this, "Server refused: " + s, Toast.LENGTH_LONG).show();
                        }
                        loadCurrentTab();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        int status = -1;
                        if (volleyError.networkResponse != null) {
                            status = volleyError.networkResponse.statusCode;
                        }
                        Log.e("admin delete error", "status=" + status + " " + volleyError);
                        Toast.makeText(AdminActivity.this, "Delete failed (" + status + ")", Toast.LENGTH_SHORT).show();
                    }
                });
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);
    }

    private void editSubfilter(final JSONObject item) {
        final int id = item.optInt("id", -1);
        if (id == -1) {
            return;
        }

        final EditText input = new EditText(this);
        input.setText(item.optString("name", ""));
        input.setSelection(input.getText().length());
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(30)});

        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        FrameLayout container = new FrameLayout(this);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(input);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Rename subfilter")
                .setView(container)
                .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String newName = input.getText().toString().trim();
                        if (newName.isEmpty() || newName.equals(item.optString("name", ""))) {
                            return;     // nothing to change
                        }
                        putSubfilterName(item, id, newName);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void putSubfilterName(JSONObject item, int id, String newName) {
        // Start from the full object so a full-replace PUT can't blank baseId or anything else
        JSONObject builtBody;
        try {
            builtBody = new JSONObject(item.toString());
            builtBody.put("name", newName);
        } catch (JSONException e) {
            Log.e("Admin edit", e.toString());
            return;
        }
        final JSONObject body = builtBody;

        String url = SUBFILTER_JSON_URL + "/" + id;
        Log.d("Admin edit", url + " body=" + body);

        // StringRequest so an empty response body isn't treated as a parse error
        StringRequest req = new StringRequest(
                Request.Method.PUT,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("Admin edit response", String.valueOf(response));
                        if (response != null && response.contains("failure")) {
                            Toast.makeText(AdminActivity.this, "Server refused: " + response, Toast.LENGTH_LONG).show();
                        }
                        loadCurrentTab();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        int status = -1;
                        if (error.networkResponse != null) {
                            status = error.networkResponse.statusCode;
                        }
                        Log.e("Admin edit error", "status=" + status + " " + error);
                        Toast.makeText(AdminActivity.this, "Rename failed (" + status + ")", Toast.LENGTH_SHORT).show();
                    }
                }) {

            // These two overrides make the request carry our JSON as its body
            @Override
            public byte[] getBody() {
                return body.toString().getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);
    }
    //TODO: allow Admin to mod/unmod users (create/delete mods)
}