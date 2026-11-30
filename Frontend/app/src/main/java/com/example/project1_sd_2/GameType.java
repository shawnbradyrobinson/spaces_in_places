package com.example.project1_sd_2;

public enum GameType {
    HANGMAN("Hangman", "Hangman");
    //later: TIC_TAC_TOE("tictactoe", "Tic Tac Toe");

    public final String key; //sent to a route received from backend
    public final String label; //shown to the user

    GameType(String key, String label){
        this.key = key;
        this.label = label;
    }

    public static GameType fromKey(String key){
        for (GameType t : values()){
            if (t.key.equalsIgnoreCase(key)){
                return t;
            }
        }
        return null;
    }

}
