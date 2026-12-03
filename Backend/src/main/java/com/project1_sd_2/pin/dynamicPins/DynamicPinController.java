package com.project1_sd_2.pin.dynamicPins;

import java.time.LocalDateTime;
import java.util.List;
import com.project1_sd_2.notes.*;
import com.project1_sd_2.user.*;
import com.project1_sd_2.pin.dynamicPins.lobby.*;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * Class Used for controlling functionality of a Dynamic Pin
 * @author Isaiah Pridie
 */

@RestController
public class DynamicPinController {
    // No inheritance here
        // Most methods for dynamic pins can already use the methods in PinController.java
        // Inherited methods would use pinRepository instead of dynamicPinRepository --> problems

    @Autowired
    DynamicPinService dynamicPinService;

    private static final LocalDateTime MAX_TIME = LocalDateTime.of(9999, 12, 31, 23, 59, 59);


    /**
     * <br>Create New Dynamic Pin
     * <br>Syntax of Body Response:
     * <br>     {                                   <ul>
     *              "PinName:    "String",
     * <br>         "Pin_Long":  Double,
     * <br>         "Pin_Lat":   Double,
     * <br>         "Duration":  Double,
     * <br>         "filterId":  int,           // [1:4]
     * <br>         "subFilter": int,
     * <br>         "Note": {                       <ul>
     *                  "note":     "String",
     * <br>             "user": { "id": "int" }
     * </ul>        },
     * <br>         "Lobby": {                      <ul>
     *                  "Capacity":    "int",
     * <br>             "Title":       "String",
     * <br>             "InviteOnly":  "Boolean"
     * </ul>        }
     * </ul>    }
     * @param dPin JSON Request body for a DynamicPin
     * @return returns a dynamicPin
     */
    @Operation(summary = "Create a dynamic Pin")
    @Transactional
    @PostMapping(path = "/dynamicPins")
    DynamicPin createDynamicPin(@RequestBody DynamicPin dPin) {
        return dynamicPinService.postDynamicPin(dPin);
    } // end post


    /**
     * Get ALL Dynamic Pins.
     * @return A list of DynamicPin objects
     */
    @GetMapping(path = "/dynamicPins")
    List<DynamicPin> getAllPins() {
        return dynamicPinService.getAllDynamicPins();
    }


    /**
     * Update Dynamic Pin
     * @param id Pin ID of the pin to be changed
     * @param newDynPin The new pin body
     * @return pin containing the new/changed values
     */
    @Operation(summary = "Update a Dynamic Pin")
    @Transactional
    @PutMapping(path = "/dynamicPins/{id}")
    DynamicPin updateDynamicPin(@PathVariable int id, @RequestBody DynamicPin newDynPin) {
        return dynamicPinService.putDynamicPin(id, newDynPin);
    }


    /**
     * Delete Dynamic Pin.
     * <br>Deletes a pin AND all notes created inside that pin.
     * <br>Note: This method is not reachable by frontend.
     * <br>  ↳ Frontend calls delete in PinController. If DynamicPin, call this method.
     * @param id Pin ID of the pin to delete
     * @return Success or Failure string
     */
    @Operation(summary = "Delete a Dynamic Pin - also removes users from and deletes the pin's activity")
    @Transactional
    public String deleteDynamicPin(@PathVariable int id) {
        return dynamicPinService.deleteDynamicPin(id);
    }


} // end class
