package com.project1_sd_2.dynamicPins;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author Isaiah Pridie
 */

@Entity
public class Lobby {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Table Columns:
    private int id; // key column
    private int participantCap;
    private int participantCount;
    private boolean inviteOnly;     // 0 for public, 1 for invite only  // TODO: Figure out how to invite

    private int dynPinId;   // TODO: Remove this and link dynamicPinId column to table (One-To-One)


    // Getters and Setters:

}
