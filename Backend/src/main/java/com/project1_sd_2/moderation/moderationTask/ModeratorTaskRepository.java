package com.project1_sd_2.moderation.moderationTask;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ModeratorTaskRepository extends JpaRepository<ModeratorTask, Integer> {


    ModeratorTask findById(int id);
    ModeratorTask findFirstByFilterId(int filterId);
    ModeratorTask findFirstByFilterIdAndStatus(int filterId, ModeratorTask.TaskStatus status);

    ModeratorTask findByObjectTypeAndObjectId(ModeratorTask.ObjectType objectType, int objectId);

    List<ModeratorTask> findByFilterId(int filterId);

    List<ModeratorTask> findByFilterIdAndStatus(int filterId, ModeratorTask.TaskStatus status);



    @Transactional
    void deleteById(int id);


}
