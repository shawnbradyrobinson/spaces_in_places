package com.project1_sd_2.dynamicPins;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import com.project1_sd_2.user.*;
import jakarta.persistence.*;

@Entity
public class DynamicPin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Table Columns:
    private int id;
    private String pinName;
    private double pinLong;
    private double pinLat;
    private int rootNoteId;
    private LocalDateTime expirationTime; // Time the pin expires at (creationTime + durationTime)

    @Transient  // Do not save this variable in the database
    private double duration;     // Time the pin should last before expiring. EX: duration = 2.5 = 2 hours, 30 minutes

    @ManyToOne  // Many pins owned by 1 user
    @JoinColumn(name = "user_id")
    private User user;

    @Transient
    private int userId;


    // Getters and Setters
    public int getUserId() {return userId;}

    public int getId() { return id; }

    public String getDynPinName() { return pinName; }
    public void setDynPinName(String pinName) { this.pinName = pinName; }

    public double getDynPinLong() { return pinLong; }
    public void setDynPinLong(double pinLong) { this.pinLong = pinLong; }

    public double getDynPinLat() { return pinLat; }
    public void setDynPinLat(double pinLat) { this.pinLat = pinLat; }

    public int getRootNoteId() { return rootNoteId; }
    public void setRootNoteId(int rootNoteId) { this.rootNoteId = rootNoteId; }

    public LocalDateTime getExpirationTime() { return expirationTime; }
    public void setExpirationTime(LocalDateTime expirationTime) { this.expirationTime = expirationTime; }

    public double getDuration() { return duration; }
    public void setDuration(double duration) { this.duration = duration; }
}
