package com.project1_sd_2.notes;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;


public interface NoteRepository extends JpaRepository<Note, Integer> {

    @Transactional
    Note findById(int id);

    // return note who is responding to this note (child note(s))
      // Example:   (Convince myself this will work)
        // Note A --> ID = 1, PID = NULL
        // Note B --> ID = 2, PID = 1
        // Note B is a response to Note A
        // findByParentId(1) returns notes who have "1" set as PID, i.e. Note B
    // WARNING: IF MULTIPLE CHILD NOTES EXIST, THIS WILL RETURN A LIST CONTAINING ALL CHILD NOTES
    Note findByParentId(Integer parentId);

    // Same as the method directly above, but returns one child note at a time
    Note findFirstByParentId(Integer parentId);

    Note findFirstByOrderByIdDesc();

    // Return number of replies (child notes) a note has
    Integer countByParentId(Integer parentId);

    void deleteById(int id);

}
