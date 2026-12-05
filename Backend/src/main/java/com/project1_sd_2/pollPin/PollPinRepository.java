package com.project1_sd_2.pollPin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

/**
 * Gives poll pins access to the database.
 */
public interface PollPinRepository
        extends JpaRepository<PollPin, Integer> {

    // Get polls created by a specific user
    List<PollPin> findByUser_Id(int userId);

    // Get polls that have not expired
    List<PollPin> findByExpirationTimeAfter(
            LocalDateTime expirationTime
    );

    // Lock the poll while votes or duration are being changed
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PollPin p WHERE p.id = :id")
    Optional<PollPin> findByIdForUpdate(
            @Param("id") int id
    );
}