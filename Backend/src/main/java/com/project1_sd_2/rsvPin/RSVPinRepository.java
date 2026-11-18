
package com.project1_sd_2.rsvPin;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Gives RSVP pins access to the database.
 */
public interface RSVPinRepository
        extends JpaRepository<RSVPin, Integer> {

    // Find RSVP pins created by a specific user.
    List<RSVPin> findByUser_Id(int userId);

    // TODO: Add a query to find all RSVP pins
    // that a specific user has joined.
}
