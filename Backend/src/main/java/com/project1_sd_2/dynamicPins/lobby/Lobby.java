package com.project1_sd_2.dynamicPins.lobby;

import jakarta.persistence.*;
import com.project1_sd_2.dynamicPins.*;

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
    private int participantCap;
    private String title;
    private boolean inviteOnly;     // 0 for public, 1 for invite only  // TODO: Figure out how to invite

    // Trying something new here with transient. Trying to make it easier for frontend
    @OneToOne
    @JoinColumn(name = "dPin_id")   // TODO: Fix name after creating DynamicPinTable
    private DynamicPin dynamicPin;

    @Transient      // Do not make a database column for this variable
    private int dynPinId;


    // Getters and Setters:

    public int getDynPinId() {
        return dynPinId;
    }

    public void setDynPinId(int dynPinId) {
        this.dynPinId = dynPinId;
    }

    public DynamicPin getDynamicPin() {
        return dynamicPin;
    }

    public void setDynamicPin(DynamicPin dynamicPin) {
        this.dynamicPin = dynamicPin;
    }

}
