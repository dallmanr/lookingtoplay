package com.dallman.lookingtoplay.service;

import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.repository.LobbyRepository;
import com.dallman.lookingtoplay.user.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class LobbyService {

    /*
        TODO
        -
     */

    private final LobbyRepository lobbyRepository;

    private final ParticipationService participationService;


    public LobbyService(LobbyRepository lobbyRepository, ParticipationService participationService) {
        this.lobbyRepository = lobbyRepository;
        this.participationService = participationService;
    }

    public Lobby findById(int id) {
        return lobbyRepository.findById(id).orElse(null);
    }

    public Optional<Lobby> findByLobbyNameIgnoreCaseAndLobbyStatusOpen(String lobbyName) {
        return lobbyRepository.findByLobbyNameIgnoreCaseAndLobbyStatus(lobbyName, LobbyStatus.OPEN);
    }

    public List<Lobby> findByGameNameIgnoreCase(String lobbyName) {
        return lobbyRepository.findByGameNameIgnoreCaseAndLobbyStatus(lobbyName, LobbyStatus.OPEN);
    }

    public List<Lobby> findOpenLobbies() {
        return lobbyRepository.findByLobbyStatus(LobbyStatus.OPEN);
    }

    public List<Lobby> findAll() {
        return lobbyRepository.findAll();
    }

    public Lobby saveLobby(Lobby lobby) {
        return lobbyRepository.save(lobby);
    }

    public Lobby findByParticipationId(Integer participationId) {
        Optional<Participation> participation = participationService.findById(participationId);
        if (participation.isPresent()) {
            Lobby lobby = lobbyRepository.findByParticipationsId(participationId);
            return lobby;
        } else {
            return null;
        }
    }

    //TODO
    // Move to UserService?
    // RENAME?
    public List<User> findUsersByLobbyId(Integer lobbyId) {
            return participationService.findUsersByLobbyId(lobbyId);
    }
}
