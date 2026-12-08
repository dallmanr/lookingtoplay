package com.dallman.lookingtoplay.service;

import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.repository.LobbyRepository;
import com.dallman.lookingtoplay.repository.ParticipationRepository;
import com.dallman.lookingtoplay.user.User;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ParticipationService {
    /*
        TODO
        -  Retrieve the participant from the lobby, providing the lobby id, participation id and user id
     */

    private final ParticipationRepository participationRepository;


    public ParticipationService(ParticipationRepository participationRepository) {
        this.participationRepository = participationRepository;
    }

    @Transactional
    public Participation save(Participation participation) {
        return participationRepository.save(participation);
    }
    
    public Optional<Participation> findById(Integer id) {
        return participationRepository.findById(id);
    }

    public List<Participation> findAll() {
        return participationRepository.findAll();
    }

    public List<Participation> findByLobby(Lobby lobby) {
        List<Participation> participations = participationRepository.findByLobby(lobby);
        return participations;
    }

    public List<Participation>findAllByUser(User user) {
            return participationRepository.findByUser(user);
    }

    public List<Participation> findAllByLobbyAndUser(Lobby lobby, User user) {
        return participationRepository.findAllByLobbyAndUser(lobby, user);
    }

    public List<Participation> findAllByUserAndLobbyAndLobbyStatusOpen(Lobby lobby, User user) {
       return participationRepository.findAllByLobbyAndUserAndLobbyLobbyStatus(lobby, user, LobbyStatus.OPEN);
    }

    public List<User> findUsersByLobbyId(Integer lobbyId) {
        return participationRepository.findUsersByLobbyId(lobbyId);
    }

    public Optional<Participation> getUserParticipationByIdLobbyIdAndUserId(Integer participationId, Integer userId, Integer lobbyId) {

       return participationRepository. getUserParticipationByIdLobbyIdAndUserId(participationId, userId, lobbyId);
    }
}
