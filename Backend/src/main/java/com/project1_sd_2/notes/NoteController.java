package com.project1_sd_2.notes;

import com.project1_sd_2.user.User;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.project1_sd_2.user.UserRepository;
import jakarta.servlet.http.HttpSession;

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

    @PostMapping(path = "/pins/{pinId}/notes/respondTo", "/pins/{pinId}/notes/respondTo/{parentNoteId}")
    String createNote(@PathVariable Integer pinId, @RequestParam(required = false) Integer parentId, @RequestBody String message, HttpSession userSession) {

        Integer userId = (Integer) userSession.getAttribute("keepUserId");      // Yells at me until I make and cast it to Integer
        User user = userRepository.findById(userId);

        Note note = new Note(); // Create note

        note.setUser(user);         // Note wants a user, not just an id
        note.setParentId(parentId); // if set to null, it is (supposed to be) a root note (first note of a pin)
        note.setLikeCount(0);       // Initialize like count to 0
        note.setDislikeCount(0);    // Initialize dislike count to 0
        note.setIsFlagged(false);   // Initialize as no action needed by mod or admin
        note.set


        noteRepository.save(note);

        return success;
    }


    // Update a note
    Note updateNote(@PathVariable int id, @RequestBody Note request) {
        Note note = noteRepository.findBy
    }



}
