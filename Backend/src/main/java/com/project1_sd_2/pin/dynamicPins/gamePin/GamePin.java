package com.project1_sd_2.pin.dynamicPins.gamePin;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.project1_sd_2.pin.dynamicPins.DynamicPin;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;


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


    public enum GameSelect {
        TicTacToe,          // Future Implementation
        TicTacToe3D_3,      // Future Implementation
        TicTacToe3D_4,      // Future Implementation
        Hangman
    }



    public GameSelect getGameSelect() {
        return gameSelect;
    }

    public void setGameSelect(GameSelect gameSelect) {
        this.gameSelect = gameSelect;
    }
}
