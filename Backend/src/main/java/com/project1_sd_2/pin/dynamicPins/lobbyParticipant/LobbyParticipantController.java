package com.project1_sd_2.pin.dynamicPins.lobbyParticipant;

import com.project1_sd_2.pin.dynamicPins.lobby.Lobby;
import com.project1_sd_2.pin.dynamicPins.lobby.LobbyRepository;
import com.project1_sd_2.user.User;
import com.project1_sd_2.user.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
I need to:
    Make a way for LobbyController to easily get #Users in a Lobby

What this controller needs to do:
  - Add a user to the table
    - Do checks here for capacity?
      - But also count on frontend doing checks - that will be cleanest
  - Remove a user to the table
  - Interact with lobby to change the number of users in the table

  - What does post need?
    - Need userId to get user
    - Need LobbyId that user is a part of

    @author Isaiah Pridie
 */

@RestController
public class LobbyParticipantController {

    @Autowired
    private LobbyParticipantRepository lobbyParticipantRepository;

    @Autowired
    private LobbyRepository lobbyRepository;

    @Autowired
    private UserRepository userRepository;

    // Success and Failure strings

    private static final String success = "{\"message\":\"success\"}";
    private static final String failureLobbyId_Null = "{\"message\":\"failure\", \"reason\":\"Tried to Add User to Lobby. But Lobby ID does not exist.\"}";
    private static final String failureLobbyFull = "{\"message\":\"failure\", \"reason\":\"Tried to Add User to Lobby. But Lobby is full.\"}";
    private static final String failureUserId_Null = "{\"message\":\"failure\", \"reason\":\"Tried to Add User to Lobby. But User ID does not exist.\"}";
    private static final String failureUserId_Null_Participant = "{\"message\":\"failure\", \"reason:\":\"Tried to Remove User from Lobby. But User ID does not exist.\"}";
    private static final String failureParticipantDNE = "{\"message\":\"failure\", \"reason\":\"Tried to Remove User from Lobby. But User does not exist in LobbyParticipant Table.\"}";
    private static final String failureLobbyDNE = "{\"message\":\"failure\", \"reason\":\"Tried to add User to Lobby. But the Lobby does not exist.\"}";
    private static final String failureUserDNE = "{\"message\":\"failure\", \"reason\":\"Tried to add User to Lobby. But the User does not exist.\"}";
    private static final String failureDuplicateUserInSomeLobby = "{\"message\":\"failure\", \"reason\":\"Tried to add User to a Lobby. But the User already exists in a Lobby.\"}";

    /**
     * Create a Lobby participant.
     * <br>This is how a User ENTERS and is SAVED to a LOBBY
     * <br>Syntax of Request Body:
     *<br>  {       <ul>
     *          "LobbyId": Integer,
     *<br>      "UserId":  Integer
     *</ul> }
     * @param lobbyUser The User of a Lobby being stored
     * @return A String saying if there was a success or failure when adding a User to a Lobby
     */
    @Operation(summary = "Create a Lobby participant.")
    @Transactional
    @PostMapping(path = "/lobbyParticipants")
    String addUserToLobby(@RequestBody LobbyParticipant lobbyUser) {

        // TODO: Get something like a mutex lock when websockets come into the picture??

        // Pull out and check Lobby ID
        Integer lobbyId = lobbyUser.getLobbyId();
        if (lobbyId == null) { return failureLobbyId_Null; }

        // Get and Check Lobby
        Lobby lobby = lobbyRepository.findById((int)lobbyId);
        if (lobby == null) { return failureLobbyDNE;}

        // If participant Count >= participant Max, return failure
        int lobbyCount = getCountByLobbyId(lobbyId);
        int lobbyCapacity = lobby.getParticipantCap();
        if (lobbyCount >= lobbyCapacity) { return failureLobbyFull; }

        // Pull out and check User ID
        Integer userId = lobbyUser.getUserId();
        if (userId == null) { return failureUserId_Null; }

        // Get and Check User
        User user = userRepository.findById((int)userId);
        if (user == null) { return failureUserDNE; }

        // Check if User already exists in table
        // If so, instead of returning an error, move them to that lobby instead
        if (lobbyParticipantRepository.findFirstByUser_Id(userId) != null) {
            patchMoveUser(userId, lobbyId);
        }

        // Ignoring InviteOnly() functionality for right now
        // TODO: InviteOnly() Functionality

        // Set Lobby and User objects in LobbyParticipant Object
        lobbyUser.setLobby(lobby);
        lobbyUser.setUser(user);

        lobbyParticipantRepository.save(lobbyUser);
        lobby.setParticipantCount(lobby.getParticipantCount() + 1);
        return success;
    }


