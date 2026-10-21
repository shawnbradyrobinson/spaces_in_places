
package com.project1_sd_2.savedPins;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for saved pins.
 *
 * Handles database operations involving saved pins.
 * Spring automatically generates the queries based
 * on the method names.
 */
@Repository
public interface SavedPinRepository
        extends JpaRepository<SavedPin, Integer> {

    // Get all saved pins belonging to a specific user
    // Ordered by newest saved pin first
    List<SavedPin> findByUser_IdOrderBySavedAtDesc(int userId);

    // Find a specific pin saved by a specific user
    // Also used to prevent saving the same pin twice
    Optional<SavedPin> findByUser_IdAndPin_Id(
            int userId,
            int pinId
    );

    // Find all users who have saved a particular pin
    // Used when sending notifications about new replies
    List<SavedPin> findByPin_Id(int pinId);

    // TODO: Add query to find saved pins by filter

    // TODO: Add a better history query
    // Current history only checks expired pins

    // TODO: Figure out how to store notification history
}
