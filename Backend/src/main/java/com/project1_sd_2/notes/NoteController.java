
package com.project1_sd_2.notes;

import com.project1_sd_2.moderation.Moderator;
import com.project1_sd_2.user.User;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.project1_sd_2.user.UserRepository;
//import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;

import com.project1_sd_2.pin.Pin;
import com.project1_sd_2.pin.PinRepository;
import com.project1_sd_2.savedPins.SavedPinNotificationService;

// For some reason this file has 23 errors even though it doesn't. Sometimes it has 0. It has 0. It is supposed to have 0. TODO: get this shit figured out

/**
 * General Notes Controller
 * @author Isaiah Pridie
 * For some reason this file has 23 errors even though it doesn't. Sometimes it has 0. It has 0. It is supposed to have 0. TODO: get this shit figured out
 */

@RestController
public class NoteController {

    @Autowired
    NoteRepository noteRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PinRepository pinRepository;

    @Autowired
    SavedPinNotificationService savedPinNotificationService;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";
    private static final String failureUserId = "{\"message\":\"failure1\",\"reason\":\"userId_is_null\"}";
    private static final String failure2 = "{\"message\":\"failure2\"}";
    private static final String failureQueue = "{\"message\":\"failure\", \"Reason\":\"ModQueue\"}";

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
    @Operation(summary = "Create a new note")
    @PostMapping(path = {"/notes"})
    public String createNote(@RequestBody Note note/*, HttpSession userSession*/) {     // Public so dynamicPin Class can see it

        // Get user from login. Also ensure a user is using their account
//        Integer userId = (Integer) userSession.getAttribute("keepUserId");      // Yells at me until I make and cast it to Integer
//        if (userId == null) { return failureUserSession; }     // Make sure userSession is still valid
//        User user = userRepository.findById(userId).orElse(null);    // Had to ".orElse(null)" to get error to go again. User cannot be null
//        if (user == null) { return failure2; }

        User user;
        Integer userId = (Integer)note.getUser().getId();    // Pull user out of the sent note objects
        if (userId > 0) { user = userRepository.findById((int)userId); } else { return failureUserId; }


        // Check if parent note exists
        if (note.getParentId() != null) { // If a non-null noteId was passed in
            if (noteRepository.findById(note.getParentId()).isEmpty()) {   // If noteId does not exist in database
                return failure;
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
        if(parentId == null) { return null; }
        List<Note> childNotes = new ArrayList<>();
        int i = 0;
        for (Note note : getAllNotes()) {
            if (note.getParentId() == parentId) {    // If this note is a child of the input note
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
        if (note.getIsFlagged()) {      // If note is flagged
            // Actually isn't necessary: note.setIsFlagged(false);   // Immediately set false --> Prevent note ID from being re-added to Mod Queue
//            if (!Moderator.modQueue.remove(id)) {  // Remove object from moderation queue
//                return failureQueue;
//            }
        }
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
        Note note = noteRepository.findById(id);
        if (note == null) { return failure; }

        note.setIsFlagged(true);    // Flag for Mod to view/act
        noteRepository.save(note);  // Save flagged status
//        Moderator.modQueue.add(id);
        // Do not need to return flag status to front end
        return success;
    }


    // Like a note
    @Operation(summary = "Like a note")
    @PatchMapping(path = "/notes/like/{id}")
    Note likeNote(@PathVariable int id) {
        Note note = noteRepository.findById(id);
        if (note == null) { return null; }

        note.setLikeCount( (note.getLikeCount() + 1) ); // increment
        noteRepository.save(note);  // Save to database
        return note;    // Make sure to update like count on the frontend
    }


    // Dislike a note
    @Operation(summary = "Dislike a note")
    @PatchMapping(path = "/notes/dislike/{id}")
    Note dislikeNote(@PathVariable int id) {
        Note note = noteRepository.findById(id);
        if (note == null) { return null; }

        note.setDislikeCount((note.getDislikeCount() + 1)); // increment
        noteRepository.save(note);  // Save to database
        return note;    // Make sure to update dislike count on the frontend
    }


    // Update (edit) a note
    @Operation(summary = "Update (edit) a note")
    @PatchMapping(path = "/notes/edit_note/{id}")
    Note updateNote(@PathVariable int id, @RequestBody String message) {
        Note note = noteRepository.findById(id);
        if (note == null) {return null; }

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
}
