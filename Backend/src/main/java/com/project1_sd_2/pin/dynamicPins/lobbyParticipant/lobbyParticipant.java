package com.project1_sd_2.pin.dynamicPins.lobbyParticipant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

import com.project1_sd_2.pin.dynamicPins.lobby.*;
import com.project1_sd_2.user.*;
import jakarta.persistence.*;

import com.project1_sd_2.user.*;
import com.project1_sd_2.notes.*;

@Entity
public class lobbyParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Table Columns:
    private int id;

    @ManyToOne
    @JoinColumn(name = "lobby_id")
    private Lobby lobby;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // Getters and Setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Lobby getLobby() { return lobby; }
    public void setLobby(Lobby lobby) { this.lobby = lobby; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

}