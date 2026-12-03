package com.project1_sd_2.pin.dynamicPins.chat;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

/**
 * This class is responsible for creating the Chat Table.
 * It is used separate from notes to store messages used for ALL lobbies.
 * Basically a block chain.
 * 
 * @author Isaiah Pridie 
 */

@Entity
public class Chat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Table Columns:
    private int id;             // Chat ID

    private boolean isFlagged;     // Report flag. Will work same as Notes report

    @JsonProperty("UserId")
    private int userId;

    @JsonProperty("LobbyId")
    private int lobbyId;

    @Column(columnDefinition = "TEXT")   // @Lob
    @JsonProperty("Note")
    private String note;

    // Getters and Setters:

    public int getId() { return id;}
    public void setId(int id) { this.id = id; }

    public boolean getIsFlagged() { return isFlagged; }
    public void setIsFlagged(boolean isFlagged) { this.isFlagged = isFlagged; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getLobbyId() { return lobbyId; }
    public void setLobbyId(int lobbyId) { this.lobbyId = lobbyId; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
