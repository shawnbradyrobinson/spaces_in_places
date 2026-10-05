package com.project1_sd_2.notes;

import com.project1_sd_2.user.User;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.project1_sd_2.user.UserRepository;
import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;

/**
 * General Notes Controller
 * @author Isaiah Pridie
 */

@RestController
public class NoteController {

    @Autowired
    NoteRepository noteRepository;

    @Autowired
    UserRepository userRepository;

    private static final String success = "{\"message\":\"success\"}";
    private static final String failure = "{\"message\":\"failure\"}";

    // @RequestParam and other request information:
    // https://blog.masteringbackend.com/mastering-path-variable-in-spring-boot

    // Create a new note
    // Two different* URLs. First is for root note. Second is for normal note.
        // For the first URL, Spring automatically sets parentNoteId to null.
    @PostMapping(path = {"/pins/{pinId}/notes/new", "/pins/{pinId}/notes/new/{parentNoteId}"})
    String createNote(@PathVariable Integer pinId, @PathVariable(required = false) Integer parentNoteId, @RequestBody String message, HttpSession userSession) {

        Integer userId = (Integer) userSession.getAttribute("keepUserId");      // Yells at me until I make and cast it to Integer
        if (userId == null) { return failure; }     // Make sure userSession is still valid
        User user = userRepository.findById(userId).orElse(null);    // Had to ".orElse(null)" to get error to go again. User cannot be null
        if (user == null) { return failure; }

        // Check if parent note exists
        if (parentNoteId != null) { // If a non-null noteId was passed in
            if (noteRepository.findById((int)parentNoteId) == null) {   // If noteId does not exist in database
                return failure;
            }
        }

        Note note = new Note(); // Create note

//        note.setPin(pinId);       // Removing pin in future
        note.setUser(user);         // Note wants a user, not just an id
        note.setParentId(parentNoteId); // if set to null, it is (supposed to be) a root note (first note of a pin)
        note.setLikeCount(0);       // Initialize like count to 0
        note.setDislikeCount(0);    // Initialize dislike count to 0
        note.setIsFlagged(false);   // Initialize as no action needed by mod or admin
        note.setNote(message);

        noteRepository.save(note);  // Save note to database
        return success;
    }


    // Get number of replies (child notes)
    // Returns the number of child notes a note has
    @GetMapping(path = "/notes/numReplies/{id}")
    int getNumReplies(@PathVariable int id) {
        return noteRepository.countByParentId(id);
    }


    // Get a note by its id
    // Returns a single note
    @GetMapping(path = "/notes/{id}")
    Note getNote(@PathVariable int id) {
        return noteRepository.findById(id);
    }


    // Get all notes
    // Returns ALL notes
    @GetMapping(path = "/notes/all")
    List<Note> getAllNotes() {
        return noteRepository.findAll();
    }

    // Get a specific number of child notes
    // FRONTEND: The correct url is "/notes/<id>/many?numWanted=<Num>
    @GetMapping(path = "/notes/{parentNoteId}/many")
    List<Note> getNumberOfNotes(@PathVariable Integer parentNoteId, @RequestParam("numWanted") int numWanted) {
        if(parentNoteId == null) { return null; }
        List<Note> childNotes = new ArrayList<>();
        int i = 0;
        for (Note note : getAllNotes()) {
            if (note.getParentId() == parentNoteId) {    // If this note is a child of the input note
                i++;
                if (i > numWanted) { break; }   // If List has desired number of objects, break out of loop
                childNotes.add(note);            // Add child note to list of notes to return
            }   // Executes in this order to account for if numWanted = 0
        } // end for
        return childNotes;
    }


    // Delete a note
    // (for now) When a note is deleted, all responding notes are also deleted
    @DeleteMapping(path = "/notes/{id}")
    String deleteNote(@PathVariable int id) {
        Note note = noteRepository.findById(id);
        if (note == null) { return failure; }
        if (note.getIsFlagged()) {      // If note is flagged
            note.setIsFlagged(false);   // Immediately set false --> Prevent note ID from being re-added to Mod Queue
            // TODO: Add method (in future) to remove this id from Mod Queue prior to deleting
            // Also TODO: ADD MOD QUEUE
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
    @PatchMapping(path = "/notes/flag/{id}")
    String flagNote(@PathVariable int id) {
        Note note = noteRepository.findById(id);
        if (note == null) { return failure; }

        note.setIsFlagged(true);    // Flag for Mod to view/act
        noteRepository.save(note);  // Save flagged status
        // TODO: Make a Mod Queue and add this note ID to the queue
        // Do not need to return flag status to front end
        return success;
    }


    // Like a note
    @PatchMapping(path = "/notes/like/{id}")
    Note likeNote(@PathVariable int id) {
        Note note = noteRepository.findById(id);
        if (note == null) { return null; }

        note.setLikeCount( (note.getLikeCount() + 1) ); // increment
        noteRepository.save(note);  // Save note to database
        return note;    // Make sure to update like count on the frontend
    }


    // Dislike a note
    @PatchMapping(path = "/notes/dislike/{id}")
    Note dislikeNote(@PathVariable int id) {
        Note note = noteRepository.findById(id);
        if (note == null) { return null; }

        note.setDislikeCount((note.getDislikeCount() + 1)); // increment
        noteRepository.save(note);  // Save note to database
        return note;    // Make sure to update dislike count on the frontend
    }


    // Update (edit) a note
    @PatchMapping(path = "/notes/edit_note/{id}")
    Note updateNote(@PathVariable int id, @RequestBody String message) {
        Note note = noteRepository.findById(id);
        if (note == null) {return null; }

        note.setNote(message);      // Update Note
        noteRepository.save(note);  // Save to database
        return note;    // Return note to frontend to reflect change
    }
}