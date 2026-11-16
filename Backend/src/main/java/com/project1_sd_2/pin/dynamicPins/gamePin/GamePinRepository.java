package com.project1_sd_2.pin.dynamicPins.gamePin;


import com.project1_sd_2.moderation.Moderator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for Game Pin Classes
 *
 * @author Isaiah Pridie
 */

public interface GamePinRepository extends JpaRepository<GamePin, Integer> {

    GamePin findById(int id);

    List<GamePin> findAll();

}
