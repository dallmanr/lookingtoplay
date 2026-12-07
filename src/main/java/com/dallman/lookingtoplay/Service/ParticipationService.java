package com.dallman.lookingtoplay.service;

import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.repository.ParticipationRepository;
import com.dallman.lookingtoplay.user.User;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ParticipationService {

    private final ParticipationRepository participationRepository;

    public ParticipationService(ParticipationRepository participationRepository) {
        this.participationRepository = participationRepository;
    }

    @Transactional
    public Participation save(Participation participation) {
        return participationRepository.save(participation);
    }
    
    public Optional<Participation> findById(Integer id) {
        Optional<Participation> participation = participationRepository.findById(id);
        if (participation == null) {
            throw new EntityNotFoundException("Participation with id " + id + " not found");
        } else {
            return participation;
        }
    }

    public List<Participation> findAll() {
        return participationRepository.findAll();
    }

    public List<Participation> findByLobby(Lobby lobby) {
        List<Participation> participation = participationRepository.findByLobby(lobby);
        if (participation == null) {
            throw new EntityNotFoundException("Participation with lobby " + lobby.getName() + " not found");
        } else {
            return participation;
        }
    }

    public List<Participation>findAllByUser(User user) {
        if(participationRepository.findByUser(user) != null){
            return participationRepository.findByUser(user);
        } else {
            return null;
        }
    }
}
