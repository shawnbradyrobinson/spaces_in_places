
package com.project1_sd_2.rsvPin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

/**
 * Gives RSVP pins access to the database.
 */
public interface RSVPinRepository
        extends JpaRepository<RSVPin, Integer> {

    // Get RSVP pins made by a specific user
    List<RSVPin> findByUser_Id(int userId);

    // Get RSVP pins that a user has joined
    @Query("SELECT DISTINCT p FROM RSVPin p " +
           "JOIN p.participantIds participantId " +
           "WHERE participantId = :userId")
    List<RSVPin> findByParticipantUserId(
            @Param("userId") int userId
    );

    // Check if a user has joined an RSVP pin
    @Query("SELECT COUNT(p) FROM RSVPin p " +
           "JOIN p.participantIds participantId " +
           "WHERE p.id = :pinId AND participantId = :userId")
    long countUserRSVP(
            @Param("pinId") int pinId,
            @Param("userId") int userId
    );

    // Lock the pin while changing its RSVP list
    // Helps prevent multiple users taking the last spot
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM RSVPin p WHERE p.id = :id")
    Optional<RSVPin> findByIdForUpdate(
            @Param("id") int id
    );
}
