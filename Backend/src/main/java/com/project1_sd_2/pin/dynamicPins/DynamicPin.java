package com.project1_sd_2.pin.dynamicPins;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

import com.project1_sd_2.dynamicPins.lobby.Lobby;
import com.project1_sd_2.user.*;
import jakarta.persistence.*;

import com.project1_sd_2.user.*;
import com.project1_sd_2.notes.*;

//  Website talking about how joining tables and inheritance work
//  https://www.baeldung.com/hibernate-inheritance

@Entity
public class DynamicPin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Table Columns:
    private int id;
    private String dynPinName;
    private double dynPinLong;
    private double dynPinLat;
    private LocalDateTime expirationTime; // Time the pin expires at (creationTime + durationTime)

    @Transient  // Do not save this variable in the database
    private Double duration;     // Time the pin should last before expiring. EX: duration = 2.5 = 2 hours, 30 minutes

    @ManyToOne  // Many pins owned by 1 user
    @JoinColumn(name = "user_id")   // Make column in this table labeled "user_id"
//    @JsonPropety(access = JsonProperty.Access.WRITE_ONLY)
    @JsonIgnoreProperties({"password", "email", "userType"})    // When a dPin is made or requested, do not show user Password, Email, or Type
    private User user;

    @OneToOne
    @JoinColumn(name = "note_id")
    private Note note;

    @OneToOne
    @JoinColumn(name = "lobby_id")
    private Lobby lobby;

    // Getters and Setters
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Note getNote() { return note; }
    public void setNote(Note note) { this.note = note; }

    public Lobby getLobby() { return lobby; }
    public void setLobby(Lobby lobby) { this.lobby = lobby; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDynPinName() { return dynPinName; }
    public void setDynPinName(String dynPinName) { this.dynPinName = dynPinName; }

    public double getDynPinLong() { return dynPinLong; }
    public void setDynPinLong(double dynPinLong) { this.dynPinLong = dynPinLong; }

    public double getDynPinLat() { return dynPinLat; }
    public void setDynPinLat(double dynPinLat) { this.dynPinLat = dynPinLat; }

    public LocalDateTime getExpirationTime() { return expirationTime; }
    public void setExpirationTime(LocalDateTime expirationTime) { this.expirationTime = expirationTime; }

    public Double getDuration() { return duration; }
    public void setDuration(Double duration) { this.duration = duration; }
}
