package com.example.project1_sd_2;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class HangmanActivity extends AppCompatActivity {

    public static final String EXTRA_PIN_ID = "extra_pin_id";
    public static final String EXTRA_USER_ID = "extra_user_id";
    public static final String EXTRA_TITLE = "extra_title";

    private static final int MAX_WRONG = 6;

    private static final String[] KEY_ROWS = {"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"};

    private int pinId;
    private int userId;


    private String word = null; //null until the backend gives it to us
    private final Set<Character> guessed = new HashSet<Character>();
    private int wrongCount = 0;
    private boolean gameOver = false;
    private boolean lost = false;
    private boolean resultReported = false;

    private HangmanView drawing;
    private TextView wordView;
    private TextView statusView;
    private Button doneButton;
    private LinearLayout keyboard;
    private final Map<Character, Button> keyButtons = new HashMap<Character, Button>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_hangman);

        pinId = getIntent().getIntExtra(EXTRA_PIN_ID, -1);
        userId = getIntent().getIntExtra(EXTRA_USER_ID, -1);
        String title = getIntent().getStringExtra(EXTRA_TITLE);

        if (pinId == -1 || userId == -1){
            Log.d("hangman error", "error");
            finish();
            return;
        }

        TextView titleView = findViewById(R.id.hangman_title);
        drawing = findViewById(R.id.hangman_drawing);
        wordView = findViewById(R.id.hangman_word);
        statusView = findViewById(R.id.hangman_status);
        keyboard = findViewById(R.id.hangman_keyboard);
        doneButton = findViewById(R.id.hangman_done_button);

        if (title != null){
            titleView.setText(title);
        } else {
            titleView.setText("Hangman");
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        doneButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (word == null || gameOver){
                    finish(); // nothing started, or already finished: just leave
                }else{
                    confirmQuit();
                }
            }
        });

        buildKeyboard();
        setKeyboardEnabled(false);
        loadWord();

    }
    /**
     *
     * LOADING
     *
     *
     */

    private void loadWord(){
        statusView.setText("Loading word...");

        StringRequest word_req = new StringRequest(
                Request.Method.GET,
                ApiConfig.BASE_URL + "/gamePins/stringData/" + pinId,
                new Response.Listener<String>(){

                    @Override
                    public void onResponse(String response) {
                        String cleaned = "";
                        if (response != null){
                            cleaned = response.replace("\"", "").trim().toUpperCase();
                        }

                        if (!cleaned.matches("[A-z]{1,30}")){
                            statusView.setText("This game doesn't have a playable word.");
                            doneButton.setVisibility(View.VISIBLE);
                            return;
                        }
                        word = cleaned;
                        startGame();
                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError error){
                        Log.e("Hangman word", error.toString());
                        statusView.setText("Couldn't load!!!!");
                        doneButton.setVisibility(View.VISIBLE);
                    }
                });

            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(word_req);
    }

    private void startGame(){
        drawing.setWrongCount(0);
        updateWordDisplay();
        updateStatus();
        setKeyboardEnabled(true);
    }

    private void buildKeyboard(){
        for (String row: KEY_ROWS){
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setGravity(android.view.Gravity.CENTER);
            rowLayout.setWeightSum(10f);
            keyboard.addView(rowLayout, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));

            for (int i=0; i < row.length(); i++){
                final char letter = row.charAt(i);
                Button key = new Button(this);
                key.setText(String.valueOf(letter));
                key.setMinWidth(0);
                key.setMinimumWidth(0);
                key.setPadding(0, 0,0, 0);
                key.setOnClickListener(new View.OnClickListener(){

                    @Override
                    public void onClick(View v) {
                        guess(letter);
                    }
                });

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(46), 1f);
                lp.setMargins(dp(2), dp(2), dp(2), dp(2));
                rowLayout.addView(key, lp);
                keyButtons.put(letter, key);
            }
        }
    }

    private void setKeyboardEnabled(boolean enabled){
        for (Button key : keyButtons.values()){
            key.setEnabled(enabled);
        }
    }

    private int dp(int value){
        return (int) (value * getResources().getDisplayMetrics().density);
    }


    private void guess(char letter){
        if (word == null || gameOver || guessed.contains(letter)){
            return;
        }

        guessed.add(letter);
        keyButtons.get(letter).setEnabled(false);

        if (word.indexOf(letter) < 0){
            wrongCount++;
            drawing.setWrongCount(wrongCount);
        }

        if (isWon()){
            endGame(true);
        }else if(wrongCount >= MAX_WRONG){
            endGame(false);
        }

        updateWordDisplay();
        updateStatus();

    }

    private boolean isWon(){
        for (int i = 0; i < word.length(); i++){
            if (!guessed.contains(word.charAt(i))){
                return false;
            }
        }
        return true;
    }

    private void endGame(boolean won){
        gameOver = true;
        lost = !won;
        setKeyboardEnabled(false);
        doneButton.setVisibility(View.VISIBLE);
        if (won){
            reportResult("wins");
        }else{
            reportResult("loses"); //TODO: SWITCH TO LOSSES WITH ISAIAH!
        }
    }

    private void updateWordDisplay(){
        StringBuilder shown = new StringBuilder();
        for (int i = 0; i < word.length(); i++){
            char c = word.charAt(i);
            if (guessed.contains(c) || lost){
                shown.append(c);
            } else {
                shown.append('_');
            }
            if (i < word.length() - 1){
                shown.append(' ');
            }
        }
        wordView.setText(shown.toString());
    }

    private void updateStatus(){
        if (gameOver && lost){
            statusView.setText("Out of guesses! Better luck next time");
        }else if(gameOver){
            statusView.setText("You got it!");
        }else{
            statusView.setText("Wrong guesses: " + wrongCount + " / " + MAX_WRONG);
        }
    }

    private void confirmQuit(){
        new MaterialAlertDialogBuilder(this).setTitle("Leave the game?").setMessage("Leaving now counts as a quit, and you won't get another try.").setPositiveButton("Leave", new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialog, int which){
                gameOver = true;
                reportResult("rageQuits");
                finish();
            }
        }).setNegativeButton("Keep playing", null).show();
    }

    @Override
    protected void onDestroy(){
        super.onDestroy();
        if (isFinishing() && word != null && !gameOver){
            reportResult("rageQuits");
        }
    }

    private void reportResult(final String kind){
        if (resultReported){
            return;
        }
        resultReported = true;

        String url = ApiConfig.BASE_URL + "/gamePins/" + kind + "/" + pinId + "/users/" + userId;
        Log.d("Hangman result", "PATCH " + url);

        StringRequest req = new StringRequest(
                Request.Method.PATCH,
                url,
                new Response.Listener<String>(){
                    @Override
                    public void onResponse(String response){
                        Log.d("Hangman result", kind + " recorded");
                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError error){
                        Log.e("Hangman result", kind + " failed: " + error);
                    }
                }
        ){
            @Override
            public byte[] getBody(){
                return new byte[0];
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(req);
    }
}