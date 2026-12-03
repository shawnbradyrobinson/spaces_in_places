package com.project1_sd_2.pin.dynamicPins;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import com.project1_sd_2.pin.dynamicPins.lobby.*;
import com.project1_sd_2.pin.Pin;

/**
 * Dynamic Pin Class. Extends from Pin Class.
 * Used for Chat Features
 * Website talking about how joining tables and inheritance work
 * 
 * https://www.baeldung.com/hibernate-inheritance
 * @author Isaiah Pridie
 */

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class DynamicPin extends Pin {

    // Inherited @Id
    // Inherited @GeneratedValue(strategy = GenerationType.IDENTITY)

    // Table Columns:

    // Inherited (pin) id
    // Inherited PinName
    // Inherited Pin_Long
    // Inherited Pin_Lat
    // Inherited ExpirationTime
    // Inherited FilterId
    // Inherited Duration
    // Inherited User
    // Inherited Note

    @OneToOne
    @JoinColumn(name = "lobby_id")
    @JsonProperty("Lobby")
    private Lobby lobby;

    // Getters and Setters

    // Inherited get/set User
    // Inherited get/set Note
    // Inherited get/set id
    // Inherited get/set PinName
    // Inherited get/set Pin_Long
    // Inherited get/set Pin_Lat
    // Inherited get/set ExpirationTime
    // Inherited get/set Duration

    public Lobby getLobby() { return lobby; }
    public void setLobby(Lobby lobby) { this.lobby = lobby; }

}
