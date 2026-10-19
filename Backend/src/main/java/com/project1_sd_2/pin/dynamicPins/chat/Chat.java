package com.project1_sd_2.dynamicPins.chat;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author Isaiah Pridie
 */

@Entity
public class Chat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Table Columns:
    private int id;             // Chat ID
    private int OrderNumber;    // The order of messages in a chat i.e. newer message (higher number) pop up where user can see them
    private boolean report;     // Report flag. Will work same as Notes report
    private String message;


    private int userId;         // TODO: Remove this and link userId column to table  (Many-To-Many)
    private int lobbyId;        // TODO: Remove this and link LobbyId column to table (Many-To-One)


    // Getters and Setters:

    public int getId() { return id;}
    public void setId(int id) { this.id = id; }

}
