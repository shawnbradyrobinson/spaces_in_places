package com.project1_sd_2.pin.dynamicPins.lobbyParticipant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

import com.project1_sd_2.pin.dynamicPins.lobby.*;
import com.project1_sd_2.user.*;
import jakarta.persistence.*;

import com.project1_sd_2.user.*;
import com.project1_sd_2.notes.*;

/**
 * This Table tracks who are in what Lobby.
 * This is needed to see who is in your lobby AND to get # users in a lobby.
 * @author Isaiah Pridie
 */

@Entity
public class LobbyParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Table Columns:
    private int id;

    @ManyToOne
    @JoinColumn(name = "lobby_id")
    private Lobby lobby;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"password", "email", "userType"})    // On request, (hopefully) don't show these fields
    private User user;

    @Transient  // Don't make a table column for this variable
    @JsonProperty("UserId")
    private Integer userId;

    @Transient
    @JsonProperty("LobbyId")
    private Integer lobbyId;

    // Getters and Setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Lobby getLobby() { return lobby; }
    public void setLobby(Lobby lobby) { this.lobby = lobby; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Integer getUserId() {
        if (user!= null) { return user.getId(); }
        return userId;
    }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getLobbyId() {
        if (lobby != null) { return lobby.getId(); }
        return lobbyId;
    }
    public void setLobbyId(Integer lobbyId) { this.lobbyId = lobbyId; }
}