
package com.project1_sd_2.notes;

import com.project1_sd_2.moderation.Moderator;
import com.project1_sd_2.moderation.moderationTask.ModeratorTask;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskRepository;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskService;
import com.project1_sd_2.user.User;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.project1_sd_2.user.UserRepository;
//import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;

import com.project1_sd_2.pin.Pin;
import com.project1_sd_2.pin.PinRepository;
import com.project1_sd_2.savedPins.SavedPinNotificationService;
import org.springframework.web.server.ResponseStatusException;

// For some reason this file has 23 errors even though it doesn't. Sometimes it has 0. It has 0. It is supposed to have 0. TODO: get this shit figured out

/**
 * General Notes Controller
 * @author Isaiah Pridie
 * For some reason this file has 23 errors even though it doesn't. Sometimes it has 0. It has 0. It is supposed to have 0. TODO: get this shit figured out
 */

@RestController
public class NoteController {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PinRepository pinRepository;

    @Autowired
    private ModeratorTaskRepository modTaskRepository;

    @Autowired
    private ModeratorTaskService modTaskService;

    @Autowired
    private SavedPinNotificationService savedPinNotificationService;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";


    // @RequestParam and other request information:
    // https://blog.masteringbackend.com/mastering-path-variable-in-spring-boot


    /*
        Create a new note

        For a root note:
        {
        "user": { "id": x },
        "note": "Enter note here"
        }

        For responding note:
        {
        "user": { "id": x },
        "parentId": <integer>,
        "note": "Enter note here"
        }
     */
    @Transactional
    @Operation(summary = "Create a new note")
    @PostMapping(path = {"/notes"})
    public String createNote(@RequestBody Note note) {     // Public so dynamicPin Class can see it

        if (note == null) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Create New Note. Note Input Field is Empty (was null). " ); }

        User user;
        int userId = (Integer)note.getUser().getId();    // Pull User out of Note
        if (userId < 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Create New Note. User Id is not valid (was null or 0). " ); }
        user = userRepository.findById(userId);

        // Check if parent note exists  --> Ensure Note Tree Structure does not become broken
        if (note.getParentId() != null) { // If not a Root Note, check if Parent Note exists  (Check if parent ID is null)
            Note parentNote = noteRepository.findById((int)note.getParentId());
            if (parentNote == null) {   // If noteId does not exist in database
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Create New Note. Parent Note does not exist for the found Parent Note ID. (AKA the note that is being responded to is not in the Database). (Parent Note was null). " );
            }
        }

        // Set remaining fields
        note.setUser(user);         // Note wants a user, not just an id
        note.setLikeCount(0);       // Initialize like count to 0
        note.setDislikeCount(0);    // Initialize dislike count to 0
        note.setIsFlagged(false);   // Initialize as no action needed by mod or admin

        // Saved Pins: find which pin this reply belongs to
        Integer pinId = findPinIdForReply(note.getParentId());

        noteRepository.save(note);  // Save note to database

        // Saved Pins: notify users who saved the pin
        if (pinId != null) {
            savedPinNotificationService.notifyReply(pinId, note.getId());
        }

        return success;
    }


    // Get number of replies (child notes)
    // Returns the number of child notes a note has
    @Operation(summary = "Get number of replies (child notes)")
    @GetMapping(path = "/notes/numReplies/{id}")
    int getNumReplies(@PathVariable int id) {
        return noteRepository.countByParentId(id);
    }


    // Get a note by its id
    // Returns a single note
    @Operation(summary = "Get a note by its id")
    @GetMapping(path = "/notes/{id}")
    Note getNote(@PathVariable int id) {
        return noteRepository.findById(id);
    }


    // Get all notes
    // Returns ALL notes
    @Operation(summary = "Get all notes")
    @GetMapping(path = "/notes/all")
    List<Note> getAllNotes() {
        return noteRepository.findAll();
    }


    // Get a specific number of child notes
    // FRONTEND: The correct url is "/notes/<id>/many?numWanted=<Num>"
    @Operation(summary = "Get a specific number of child notes")
    @GetMapping(path = "/notes/{parentId}/many")
    List<Note> getNumberOfNotes(@PathVariable Integer parentId, @RequestParam("numWanted") int numWanted) {
        if( (parentId == null) || (parentId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to get a specific number of child notes. Entered Note ID not valid (was null, 0, or negative). ");
        }
        List<Note> childNotes = new ArrayList<>();
        int i = 0;
        for (Note note : getAllNotes()) {
            if (parentId.equals(note.getParentId())) {    // If this note is a child of the input note
                i++;
                if (i > numWanted) { break; }   // If List has desired number of objects, break out of loop
                childNotes.add(note);            // Add child note to list of notes to return
            }   // Executes in this order to account for if numWanted = 0
        } // end for
        return childNotes;
    }


    // Delete a note by ID
    // (for now) When a note is deleted, all responding notes are also deleted
    @Operation(summary = "Delete a note by ID")
    @DeleteMapping(path = "/notes/{id}")
    public String deleteNote(@PathVariable int id) {
        Note note = noteRepository.findById(id);
        if (note == null) { return failure; }

        // Check if note is a moderator task. If yes then delete the task
        ModeratorTask task = modTaskRepository.findByObjectTypeAndObjectId(ModeratorTask.ObjectType.NOTE, id);
        if (task != null) { modTaskService.deleteTask(task.getId()); }
//
        // Delete child notes
        while (noteRepository.findFirstByParentId(id) != null) { // After deleting a child, come back and check for other children
            Note childNote = noteRepository.findFirstByParentId(id); // Returns child of note being deleted
            if (childNote != null) {    // If child note(s) exists, recursively check and delete child notes
                deleteNote(childNote.getId());
            }
        }
        noteRepository.deleteById(id);  // Delete note from database
        return success;
    }


    // Flag a note
    @Operation(summary = "Flag a note to be moderated. Flagged object will be added to moderation queue.")
    @PatchMapping(path = "/notes/flag/{id}")
    String flagNote(@PathVariable int id) {
        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Flagging a Note Failed. Note ID does not exist. (was 0 or negative) ");
        }

        Note note = noteRepository.findById(id);
        if (note == null) {
            /*return failure;*/
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Flagging a Note Failed. Note for the entered Note ID does not exist. (was null) ");
        }

        note.setIsFlagged(true);    // Flag for Mod to view/act
        noteRepository.save(note);  // Save flagged status

        // Check if a moderator task already exists for this object
        ModeratorTask taskCheck;
        taskCheck = modTaskRepository.findByObjectTypeAndObjectId(ModeratorTask.ObjectType.NOTE, id);
        if (taskCheck != null) { return success; }  // A task for this object already exists

        // Make post to Moderator Task Table
        ModeratorTask task = new ModeratorTask();   // Create a task object to past to post method

            // Set filter ID
                // Recursively find root note
                int rootNoteId = getRootNoteId(id);

                // Get Pin By Note ID
                Pin pin = pinRepository.findByNote_Id(rootNoteId);
                if (pin == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Flagging a Note Failed. Pin of Note does not exist. (was null). Root Note ID: " + rootNoteId); }

                // Get Pin FilterID
                int filterId = pin.getFilterId();
                if (filterId <= 0) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Flagging a Note Failed. FilterID of Pin of Note does not exist. (was 0 or negative). Filter ID: " + filterId); }

                // Set filterId
                task.setFilterId(filterId);

            // Set Object Type  (note)
            task.setObjectType(ModeratorTask.ObjectType.NOTE);

            // Set Object ID
            task.setObjectId(id);

            // Set default fields and save to task repository
            modTaskService.postMethod(task);

        // Reset note flag back to false
        note.setIsFlagged(false);    // Flag for Mod to view/act
        noteRepository.save(note);  // Save flagged status

        // Do not need to return flag status to front end
        return success;
    }


    // Like a note
    @Operation(summary = "Like a note")
    @PatchMapping(path = "/notes/like/{id}")
    Note likeNote(@PathVariable int id) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Like a Note. Invalid Note ID (was 0 or negative). "); }
        Note note = noteRepository.findById(id);
        if (note == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Like a Note. Note of Note ID does not exist (was null). "); }

        note.setLikeCount( (note.getLikeCount() + 1) ); // increment
        noteRepository.save(note);  // Save to database
        return note;    // Make sure to update like count on the frontend
    }


    // Dislike a note
    @Operation(summary = "Dislike a note")
    @PatchMapping(path = "/notes/dislike/{id}")
    Note dislikeNote(@PathVariable int id) {
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Dislike a Note. Invalid Note ID (was 0 or negative). "); }
        Note note = noteRepository.findById(id);
        if (note == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Dislike a Note. Note of Note ID does not exist (was null). "); }

        note.setDislikeCount((note.getDislikeCount() + 1)); // increment
        noteRepository.save(note);  // Save to database
        return note;    // Make sure to update dislike count on the frontend
    }


    // Update (edit) a note
    @Operation(summary = "Update (edit) a note")
    @PatchMapping(path = "/notes/edit_note/{id}")
    Note updateNote(@PathVariable int id, @RequestBody String message) {
        if ( (message == null) || (message.isEmpty()) ) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Edit Note. New text missing or empty (was null or empty). "); }
        if (id <= 0) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Edit Note. Invalid Note ID (was 0 or negative). "); }
        Note note = noteRepository.findById(id);
        if (note == null) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Failed to Edit Note. Note of Note ID does not exist (was null). "); }

        note.setNote(message);      // Update Note
        noteRepository.save(note);  // Save to database
        return note;    // Return note to frontend to reflect change
    }


    // Saved Pins: find the pin associated with a reply
    private Integer findPinIdForReply(Integer parentId) {

        if (parentId == null) {
            return null;
        }

        // Get the note being replied to
        Note current = noteRepository.findById(parentId).orElse(null);

        // Follow parent notes until we reach the original note
        int depth = 0;

        while (current != null && current.getParentId() != null && depth++ < 100) {
            current = noteRepository.findById(current.getParentId()).orElse(null);
        }

        if (current == null || current.getParentId() != null) {
            return null;
        }

        // Find the pin connected to the original note
        for (Pin pin : pinRepository.findAll()) {
            if (pin.getNote() != null &&
                    pin.getNote().getId() == current.getId()) {
                return pin.getId();
            }
        }

        return null;
    }


    // Helper Methods //

    /**
     *      Enter a note ID. Grab the Note Object. Grab the Notes' Parent ID.
     * <br> Do this recursively until the root note is reached
     *
     * @param currentNoteId ID of the current note in the method call
     * @return The Root Note ID of a note tree
     */
    int getRootNoteId(Integer currentNoteId) {
        if ( (currentNoteId == null ) || (currentNoteId <= 0) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Report Note. Current Note ID is not recognized. (was 0, negative, or null) " );
        }

        Note currentNote = getNote(currentNoteId);
        if (currentNote == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to Report Note. Current Note is not recognized. (was null) " );
        }

        Integer nextNoteId = currentNote.getParentId(); // Type integer because Parent ID of root note WILL be null
        if (nextNoteId == null) {   // If Current Notes' parent Note ID is null, then Current Note is the Root Note
            return currentNoteId;
        } else {
            // Recursively travel up the note tree (and move down the call stack) until the root note is reached
            return getRootNoteId(nextNoteId);
        }
    }   // End Find Root Note Helper Method


}   // end class
