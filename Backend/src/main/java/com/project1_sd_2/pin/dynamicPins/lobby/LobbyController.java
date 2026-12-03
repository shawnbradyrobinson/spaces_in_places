package com.project1_sd_2.pin.dynamicPins.lobby;

import java.util.List;
import com.project1_sd_2.notes.*;
import com.project1_sd_2.pin.dynamicPins.DynamicPin;
import com.project1_sd_2.pin.dynamicPins.chat.ChatRepository;
import com.project1_sd_2.pin.dynamicPins.lobbyParticipant.LobbyParticipantRepository;
import com.project1_sd_2.user.*;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * Lobby used for Dynamic Pins to hold chat features
 *  - Tracks:
 *    - Current number of participants
 *    - Maximum Participant Count
 *    - Holds if Lobby is Invite Only
 * @author Isaiah Pridie
 */

@RestController
public class LobbyController {

    @Autowired
    LobbyRepository lobbyRepository;

    @Autowired
    LobbyParticipantRepository lobbyParticipantRepository;

    @Autowired
    private ChatRepository chatRepository;
    //      (((; ఠ ਉ ఠ))        (◯Δ◯ ∥)


    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";
    private static final String failureLobbyDNE = "{\"message\":\"failure\", \"reason:\":\"Provided Lobby ID does not identify an existing Lobby.\"}";
    private static final String failureLobbyLobbyIdDNE = "{\"message\":\"failure\", \"reason:\":\" Tried to get Lobby Title. But Lobby ID does not exist.\"}";
    private static final String failureLobbyDNE_GET = "{\"message\":\"failure\", \"reason:\":\" Tried to get Lobby Title. But Lobby does not exist for entered Lobby ID.\"}";

