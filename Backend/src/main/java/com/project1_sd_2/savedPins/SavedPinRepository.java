package com.project1_sd_2.savedPins;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/** Database operations for saved activities and their history. */
@Repository
public interface SavedPinRepository extends JpaRepository<SavedPin, Integer> {

    // Newest saved activities first, including archived ones
    List<SavedPin> findByUser_IdOrderBySavedAtDesc(int userId);

    // Prevent duplicate saves; also finds a pin after it has been archived
    Optional<SavedPin> findByUser_IdAndOriginalPinId(int userId, int pinId);

    // Find subscribers when a reply is added to an activity
    List<SavedPin> findByOriginalPinIdAndArchivedFalse(int pinId);
}