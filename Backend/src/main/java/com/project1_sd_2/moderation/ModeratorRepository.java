package com.project1_sd_2.moderation;

import java.util.List;

import com.project1_sd_2.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Moderation Repository
 * @author Isaiah Pridie
 */

public interface ModeratorRepository extends JpaRepository<Moderator, Integer> {

    @Transactional
    void deleteByUserId(Integer userId);


    List<Moderator> findByIsBusy(boolean isBusy);

    List<Moderator> findByOpenToWork(boolean openToWork);

    List<Moderator> findByIsBusyAndOpenToWork(boolean isBusy, boolean openToWork);
}