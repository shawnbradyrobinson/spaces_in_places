package com.project1_sd_2.moderation;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Moderation Repository
 * @author Isaiah Pridie
 */

public interface ModeratorRepository extends JpaRepository<Moderator, Integer> {

    @Transactional
    void deleteByUserId(Integer userId);

    List<Moderator> findByBusyStatus(boolean busyStatus);

    List<Moderator> findByWorkStatus(boolean workStatus);


}