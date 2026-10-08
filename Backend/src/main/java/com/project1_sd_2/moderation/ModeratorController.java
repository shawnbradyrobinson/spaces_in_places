package com.project1_sd_2.moderation;

import com.project1_sd_2.moderation.Moderator;
import com.project1_sd_2.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.project1_sd_2.user.UserRepository;
//import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * General Moderator Controller
 * @author Isaiah Pridie
 */

@RestController
public class ModeratorController {

    @Autowired
    ModeratorRepository moderatorRepository;

    @Autowired
    UserRepository userRepository;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";


    // Create a new mod
    @PostMapping(path = "/moderation/post/mod/{userId}")
    String createMod(@PathVariable Integer userId) {
        if (userId == null) { return failure; }

        User user = userRepository.findById(userId).orElse(null);
        Moderator mod = new Moderator();
        mod.setMod(user);   // Create Mod in ModTable based off UserId

        mod.setTask(null);          // Currently no task
        mod.setIsBusy(false);       // Currently not busy with a task
        mod.setOpenToWork(false);   // Currently not open to work

        moderatorRepository.save(mod);

        return success;
    }


    // Returns true if moderator is busy with another task, else false.
    @GetMapping(path = "/moderator/busyStatus/{modId}")
    boolean checkIfBusy(@PathVariable Integer modId) {
        Moderator mod = moderatorRepository.findById(modId).orElse(null);

        Objects.requireNonNull(mod);    // Allegedly good for checking nulls
        return mod.getIsBusy();
    }


    // Returns false is moderator is not open to working, else true.
    @GetMapping(path = "/moderator/openToWork/{modId}")
    boolean checkIfOpenToWork(@PathVariable Integer modId) {
        Moderator mod = moderatorRepository.findById(modId).orElse(null);

        Objects.requireNonNull(mod);    // Allegedly good for checking nulls
        return mod.getOpenToWork();
    }


    @GetMapping(path = "/moderator/isMod/{userId}")
    Boolean checkIfMod(@PathVariable Integer userId) {
        if(userId == null) { return null; }

        Moderator mod = moderatorRepository.findById(userId).orElse(null);

        // If User is not in Moderator Table, return false (not a mod)
        if (mod == null) { return false; }
        // else return true (is a mod)
        return true;
    }


    // Return the current task assigned to a moderator
    @GetMapping(path = "/moderator/getTask/{modId}")
    Integer getTask(@PathVariable Integer modId) {
        if (modId == null) { return null; }
        Moderator mod = moderatorRepository.findById(modId).orElse(null);
        Objects.requireNonNull(mod);

        return mod.getTask();
    }


    // Change if moderator is busy with a task or not
    @PatchMapping(path = "/moderator/changeBusy/{modId}")
    void toggleIsBusy(@PathVariable Integer modId) {
        Moderator mod = moderatorRepository.findById(modId).orElse(null);
        Objects.requireNonNull(mod);

        mod.setIsBusy(!mod.getIsBusy());    // toggle boolean
        moderatorRepository.save(mod);      // save to database

        assignTask();   // Try to assign a task to available moderators
    }


    @PatchMapping(path = "/moderator/changeCanWork/{modId}")
    void toggleCanWork(@PathVariable Integer modId) {
        Moderator mod = moderatorRepository.findById(modId).orElse(null);
        Objects.requireNonNull(mod);

        mod.setOpenToWork(!mod.getOpenToWork());    // toggle boolean
        moderatorRepository.save(mod);

        assignTask();   // Try to assign a task to available moderators
    }


    @PatchMapping(path = "/moderator/taskResolved/{modId}")
    void taskResolved(@PathVariable Integer modId) {
        Moderator mod = moderatorRepository.findById(modId).orElse(null);
        Objects.requireNonNull(mod);

        mod.setTask(null);      // Clear task assigned to moderator
        mod.setIsBusy(false);   // Moderator no longer busy
        moderatorRepository.save(mod);  // Save status of assigned task
        assignTask();
    }


    // TODO: Discuss with team and verify if this is how we want to operate the modQueue
    // When a moderator updates their status or the taskQueue is updated, call this method
    void assignTask() {
        // Find all moderators that are not busy AND are available to work
        List<Moderator> modsAvailable = moderatorRepository.findByIsBusyAndOpenToWork(false, true);

        for (Moderator moderator : modsAvailable) { // Iterate through list of available mods

            if (Moderator.modQueue.peek() == null) {break;} // If no more tasks in the queue, stop

            moderator.setTask(Moderator.modQueue.poll());   // Take out top queued task and assign to moderator
            moderator.setIsBusy(true);    // Set to busy
            moderatorRepository.save(moderator);            // Save status of moderator to database
        }   // end for
    }   // end assignTask()


}   // end class


