package com.project1_sd_2.pin.dynamicPins.gamePin;

import com.project1_sd_2.pin.dynamicPins.DynamicPin;
import com.project1_sd_2.pin.dynamicPins.DynamicPinService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * Create separate controller for Game Pin
 * Need this to create endpoints with separate URLs than Dynamic Pin
 *
 * @author Isaiah Pridie
 */

// TODO: Verify Users Calling endpoints in Game Pin are inside of it's lobby. Else throw an exception
// TODO: Change something with deleting users (possibly different deleted user table).

@RestController
@RequestMapping("/gamePins")    // Base URL
public class GamePinController {

    @Autowired
    DynamicPinService dynamicPinService;



    /**
     * <br>Create New Game Pin
     * <br>Syntax of Body Response:
     * <br>     {                                                                   <ul>
     *              "PinName:      "String",        // User's + "Game Pin" by default
     * <br>         "Pin_Long":    Double,
     * <br>         "Pin_Lat":     Double,
     * <br>         "Duration":    Double,
     * <br>         "filterId":  int,           // [1:4]
     * <br>         "subFilter": int,
     * <br>         "GameSelect":  "Enum_String",
     * <br>         "GameData":    "String",        // Optional Depending on GameSelect
     * <br>         "Replayable":  "Boolean",       // False by default
     * <br>         "Note": {                                                       <ul>
     *                  "note":     "String",
     * <br>             "user": { "id": "int" }
     * </ul>        },
     * <br>         "Lobby": {                                                      <ul>
     *                  "Capacity":    "int",       // No Cap by default
     * <br>             "Title":       "String",    // User's + "Lobby" by default
     * <br>             "InviteOnly":  "Boolean",
     * </ul>        }
     * </ul>    }
     * @param gPin JSON Request body for a DynamicPin
     * @return returns a GamePin
     */
    @Operation(summary = "Create a Game Pin")
    @Transactional
    @PostMapping
    GamePin createGamePin(@RequestBody GamePin gPin) {
        return dynamicPinService.postGamePin(gPin);
    } // end post


    /**
     * Flag a game (i.e. Hangman Word, Wordle)
     * TODO. Try this method. I dare you.
     * @param id ID of the Game Pin to be sent to Moderation
     */
    @Operation(summary = "Flag a game (i.e. Hangman Word)")
    @Transactional
    @PatchMapping(path = "/flag/{id}")
    void reportGame(@PathVariable int id) {
        dynamicPinService.reportGame(id);
    }


    /**
     * Update Win Count for a Game Pin.
     * @param pinId ID of the Game Pin to increment Win Count for.
     * @param userId ID of the User to add to HasPlayed List; prevent multi-counting statistics.
     */
    @Operation(summary = "Update Win Count for a Game Pin")
    @Transactional
    @PatchMapping(path = "/wins/{pinId}/users/{userId}")
    void recordWin(@PathVariable int pinId, @PathVariable Integer userId) {
        if (userId == null) { userId = 0; }
        if ( (dynamicPinService.hasPlayed(pinId, userId)) && !(dynamicPinService.canBeReplayed(pinId)) )
            { return; }  // If User has played, and the Game cannot be replayed, do not update win/lose stats
        dynamicPinService.recordWin(pinId);
        dynamicPinService.addToHasPlayedList(pinId, userId);
    }


    /**
     * Update Lose Count for a Game Pin.
     * @param pinId ID of the Game Pin to increment Lose Count for.
     * @param userId ID of the User to add to HasPlayed List; prevent multi-counting statistics.
     */
    @Operation(summary = "Update Lose Count for a Game Pin")
    @Transactional
    @PatchMapping(path = "/losses/{pinId}/users/{userId}")
    void recordLose(@PathVariable int pinId, @PathVariable Integer userId) {
        if (userId == null) { userId = 0; }
        if ( (dynamicPinService.hasPlayed(pinId, userId)) && !(dynamicPinService.canBeReplayed(pinId)) )
            { return; }  // Do not update Game Pin statistics
        dynamicPinService.recordLose(pinId);
        dynamicPinService.addToHasPlayedList(pinId, userId);
    }


