package com.project1_sd_2.moderation;

import com.project1_sd_2.moderation.moderationTask.ModeratorTask;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskController;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskRepository;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskService;
import com.project1_sd_2.notes.NoteRepository;
import com.project1_sd_2.pin.dynamicPins.chat.ChatRepository;
import com.project1_sd_2.user.User;
import com.project1_sd_2.user.UserController;
import com.project1_sd_2.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    @Autowired
    private ModeratorTaskService modTaskService;

    @Autowired
    private ModeratorTaskController modTaskController;

    @Autowired
    private ModeratorTaskRepository modTaskRepository;


    /**
     * Create a new moderator
     * Pull in a user from the
     * @param mod Moderator request body as an input for creating a new mod
     * @return The new Moderator object
     */
    public Moderator createMod(Moderator mod, int modId) {

        checkModId(modId);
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
    public List<Moderator> listAllMods(int modId) {
        checkModId(modId);
        return moderatorRepository.findAll();
    }


    /**
     * Find and return a moderator by a modId
     * @param id ID of the moderator object wanting to get
     * @return A Moderator object with the entered ID
     */
    public Moderator getModById(int id, int modId) {
        checkModId(modId);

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
    public Moderator getModByUserId(int userId, int modId) {
        checkModId(modId);
        if (userId == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect User ID field entered (was 0) "); }
        Moderator mod = moderatorRepository.findByUser_id(userId);
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "A Moderator does not exist for entered User ID (User was null) "); }

        return mod;
    }


    /**
     * Change the assigned filter of a Moderator
     * @param body Request Body holding necessary fields to change filter of a moderator
     */
    public void changeFilter(Moderator body, int modId) {
        checkModId(modId);
        if (body == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect request body (was null) "); }
        if (body.getModFilter() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect ModFilter ID field entered (was 0) "); }
        if (body.getId() == 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empty or incorrect Mod ID field entered (was 0) "); }
        Moderator mod = moderatorRepository.findById(body.getId());
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "A Moderator does not exist for entered Mod ID (Mod was null) "); }

        if (mod.getModFilter() == body.getModFilter()) { return; }  // If changing it to the same filter, prevent an extra DB access and return

        mod.setModFilter(body.getModFilter());  // assign new filter
        moderatorRepository.save(mod);
    }


    // TODO:
    public Moderator assignTask(Moderator body, int modId) {

        // Check inputs
        checkModId(modId);
        if (body == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Assign Moderator a Task Failed. Empty or incorrect request body. (was null) "); }
        if (body.getId() <= 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Assign Moderator a Task Failed. Moderator ID Invalid. (was 0 or negative) "); }

        // Grab mod from Database
        Moderator mod = moderatorRepository.findById(body.getId());
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Assign Moderator a Task Failed. Moderator Does Not Exist for Entered Mod ID (Mod object from database was null) "); }

        // Check if mod already has a task
        if (mod.getTask() != null) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Assign Moderator a Task Failed. Moderator is Already Assigned a Task. "); }

        // Grab oldest queued task with mod's filterId
        ModeratorTask task = modTaskService.getNextTask(mod.getModFilter());
        if (task == null) { return mod; }   // If no task exist, return mod without assignment

        // Change Task Status to ASSIGNED
        task.setTaskStatus(ModeratorTask.TaskStatus.ASSIGNED);
        modTaskRepository.save(task);

        // Assign the task to the moderator
        mod.setTask(task);
        moderatorRepository.save(mod);

        return mod;
    }


    // Delete task from ModeratorTask Table
    @Transactional
    public void deleteTask(int id, int modId) {

        // Check Inputs
        checkModId(modId);
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Complete Task. Empty or incorrect request body. (was null) "); }
        Moderator mod = moderatorRepository.findById(id);
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Complete Task. Moderator does not exist for the Mod ID entered. (was null) "); }

        ModeratorTask task = mod.getTask();
        if (task == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Complete Task. Moderator does not have an assigned task. (was null) "); }
        int taskId = task.getId();
        if (taskId <= 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Complete Task. Task of Moderator has an invalid Task ID. (was 0 or negative) " ); }

        // Remove Relationship      Not doing so causes SpringBoot/Hibernate to bitch and moan in the form of exceptions
        mod.setTask(null);
        moderatorRepository.save(mod);

        // Delete Task
        modTaskService.deleteTask(taskId);

        mod.setTask(null);  // Unassign task from moderator
        moderatorRepository.save(mod);
    }


    // Remove a Moderator from the Moderator Table
    @Transactional
    public void removeModerator(int id, int modId) {

        // Check inputs
        checkModId(modId);
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Remove Moderator. ID of Moderator to be removed is invalid. (was 0 or negative) "); }

        Moderator mod = moderatorRepository.findById(id);
        if (mod == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Remove Moderator. Moderator does not exist for the Mod ID entered. (was null) "); }

        User user = mod.getUser();
        if (user == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Remove Moderator. User does not exist for the Moderator entered. (was null) "); }

        // Remove relationship with User Table
        mod.setUser(null);

        // Check if moderator is assigned to a task
        ModeratorTask task = mod.getTask();
        if (task != null) {
            // Unassign and requeue task
            task.setTaskStatus(ModeratorTask.TaskStatus.QUEUED);
            modTaskRepository.save(task);
        }

        moderatorRepository.deleteById(id); // Delete moderator

        // Change user back to a normal user
        user.setUserType('U');
        userRepository.save(user);
    }









    // Helper Methods

    // Check if entered moderator ID exists inside the Moderator Table
    private void checkModId(int modId) {
        boolean modExists = moderatorRepository.existsById(modId);  // True if mod exists, else false
        if (modExists) {
            return;
        } else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "ACCESS DENIED\nREASON: Entered ID Does Not Have Moderator Privileges");
        }
    }

}