    /**
     * Create New Lobby
     * <br> A Lobby is automatically created when a DynamicPin is created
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
    @Operation(summary = "Create New Lobby")
    @Transactional
    public String createLobby(@RequestBody Lobby lobby) {
        if (lobby == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Create Lobby. No Lobby object was entered to createLobby() method. (was null) ");
        }

        // Handle a negative or null input for Capacity
        int capacity = handleInvalidCapacity(lobby.getParticipantCap());   // Helper method. Ctrl + Left Click to see function
        lobby.setParticipantCap(capacity);

        lobby.setParticipantCount(0);   // Initialize Lobby as empty
        lobby.setInviteOnly(false);     // Hard code Invite Only status as false

        lobbyRepository.save(lobby);
        return success;
    }


    /**
     * Delete a Lobby
     */
    @Operation(summary = "Delete a Lobby")
    @Transactional
    // @DeleteMapping(path = "/lobby/{lobbyId}")
    public String deleteLobby(@PathVariable Integer lobbyId) {

        if ( (lobbyId == null) || (lobbyId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Delete Lobby. Lobby ID parameter missing. (lobbyId was null) ");
        }

        Lobby lobby = lobbyRepository.findById((int)lobbyId);

        if (lobby == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Delete Lobby. No valid Lobby was found with entered Lobby Id. (Lobby was null) ");
        }

        // Remove all Chats from the chats table that exist in the lobby being deleted
        chatRepository.deleteAllByLobbyId(lobbyId);

        // Remove all Users from Lobby in LobbyParticipant Table
        lobbyParticipantRepository.deleteAllByLobby_id(lobbyId);

        lobbyRepository.deleteById(lobbyId);

        return success;
    }


    /**
     * Get A single Lobby
     * @param lobbyId ID of the Lobby to get.
     * @return A single Lobby
     */
    @Operation(summary = "Get A single Lobby")
    @GetMapping(path ="/lobby/{lobbyId}")
    Lobby getLobbyFromId(@PathVariable Integer lobbyId) {
        if ( (lobbyId == null) || (lobbyId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get a Single Lobby. Lobby ID parameter missing. (lobbyId was null) ");
        }
        Lobby lobby = lobbyRepository.findById((int)lobbyId);
        if (lobby == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get a Single Lobby. No valid Lobby was found with entered Lobby Id. (Lobby was null) ");
        }

        return lobby;
    }


    /**
     * Get ALL Lobbies
     * @return All Lobbies in Database
     */
    @Operation(summary = "Get ALL Lobbies")
    @GetMapping(path = "/lobby")
    List<Lobby> getAllLobbies() { return lobbyRepository.findAll(); }


    /**
     * Get Lobby User Count
     * @param lobbyId ID of the Lobby to get the User Count from
     * @return Integer giving the count of Users in the Lobby
     */
    @Operation(summary = "Get Lobby User Count")
    @GetMapping(path = "/lobby/{lobbyId}/participantCount")
    int getLobbyCount(@PathVariable Integer lobbyId) {
        if ( (lobbyId == null) || (lobbyId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get a Lobby User Count. Lobby ID parameter missing. (lobbyId was null) ");
        }
        Lobby lobby = lobbyRepository.findById((int)lobbyId);
        if (lobby == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get a Lobby User Count. No valid Lobby was found with entered Lobby Id. (Lobby was null) ");
        }

        return lobby.getParticipantCount();
    }


    /**
     * Get Lobby Capacity
     * @param lobbyId ID of the Lobby to get the Capacity from
     * @return Integer giving the capacity of User for the Lobby
     */
    @Operation(summary = "Get Lobby Capacity")
    @GetMapping(path = "/lobby/{lobbyId}/participantCap")
    int getLobbyCapacity(@PathVariable Integer lobbyId) {
        if ( (lobbyId == null) || (lobbyId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get a Lobby User Capacity. Lobby ID parameter missing. (lobbyId was null) ");
        }
        Lobby lobby = lobbyRepository.findById((int) lobbyId);
        if (lobby == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get a Lobby User Capacity. No valid Lobby was found with entered Lobby Id. (Lobby was null) ");
        }

        return lobby.getParticipantCap();
    }


    /**
     * Get Lobby Title
     * <br>Note: If something goes wrong, could set lobby title to an error message.
     * <br>^^^ At least we will know there is a bug...
     * @param lobbyId ID of the Lobby to get the Title from.
     * @return Integer giving the capacity of User for the Lobby.
     */
    @Operation(summary = "Get Lobby Title")
    @GetMapping(path = "/lobby/{lobbyId}/title")
    String getLobbyTitle(@PathVariable Integer lobbyId) {
        if ( (lobbyId == null) || (lobbyId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get a Lobby Title. Lobby ID parameter missing. (lobbyId was null) ");
        }
        Lobby lobby = lobbyRepository.findById((int) lobbyId);
        if (lobby == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get a Lobby Title. No valid Lobby was found with entered Lobby Id. (Lobby was null) ");
        }

        return lobby.getTitle();
    }


    /**
     * Get Invite Only status
     * @param lobbyId ID of the Lobby to get the Boolean InviteOnly from.
     * @return A boolean true or false, or null (nothing) if input data or lobby is invalid.
     */
    @Operation(summary = "Get Invite Only status")
    @GetMapping(path = "/lobby/{lobbyId}/inviteOnly")
    Boolean getInviteOnly(@PathVariable Integer lobbyId) {
        if ( (lobbyId == null) || (lobbyId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get a Lobby Invite Only Status. Lobby ID parameter missing. (lobbyId was null) ");
        }
        Lobby lobby = lobbyRepository.findById((int) lobbyId);
        if (lobby == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get a Lobby Invite Only Status. No valid Lobby was found with entered Lobby Id. (Lobby was null) ");
        }

        return lobby.getInviteOnly();
    }


    /**
     * Get Dynamic Pin the Lobby is made from
     * @param lobbyId ID of the Lobby to get the Dynamic Pin from.
     * @return The DynamicPin responsible for this Lobby
     */
    @Operation(summary = "Get Dynamic Pin the Lobby is made from")
    @GetMapping(path = "/lobby/{lobbyId}/dynamicPin")
    DynamicPin getDynamicPin(@PathVariable Integer lobbyId) {
        if ( (lobbyId == null) || (lobbyId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get a Lobby's Chat Pin. Lobby ID parameter missing. (lobbyId was null) ");
        }
        Lobby lobby = lobbyRepository.findById((int) lobbyId);
        if (lobby == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Get a Lobby's Chat Pin. No valid Lobby was found with entered Lobby Id. (Lobby was null) ");
        }

        return lobby.getDynamicPin();
    }


    /**
     * Patch Participant Capacity
     * @param lobbyId ID of the lobby being changed
     * @param newCap New Capacity for the Lobby
     * @return Updated Lobby Object with new capacity
     */
    @Operation(summary = "Patch Participant Capacity")
    @PatchMapping(path = "/lobby/{lobbyId}/capacity/{newCap}")
    Lobby changeCapacity(@PathVariable Integer lobbyId, @PathVariable Integer newCap) {
        if ( (lobbyId == null) || (lobbyId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get a Lobby's Chat Pin. Lobby ID parameter missing. (lobbyId was null) ");
        }

        Lobby lobby = lobbyRepository.findById((int)lobbyId);
        if (lobby == null) { return null; }

        int capacity = handleInvalidCapacity(newCap);
        lobby.setParticipantCap(capacity);
        lobbyRepository.save(lobby);
        return lobby;
    }


    /**
     * Patch Title
     * @param lobbyId ID of the lobby being changed
     * @param title Title of the Lobby
     * @return Updated Lobby Object with new title
     */
    @Operation(summary = "Patch Title")
    @PatchMapping(path = "/lobby/{lobbyId}/title/{title}")
    Lobby changeTitle(@PathVariable Integer lobbyId, @PathVariable String title) {

        if ( (lobbyId == null) || (lobbyId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get a Lobby's Chat Pin. Lobby ID parameter missing. (lobbyId was null) ");
        }

        Lobby lobby = lobbyRepository.findById((int)lobbyId);
        if (lobby == null) { return null; }

        lobby.setTitle(title);
        lobbyRepository.save(lobby);
        return lobby;
    }


    /**
     * Patch InviteOnly
     * @param lobbyId   ID of the Lobby being changed
     * @param InviteOnly Boolean that determines if only Users invited
     * @return Updated Lobby Object with new InviteOnly status
     */
    @Operation(summary = "Patch InviteOnly")
    @PatchMapping(path = "/lobby/{lobbyId}/inviteOnly/{InviteOnly}")
    Lobby changeInviteOnly(@PathVariable Integer lobbyId, @PathVariable boolean InviteOnly) {

        if ( (lobbyId == null) || (lobbyId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Get a Lobby's Chat Pin. Lobby ID parameter missing. (lobbyId was null) ");
        }

        Lobby lobby = lobbyRepository.findById((int)lobbyId);
        if (lobby == null) { return null; }

        lobby.setInviteOnly(InviteOnly);
        lobbyRepository.save(lobby);
        return lobby;
    }


    //region /***** ***** HELPER METHODS ***** *****\

    /**
     * Helper function to handle an Invalid Capacity.
     * <br>Pass in new Capacity. This checks for null and negative values.
     * @param newCap New Capacity to be assigned to a Lobby
     */
    @Operation(summary = "Handles negative and/or overflow inputs for Lobby Capacity.")
    private int handleInvalidCapacity(Integer newCap) {
        if (newCap != null) {   // If capacity is not null
            if (newCap < 0) {   // If capacity < 0
                newCap *= -1;   // Make positive
                return newCap;
            }
        } else {    // else it is null, cap = inf*
            newCap = Integer.MAX_VALUE;
            return newCap;
        }
        return newCap;  // If everything looks fine, just return
    }
    //endregion

}   // end class
