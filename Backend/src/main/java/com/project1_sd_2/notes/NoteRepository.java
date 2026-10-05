package com.project1_sd_2.notes;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;


public interface NoteRepository extends JpaRepository<Note, Integer> {

    @Transactional
    Note findById(int id);

    void deleteById(int id);
}
