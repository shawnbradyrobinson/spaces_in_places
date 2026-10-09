package com.project1_sd_2.pin;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Represents a pin placed on the map.
 */
@Entity
@Table(name = "pins")
public class Pin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Table Columns:
    @JsonProperty("PinName")
    private String pinName;

    @JsonProperty("Pin_Long")
    private double pinLong;

    @JsonProperty("Pin_Lat")
    private double pinLat;

    @JsonProperty("UserId")
    private int userId;

    @JsonProperty("NoteParentId")
    private int noteParentId;

    //future feature
    @JsonProperty("FilterId")
    private int filterId;


    // Getters and Setters:

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPinName() {
        return pinName;
    }

    public void setPinName(String pinName) {
        this.pinName = pinName;
    }

    public double getPinLong() {
        return pinLong;
    }

    public void setPinLong(double pinLong) {
        this.pinLong = pinLong;
    }

    public double getPinLat() {
        return pinLat;
    }

    public void setPinLat(double pinLat) {
        this.pinLat = pinLat;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getNoteParentId() {
        return noteParentId;
    }

    public void setNoteParentId(int noteParentId) {
        this.noteParentId = noteParentId;
    }

    public int getFilterId() {
        return filterId;
    }

    public void setFilterId(int filterId) {
        this.filterId = filterId;
    }
}