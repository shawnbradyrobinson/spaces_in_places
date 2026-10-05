package com.project1_sd_2.pin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gives the Pin table access to the database.
 */
public interface PinRepository extends JpaRepository<Pin, Integer> {

    Pin findById(int id);

    @Transactional
    void deleteById(int id);
}