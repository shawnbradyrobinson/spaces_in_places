package com.project1_sd_2.pin.dynamicPins.lobby;

import java.time.LocalDateTime;
import java.util.List;
import com.project1_sd_2.notes.*;
import com.project1_sd_2.user.*;
import com.project1_sd_2.pin.dynamicPins.lobby.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
public class LobbyController {

    @Autowired
    LobbyRepository lobbyRepository;


    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";
    private static final String failureLobbyDNE = "{\"message\":\"failure\", \"reason:\":\"Provided Lobby ID does not identify an existing Lobby.\"}";
    private static final String failureLobbyCapacityInvalid = "{\"message\":\"failure\", \"reason:\":\" Lobby Capacity is less than or equal to 0. Invalid Capacity.\"}";


    // Create a new lobby
    // Backend calls this method; A lobby is automatically created when a dynamic pin is created

    /**
     * Create New Lobby
     * <br>Syntax of Body Response:
     * <br> {           <ul>
     *          "Capacity":    "int",
     * <br>     "Title":       "String",
     * <br>     "PinId":       "int",
     * <br>     "InviteOnly":  "True/False"
     * </ul> }
     *
     * @param lobby JSON Request body for a Lobby
     * @return A new Lobby
     */
    public String createLobby(@RequestBody Lobby lobby) {
        if (lobby == null) { return failure; }

        // Handling a negative input for Lobby Capacity
        // TODO: Discuss with Shawn how this can be handled
            // Block joins to lobby until participant# < capacity
        if (lobby.getParticipantCap() != null) {
            if (lobby.getParticipantCap() < 0) {
                int newCap = lobby.getParticipantCap();
                newCap *= -1;   // Make positive
                lobby.setParticipantCap(newCap);
            }
        } else {    // else it is null, cap = inf*
            lobby.setParticipantCap(Integer.MAX_VALUE);
        }

        lobby.setParticipantCount(0);   // Initialize Lobby as empty
        // booleans (inviteOnly) default to false if not set.

        lobbyRepository.save(lobby);
        return success;
    }


    // Changing only two fields --> Isaiah thinks it will be best to have simple, individual patches
//    @PutMapping(path = "/lobby/{lobbyId}")
//    Lobby changeLobby(@PathVariable int lobbyId, @RequestBody Lobby newLobby) {
//        if (newLobby == null) { return null; }
//
//        Lobby lobby = lobbyRepository.findById(lobbyId);
//        if (lobby == null) { return null; }
//
//        // TODO: Decide if a user can change lobby capacity. If yes --> Problems if numUsers > new capacity
//
//        lobby.setTitle(newLobby.getTitle());
//        lobby.setInviteOnly(newLobby.getInviteOnly());
//
//        return lobby;
//    }


    /**
     * Delete a Lobby
     *
     */
    @DeleteMapping(path = "/lobby/{lobbyId}")
    public String deleteLobby(@PathVariable int lobbyId) {
        Lobby lobby = lobbyRepository.findById(lobbyId);
        if (lobby == null) { return failureLobbyDNE; }

        // TODO: Disconnect Users
        // TODO: Remove entries from Pin Participants
        // TODO: Remove Chats

        lobbyRepository.deleteById(lobbyId);

        return success;
    }


    /**
     * Patch Title
     * @param lobbyId ID of the lobby being changed
     * @param title Title of the Lobby
     * @return Updated Lobby Object
     */
    @PatchMapping(path = "/lobby/{lobbyId}/title/{title}")
    Lobby changeTitle(@PathVariable int lobbyId, @PathVariable String title) {
        Lobby lobby = lobbyRepository.findById(lobbyId);
        if (lobby == null) { return null; }

        lobby.setTitle(title);
        lobbyRepository.save(lobby);
        return lobby;
    }


    /**
     * Patch InviteOnly
     * @param lobbyId   ID of the Lobby being changed
     * @param InviteOnly Boolean that determines if only Users invited
     * @return Updated Lobby Object
     */
    @PatchMapping(path = "/lobby/{lobbyId}/inviteOnly/{InviteOnly}")
    Lobby changeInviteOnly(@PathVariable int lobbyId, @PathVariable boolean InviteOnly) {
        Lobby lobby = lobbyRepository.findById(lobbyId);
        if (lobby == null) { return null; }

        lobby.setInviteOnly(InviteOnly);
        lobbyRepository.save(lobby);
        return lobby;
    }





    // Helper Methods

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

}