    /**
     * Update Rage Quit Count for a Game Pin.
     * @param pinId ID of the Game Pin to increment Lose Count for.
     * @param userId ID of the User to add to HasPlayed List; prevent multi-counting statistics.
     */
    @Operation(summary = "Update Rage Quit Count for a Game Pin")
    @Transactional
    @PatchMapping(path = "/rageQuits/{pinId}/users/{userId}")
    void recordRageQuit(@PathVariable int pinId, @PathVariable Integer userId) {
        if (userId == null) { userId = 0; }
        if ( (dynamicPinService.hasPlayed(pinId, userId)) && !(dynamicPinService.canBeReplayed(pinId)) )
            { return; }  // Do not update Game Pin statistics
        dynamicPinService.recordRageQuit(pinId);
        dynamicPinService.addToHasPlayedList(pinId, userId);
    }


    /**
     * Get ALL Game Pins.
     * @return A list of Game Pin objects.
     */
    @Operation(summary = "Get ALL Game Pins")
    @GetMapping
    List<GamePin> getAllPins() { return dynamicPinService.getGamePins(); }


    /**
     * Get Game String Data (i.e. hangman word, Wordle, etc.).
     * @param id ID of the Game Pin to get Game String data from.
     * @return The Game String data.
     */
    @Operation(summary = "Get Game String Data (i.e. hangman word, Wordle, etc.)")
    @GetMapping(path = "/stringData/{id}")
    String getWord(@PathVariable int id) { return dynamicPinService.getGameStringData(id); }


//    /**
//     * Put a User on a Has Played list for a specific Game Pin.
//     * Currently already implemented in other methods (Obsolete).
//     * @param pinId ID of the Game Pin to change the Has Played list of.
//     * @param userId ID of the User to add to the Has Played list.
//     */
//    @Operation(summary = "Put a User on a Has Played list for a specific Game Pin")
//    @PatchMapping(path = "/{pinId}/alreadyPlayed/{userId}")
//    void putUserOnHasPlayedList(@PathVariable int pinId, @PathVariable int userId) {
//        dynamicPinService.addToHasPlayedList(pinId, userId);
//    }


    /**
     * Get a Game Pin's Replayability boolean.
     * @param id ID of the Game Pin to get Replayable boolean from.
     * @return A boolean signaling if a Game is Replayable or not.
     */
    @Operation(summary = "Get a Game Pin's Replayability boolean")
    @GetMapping(path = "/replayable/{id}")
    boolean getReplayability(@PathVariable int id) { return dynamicPinService.canBeReplayed(id); }


    /**
     * Get Win Count from a Game Pin.
     * @param id ID of the Game Pin to get the Win Count of.
     * @return The number of Wins for a Game.
     */
    @Operation(summary = "Get Win Count from a Game Pin")
    @GetMapping(path = "/wins/{id}")
    int getWinCount(@PathVariable int id) {
        return dynamicPinService.getWinCount(id);
    }


    /**
     * Get Lose Count for a Game Pin.
     * @param id ID of the Game Pin to get the Lose Count of.
     * @return The number of Losses for a Game Pin.
     */
    @Operation(summary = "Get Lose Count for a Game Pin")
    @GetMapping(path = "/losses/{id}")
    int getLoseCount(@PathVariable int id) {
        return dynamicPinService.getLoseCount(id);
    }


    /**
     * Get Rage Quit Count for a Game Pin.
     * Rage Quits are defined by a User Leaving the lobby prior to Winning or Losing.
     * @param id ID of the Game Pin to get the Rage Quit Count of.
     * @return The Number of Rage Quits for a Game Pin
     */
    @Operation(summary = "Get Rage Quit Count for a Game Pin")
    @GetMapping(path = "/rageQuits/{id}")
    int getQuitCounts(@PathVariable int id) {
        return dynamicPinService.getRageQuitCount(id);
    }

    /**
     * Update Chat Pin
     * @param id Pin ID of the pin to be changed
     * @param pin The new pin body
     * @return pin containing the new/changed values
     */
    @Operation(summary = "Update a Game Pin")
    @Transactional
    @PutMapping(path = "/{id}")
    GamePin updateGamePin(@PathVariable int id, @RequestBody GamePin pin) { return dynamicPinService.putGamePin(id, pin); }


    /**
     * Delete Game Pin.
     * <br>Deletes a pin AND all notes created inside that pin.
     * <br>Note: This method is not reachable by frontend.
     * <br>  ↳ Frontend calls delete in PinController. If Game Pin, call this method.
     * @param id Pin ID of the pin to delete
     * @return Success or Failure string
     */
    @Operation(summary = "Delete a Game Pin - also removes users from and deletes the pin's activity")
    @Transactional
    public String deleteGamePin(@PathVariable int id) { return dynamicPinService.deleteGamePin(id); }

}
