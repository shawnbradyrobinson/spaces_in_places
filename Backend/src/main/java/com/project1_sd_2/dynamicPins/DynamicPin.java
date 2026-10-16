package com.project1_sd_2.dynamicPins;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import com.project1_sd_2.user.*;
import jakarta.persistence.*;

import com.project1_sd_2.user.*;
import com.project1_sd_2.notes.*;

@Entity
public class DynamicPin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Table Columns:
    private int id;
    private String pinName;
    private double pinLong;
    private double pinLat;
    private LocalDateTime expirationTime; // Time the pin expires at (creationTime + durationTime)

    @Transient  // Do not save this variable in the database
    private Double duration;     // Time the pin should last before expiring. EX: duration = 2.5 = 2 hours, 30 minutes

    @ManyToOne  // Many pins owned by 1 user
    @JoinColumn(name = "user_id")   // Make column in this table labeled "user_id"
//    @JsonPropety(access = JsonProperty.Access.WRITE_ONLY)
    private User user;

    @OneToOne
    @JoinColumn(name = "note_id")
    private Note note;


    // Getters and Setters
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Note getNote() { return note; }
    public void setNote(Note note) { this.note = note; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDynPinName() { return pinName; }
    public void setDynPinName(String pinName) { this.pinName = pinName; }

    public double getDynPinLong() { return pinLong; }
    public void setDynPinLong(double pinLong) { this.pinLong = pinLong; }

    public double getDynPinLat() { return pinLat; }
    public void setDynPinLat(double pinLat) { this.pinLat = pinLat; }

    public LocalDateTime getExpirationTime() { return expirationTime; }
    public void setExpirationTime(LocalDateTime expirationTime) { this.expirationTime = expirationTime; }

    public Double getDuration() { return duration; }
    public void setDuration(Double duration) { this.duration = duration; }
}
