package com.project1_sd_2.moderation;

import java.util.List;

import com.project1_sd_2.user.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Moderation Repository
 * @author Isaiah Pridie
 */

public interface ModeratorRepository extends JpaRepository<Moderator, Integer> {

    @Transactional
    void deleteById(int id);

    Moderator findByTask_id(int taskId);

    Moderator findByUser_id(int userId);

    Moderator findById(int id);

    boolean existsById(int id);

//    List<Moderator> findAll();

    List<Moderator> findByModFilter(int modFilter);

//    List<Moderator> findByIsBusy(boolean isBusy);

//    List<Moderator> findByOpenToWork(boolean openToWork);

//    List<Moderator> findByIsBusyAndOpenToWork(boolean isBusy, boolean openToWork);
}