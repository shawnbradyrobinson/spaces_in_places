package com.project1_sd_2.pinParticipant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/*
Shows all the users participating in a pins activity. 
*/

@Entity
@Table(name = "pinParticipants")
public class PinParticipant {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    /*
    Table Columns
    */
    private int pinId;
    private int userId;


    //Getters and Setters

    public int getId() {
        return id;
    }
    public void setId() {
        this.id = id;
    }
    public int getUserId() {
        return id;
    }
    public void setUserId() {
        this.userId = userId;
    }
    public int getPinId() {
        return id;
    }
    public void setPinId() {
        this.pinId = pinId;
    }

}
