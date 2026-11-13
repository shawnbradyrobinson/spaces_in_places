
package com.project1_sd_2.pin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import java.util.List;

/**
 * Gives the Pin table access to the database.
 * @author Marian Eluszkiewicz
 * @author Isaiah Pridie
 */
public interface PinRepository extends JpaRepository<Pin, Integer> {

    Pin findById(int id);

    Pin findByNote_Id(int noteId);

    List<Pin> findByUserId(int userId);

    List<Pin> findByExpirationTimeAfter(LocalDateTime currentTime);

    @Transactional
    void deleteById(int id);

    List<Pin> findByUser_Id(int userId);

    boolean existsBySubFilter_Id(int subFilterId);
}
