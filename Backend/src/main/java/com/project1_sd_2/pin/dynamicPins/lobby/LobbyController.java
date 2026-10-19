package com.project1_sd_2.dynamicPins.lobby;

import java.time.LocalDateTime;
import java.util.List;
import com.project1_sd_2.notes.*;
import com.project1_sd_2.user.*;
import com.project1_sd_2.dynamicPins.lobby.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
public class LobbyController {

    @Autowired
    LobbyRepository lobbyRepository;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";
    private static final String failureLobbyCapacityInvalid = "{\"message\":\"failure\", \"reason:\":\" Lobby Capacity is less than or equal to 0. Invalid Capacity.\"}";



    // Create a new lobby
    // Backend calls this method; A lobby is automatically created when a dynamic pin is created
    public String createLobby(@RequestBody Lobby lobby) {
        if (lobby == null) { return failure; }

        if(lobby.getParticipantCap() <= 0) { return failureLobbyCapacityInvalid; }
        lobby.setParticipantCount(0);   // default to empty lobby on creation. Frontend can send a request to add user if wanted
        // booleans (inviteOnly) default to false if not set.

        lobbyRepository.save(lobby);
        return success;
    }


    /**
     * Call this method when adding a user in the lobbyParticipant Table
     * @param id is the ID of the lobby being changed
     * @return True if successful in adding a participant. Else False. Will be false if lobby has reached its capacity.
     */
    boolean addParticipant(int id) {
        Lobby lobby = lobbyRepository.findById(id);

        // If count == cap, cannot add anymore users
        return lobby.getParticipantCount() != lobby.getParticipantCap();
    }


    /**
     * Call this method when removing a user in the lobbyParticipant Table
     * @param id is the ID of the lobby being changed
     * @return True if successful in adding a participant. Else False. Will be false if lobby is already empty.
     */
    boolean removeParticipant(int id) {
        Lobby lobby = lobbyRepository.findById(id);

        // If count == 0, cannot remove anymore users
        return lobby.getParticipantCount() != 0;
    }


    // Change the title of a Lobby for a Dynamic Pin
    @PatchMapping(path = "/lobby/{lobbyId}/title/{title}")
    Lobby changeTitle(@PathVariable int lobbyId, @PathVariable String title) {
        Lobby lobby = lobbyRepository.findById(lobbyId);

        lobby.setTitle(title);
        lobbyRepository.save(lobby);
        return lobby;
    }





}
