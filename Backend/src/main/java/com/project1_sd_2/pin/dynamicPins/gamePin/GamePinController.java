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

@RestController
public class GamePinController {

    @Autowired
    DynamicPinService dynamicPinService;



    /**
     * <br>Create New Game Pin
     * <br>Syntax of Body Response:
     * <br>     {                                   <ul>
     *              "PinName:      "String",
     * <br>         "Pin_Long":    Double,
     * <br>         "Pin_Lat":     Double,
     * <br>         "Duration":    Double,
     * <br>         "GameSelect":  "Enum_String"
     * <br>         "Note": {                       <ul>
     *                  "note":     "String",
     * <br>             "user": { "id": "int" }
     * </ul>        }
     * <br>         "Lobby": {                      <ul>
     *                  "Capacity":    "int",
     * <br>             "Title":       "String",
     * <br>             "InviteOnly":  "Boolean",
     * </ul>        }
     * </ul>    }
     * @param gPin JSON Request body for a DynamicPin
     * @return returns a GamePin
     */
    @Operation(summary = "Create a Game Pin")
    @Transactional
    @PostMapping(path = "/gamePins")
    GamePin createGamePin(@RequestBody GamePin gPin) {
        return dynamicPinService.postGamePin(gPin);
    } // end post


    /**
     * Get ALL Game Pins.
     * @return A list of Game Pin objects
     */
    @GetMapping(path = "/gamePins")
    List<GamePin> getAllPins() {
        return dynamicPinService.getGamePins();
    }


    /**
     * Update Chat Pin
     * @param id Pin ID of the pin to be changed
     * @param pin The new pin body
     * @return pin containing the new/changed values
     */
    @Operation(summary = "Update a Game Pin")
    @Transactional
    @PutMapping(path = "/gamePins/{id}")
    GamePin updateGamePin(@PathVariable int id, @RequestBody GamePin pin) {
        return dynamicPinService.putGamePin(id, pin);
    }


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
    public String deleteGamePin(@PathVariable int id) {
        return dynamicPinService.deleteGamePin(id);
    }
















}
