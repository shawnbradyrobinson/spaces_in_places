package com.project1_sd_2.moderation;

import com.project1_sd_2.notes.NoteRepository;
import com.project1_sd_2.pin.dynamicPins.chat.ChatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ModeratorService {

    @Autowired
    private ModeratorRepository moderatorRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private ChatRepository chatRepository;





    /*
    EXAMPLE

    IN SERVICE CLASS:
    @Autowired
    private DynamicPinRepository dynamicPinRepository;

    public List<DynamicPin> getAllDynamicPins() {
        return dynamicPinRepository.findAll();
    }

    IN CONTROLLER CLASS:

    @Autowired
    private DynamicPinService dynamicPinService;

    @GetMapping("/dynamicPins")
    public List<DynamicPin> getDynamicPins() {
        return dynamicPinService.getAllDynamicPins();
    }
     */

}
