package com.project1_sd_2.pin.dynamicPins.gamePin;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.project1_sd_2.pin.dynamicPins.DynamicPin;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.ArrayList;
import java.util.List;


/**
 * Game Pin extends from Dynamic Pin
 * Gets Dynamic Pin's Lobby and Chat features
 * Additionally has a Game Selection Field
 *
 * @author Isaiah Pridie
 */

@Entity
public class GamePin extends DynamicPin {


    // Inherited @Id
    // Inherited Lobby

    @JsonProperty("GameSelect")
    @Enumerated(EnumType.STRING)
    private GameSelect gameSelect;

    @JsonProperty("NumWins")
    private int numWins;

    @JsonProperty("NumLosses")
    private int numLoses;

    @JsonProperty("GameData")
    private String gameData;

    @JsonProperty("Replayable")
    private boolean replayable; // Defaults to false

    @JsonProperty("NumRageQuits")   // Number of times users disconnect before winning or losing
    private int rageQuits;

    private List<Integer> alreadyPlayed = new ArrayList<>();


    public enum GameSelect {
        TicTacToe,          // Future Implementation
        TicTacToe3D_3,      // Future Implementation
        TicTacToe3D_4,      // Future Implementation
        Hangman
    }


    public int getRageQuits() { return rageQuits; }
    public void setRageQuits(int rageQuits) { this.rageQuits = rageQuits; }

    public boolean isReplayable() { return replayable; }
    public void setReplayable(boolean replayable) { this.replayable = replayable; }

    public List<Integer> getAlreadyPlayed() { return alreadyPlayed; }
    public void setAlreadyPlayed(List<Integer> alreadyPlayed) { this.alreadyPlayed = alreadyPlayed; }

    public String getGameData() { return gameData; }
    public void setGameData(String gameData) { this.gameData = gameData; }

    public int getNumLoses() { return numLoses; }
    public void setNumLoses(int numLoses) { this.numLoses = numLoses; }

    public int getNumWins() { return numWins; }
    public void setNumWins(int numWins) { this.numWins = numWins; }

    public GameSelect getGameSelect() {
        return gameSelect;
    }
    public void setGameSelect(GameSelect gameSelect) {
        this.gameSelect = gameSelect;
    }
}