    /**
     * Remove/Delete User from Lobby Participant Table
     * <br>
     * @param userId ID of the user to delete from lobbyParticipant Table
     * @return A String of success or failure
     */
    @Operation(summary = "Remove/Delete User from Lobby Participant Table")
    @Transactional
    @DeleteMapping(path = "/lobbyParticipants/users/{userId}")
    String deleteUserFromLobby(@PathVariable Integer userId) {

        if (userId == null) { return failureUserId_Null_Participant; }
        LobbyParticipant participant = lobbyParticipantRepository.findFirstByUser_Id(userId);
        if (participant == null) { return failureParticipantDNE; }

        // TODO: Remove or reassign connection to Chat

        lobbyParticipantRepository.deleteById(participant.getId());
        Lobby lobby = participant.getLobby();
        lobby.setParticipantCount(lobby.getParticipantCount() - 1);
        return success;
    }


    /**
     * Get the number of Users in a lobby
     * @param lobbyId The ID of the lobby to get the number of participants from
     * @return A number of current participants, or a magic number if an error is present.
     */
    @Operation(summary = "Get the number of Users in a lobby")
    @GetMapping(path = "/lobbyParticipants/count/lobby/{lobbyId}")
    int getCountByLobbyId(@PathVariable Integer lobbyId) {

        if (lobbyId == null) { return -1; } // Make sure ID is not null
        Lobby lobby = lobbyRepository.findById((int)lobbyId);
        if (lobby == null) { return -10; }  // Make sure Lobby exists

        return lobbyParticipantRepository.countByLobby_Id(lobbyId);
    }


    /**
     * Get ALL users in a lobby
     * @param lobbyId ID of the Lobby to search for Users in
     * @return List of Users in the specified Lobby
     */
    @Operation(summary = "Get ALL users in a lobby")
    @GetMapping(path = "/lobbyParticipants/users/lobby/{lobbyId}")
    List<LobbyParticipant> getAllUsersInLobby(@PathVariable Integer lobbyId) {

        if (lobbyId == null) { return null; } // Make sure ID is not null
        Lobby lobby = lobbyRepository.findById((int)lobbyId);
        if (lobby == null) { return null; }  // Make sure Lobby exists

        return lobbyParticipantRepository.findByLobby_Id(lobbyId);
    }


    /**
     * Get ALL Users from ALL Lobbies
     * @return A list of all users in all lobbies
     */
    @Operation(summary = "Get ALL Users from ALL Lobbies")
    @GetMapping(path = "/lobbyParticipants/users")
    List<LobbyParticipant> getAllUsersInLobbies() {
        return lobbyParticipantRepository.findAll();
    }


    /**
     * Move a User from one Lobby to another Lobby
     * <br>TBH mainly just have this here to knock out the PUT/PATCH requirement
     * <br>May have future uses i.e. broadcasting events, allowing users to click and join a relevant lobby.
     * @param userId  ID of the User being moved
     * @param lobbyId ID of the NEW Lobby i.e. Where the User is being moved to
     * @return LobbyParticipant object
     */
    @Operation(summary = "Move a User from one Lobby to another Lobby")
    @Transactional
    @PatchMapping(path = "/lobbyParticipants/{userId}/lobby/{lobbyId}")
    LobbyParticipant patchMoveUser(@PathVariable Integer userId, @PathVariable Integer lobbyId) {

        // Check inputs for null
        if (userId == null) { return null; }
        if (lobbyId == null) { return null; }

        // Check if newLobby, User, and oldLobby all exist
        Lobby newLobby = lobbyRepository.findById((int)lobbyId);
        if (newLobby == null) { return null; }
        LobbyParticipant lobbyUser = lobbyParticipantRepository.findFirstByUser_Id(userId);
        if (lobbyUser == null) { return null; }
        Lobby oldLobby = lobbyUser.getLobby();
        if (oldLobby == null) { return null; }

        // Check if New Lobby has capacity available
        if (newLobby.getParticipantCount() >= newLobby.getParticipantCap()) { return null; }

        // If trying to move user from current lobby to current lobby, just return the user
        if (oldLobby.getId() == newLobby.getId()) { return lobbyUser; }

        // Change participation counts
        newLobby.setParticipantCount(newLobby.getParticipantCount() + 1);
        oldLobby.setParticipantCount(oldLobby.getParticipantCount() - 1);

        // Remove User from old Lobby
        deleteUserFromLobby((int)userId);
        lobbyUser.setLobby(newLobby);

        lobbyParticipantRepository.save(lobbyUser);
        lobbyRepository.save(oldLobby);
        lobbyRepository.save(newLobby);
        return lobbyUser;
    }

}
