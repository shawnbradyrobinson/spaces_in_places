package com.project1_sd_2.moderation.moderatorAction;


import com.project1_sd_2.moderation.moderationTask.ModeratorTaskRepository;
import com.project1_sd_2.moderation.moderationTask.ModeratorTaskService;
import com.project1_sd_2.notes.NoteRepository;
import com.project1_sd_2.pin.dynamicPins.chat.ChatRepository;
import com.project1_sd_2.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ModeratorActionService {

    @Autowired
    private ModeratorTaskRepository taskRepository;

    @Autowired
    private ModeratorTaskService modTaskService;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private UserRepository userRepository;

}
