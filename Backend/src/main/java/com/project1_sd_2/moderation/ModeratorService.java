package com.project1_sd_2.moderation;

import com.project1_sd_2.notes.NoteRepository;
import com.project1_sd_2.pin.dynamicPins.chat.ChatRepository;
import com.project1_sd_2.user.User;
import com.project1_sd_2.user.UserController;
import com.project1_sd_2.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ModeratorService {

    @Autowired
    private ModeratorRepository moderatorRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private UserRepository userRepository;


    /**
     * Create a new moderator
     * Pull in a user from the
     * @param mod Moderator request body as an input for creating a new mod
     * @return The new Moderator object
     */
    Moderator createMod(Moderator mod) {

        // Check request body
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect request body for Mod Post (was null) "); }
        if (mod.getUserId() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect User ID field entered (was 0) "); }

        // Check user
        User user = userRepository.findById(mod.getUserId());
        if (user == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "A User does not exist for entered User ID (User was null) "); }

        // Check filter
        if (mod.getModFilter() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect ModFilter ID field entered (was 0) "); }
        // TODO: check if filter actually exists

        mod.setTask(null);  // No task assigned
        mod.setUser(user);  // Lock in user

        // Update and save user type status
        user.setUserType('M');
        userRepository.save(user);

        moderatorRepository.save(mod);
        return mod;
    }


    /**
     * Get a list of all current moderators
     * @return A list of all moderators
     */
    List<Moderator> listAllMods() {
        return moderatorRepository.findAll();
    }


    /**
     * Find and return a moderator by a modId
     * @param id ID of the moderator object wanting to get
     * @return A Moderator object with the entered ID
     */
    Moderator getModById(int id) {
        if (id == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect Mod ID entered (was 0) "); }
        Moderator mod = moderatorRepository.findById(id);
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "A Moderator does not exist for entered Mod ID (Mod was null) "); }

        return mod;
    }


    /**
     * Find and return a Moderator by a userId
     * @param userId ID of the User object inside the Moderator object
     * @return A Moderator object with the entered userId
     */
    Moderator getModByUserId(int userId) {
        if (userId == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect User ID field entered (was 0) "); }
        Moderator mod = moderatorRepository.findByUser_id(userId);
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "A Moderator does not exist for entered User ID (User was null) "); }

        return mod;
    }


    /**
     * Change the assigned filter of a Moderator
     * @param body Request Body holding necessary fields to change filter of a moderator
     */
    void changeFilter(Moderator body) {
        if (body == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect request body (was null) "); }
        if (body.getModFilter() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect ModFilter ID field entered (was 0) "); }
        if (body.getId() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect Mod ID field entered (was 0) "); }
        Moderator mod = moderatorRepository.findById(body.getId());
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "A Moderator does not exist for entered Mod ID (Mod was null) "); }

        if (mod.getModFilter() == body.getModFilter()) { return; }  // If changing it to the same filter, prevent an extra DB access and return

        mod.setModFilter(body.getModFilter());  // assign new filter
        moderatorRepository.save(mod);
    }


    // TODO: Change to correct checks. Interact with ModeratorTask to add next available task.
    Moderator assignTask(Moderator body) {
        if (body == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect request body (was null) "); }
        if (body.getModFilter() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect ModFilter ID field entered (was 0) "); }
        if (body.getId() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect Mod ID field entered (was 0) "); }
        Moderator mod = moderatorRepository.findById(body.getId());
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "A Moderator does not exist for entered Mod ID (Mod was null) "); }

        return mod;
    }





    /*
    EXAMPLE

    IN SERVICE CLASS:
    @Autowired
    private DynamicPinRepository dynamicPinRepository;

    public List<DynamicPin> getAllDynamicPins() {
        return dynamicPinRepository.findAll();
    }

    IN CONTROLLER CLASS:

    @Autowired
    private DynamicPinService dynamicPinService;

    @GetMapping("/dynamicPins")
    public List<DynamicPin> getDynamicPins() {
        return dynamicPinService.getAllDynamicPins();
    }
     */

}
