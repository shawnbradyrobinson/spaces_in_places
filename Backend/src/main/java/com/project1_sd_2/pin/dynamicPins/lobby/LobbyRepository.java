package com.project1_sd_2.pin.dynamicPins.lobby;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * @author Isaiah Pridie
 */

public interface LobbyRepository extends JpaRepository<Lobby, Integer> {

    Lobby findById(int id);

    @Transactional
    void deleteById(int id);
}
