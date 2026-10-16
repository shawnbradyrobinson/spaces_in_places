package com.project1_sd_2.pin;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handles requests involving pins.
 */
@RestController
public class PinController {

    @Autowired
    PinRepository pinRepository;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";


    // Get all pins
    @GetMapping(path = "/pins")
    List<Pin> getAllPins() {
        return pinRepository.findAll();
    }


    // Get a specific pin
    @GetMapping(path = "/pins/{id}")
    Pin getPinById(@PathVariable int id) {
        return pinRepository.findById(id);
    }


    // Create a pin
    @PostMapping(path = "/pins")
    Pin createPin(@RequestBody Pin pin) {

        if (pin == null) {
            return null;
        }

        pinRepository.save(pin);

        return pin;
    }


    // Update a pin
    @PutMapping(path = "/pins/{id}")
    Pin updatePin(@PathVariable int id, @RequestBody Pin request) {

        Pin pin = pinRepository.findById(id);

        if (pin == null) {
            return null;
        }

        pin.setPinName(request.getPinName());
        pin.setPinLong(request.getPinLong());
        pin.setPinLat(request.getPinLat());
        pin.setUserId(request.getUserId());
        pin.setNoteParentId(request.getNoteParentId());
        pin.setFilterId(request.getFilterId());

        pinRepository.save(pin);

        return pinRepository.findById(id);
    }


    // Delete a pin
    @DeleteMapping(path = "/pins/{id}")
    String deletePin(@PathVariable int id) {

        Pin pin = pinRepository.findById(id);

        if (pin == null) {
            return failure;
        }

        pinRepository.deleteById(id);

        return success;
    }




}