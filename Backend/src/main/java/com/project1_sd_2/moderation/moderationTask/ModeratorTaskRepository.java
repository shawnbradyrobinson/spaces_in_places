package com.project1_sd_2.moderation.moderationTask;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface ModeratorTaskRepository extends JpaRepository<ModeratorTask, Integer> {


    ModeratorTask findById(int id);
    ModeratorTask findFirstByFilterId(int filterId);
    ModeratorTask findFirstByFilterIdAndStatus(int filterId, TaskStatus status)

    @Transactional
    void deleteById(int id);


}
