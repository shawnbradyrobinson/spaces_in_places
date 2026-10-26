package com.project1_sd_2.pinParticipant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// changed from public class to public interface. Also commented out code - Isaiah
public interface PinParticipantRepository
    extends JpaRepository<PinParticipant, Integer>{
//
//    PinParticipant findById(int id);
//
//    List<PinParticipant> findById(int pinId);
//
//    List<PinParticipant> findByUserId(int userId);
//
//    PinParticipant findByPinIdAndUserId(int pinId, userId);
//
//    boolean existsByPinIdAndUserId(int pinId, userId);
//
//    @Transactional
//    void deleteById(userId);
//
//    @Transactional
//    void deleteByUserId(userId);

    
    }
