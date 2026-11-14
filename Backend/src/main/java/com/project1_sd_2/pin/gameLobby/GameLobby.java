package com.project1_sd_2.pin.gameLobby;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.project1_sd_2.pin.dynamicPins.lobby.Lobby;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;


/**
 * Game Lobby Class. Extends from Lobby Class
 * Used to hold Lobby items + the Game to be played on the Pin of this Lobby
 * @author Isaiah Pridie
 */

@Entity
public class GameLobby extends Lobby {

    // Inherited @Id

    // Table Columns:

    // Inherited Capacity (Player Count)
    // Inherited Title
    // Inherited InviteOnly (eh)
    // Inherited dynamicPin (ChatPin (mappedBy = lobby) )


    @JsonProperty("GameType")
    @Enumerated(EnumType.STRING)
    private gameChoice gameType;


    public enum gameChoice {
        TicTacToe,              // Future
        TicTacToe3D_3,          // Future
        TicTacToe3D_4,          // https://www.mathsisfun.com/games/foursight-3d-tic-tac-toe.html
        HANGMAN
    }

}
