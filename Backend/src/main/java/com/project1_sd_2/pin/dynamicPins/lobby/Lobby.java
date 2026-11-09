package com.project1_sd_2.pin.dynamicPins.lobby;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import com.project1_sd_2.pin.dynamicPins.*;

/**
 * Each Dynamic Pin will have a lobby, i.e. 1 row of this table
 * Each lobby will have:
 *   - id
 *   - participant count
 *   - participant capacity
 *   - title
 *   - public or invite only setting
 *
 * @author Isaiah Pridie
 */

@Entity
public class Lobby {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Table Columns:
    private int id; // key column
    private int participantCount;

    @JsonProperty("Capacity")
    private Integer participantCap;

    @JsonProperty("Title")
    private String title;

    @JsonProperty("InviteOnly")
    private boolean inviteOnly;     // 0 for public, 1 for invite only  // TODO: Figure out how to invite

    // "mappedBy" tells SpringBoot that the lobby field inside DynamicPin owns this relationship.
        // Relationship is owned by DynamicPin.java

    @OneToOne(mappedBy = "lobby")   // Relationship managed by lobby field in DynPin class. Don't create another column.
    @JsonIgnore
    private DynamicPin dynamicPin;

    // Lobby ID stored in Dynamic Pin...? (for now, yes)
        // Reason: Future, different pins may also want to have a lobby.
        // Suppose lobby 1 holds DynamicPin ID = 1. And Lobby 2 hold DifferentPin ID = 1.
            // You see the problem?
//    @Transient      // Do not make a database column for this variable
//    private int dynPinId;


    // Getters and Setters:

//    public int getDynPinId() {
//        return dynPinId;
//    }

//    public void setDynPinId(int dynPinId) {
//        this.dynPinId = dynPinId;
//    }

    public DynamicPin getDynamicPin() { return dynamicPin; }
    public void setDynamicPin(DynamicPin dynamicPin) { this.dynamicPin = dynamicPin; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getParticipantCount() { return participantCount; }
    public void setParticipantCount(int participantCount) { this.participantCount = participantCount; }

    public Integer getParticipantCap() { return participantCap; }
    public void setParticipantCap(Integer participantCap) { this.participantCap = participantCap; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public boolean getInviteOnly() { return inviteOnly; }
    public void setInviteOnly(boolean inviteOnly) { this.inviteOnly = inviteOnly; }

}
