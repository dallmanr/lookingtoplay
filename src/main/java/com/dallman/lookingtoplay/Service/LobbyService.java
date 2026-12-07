package com.dallman.lookingtoplay.service;

import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.repository.LobbyRepository;
import com.dallman.lookingtoplay.user.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LobbyService {

    private final LobbyRepository lobbyRepository;

    public LobbyService(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }

    public Lobby findById(int id) {
        return lobbyRepository.findById(id).orElse(null);
    }

    public Optional<Lobby> findByLobbyNameIgnoreCaseAndLobbyStatusOpen(String lobbyName) {
        return lobbyRepository.findByLobbyNameIgnoreCaseAndLobbyStatusOPEN(lobbyName, LobbyStatus.OPEN);
    }

    public Optional<Lobby> findByGameNameIgnoreCase(String lobbyName) {
        return lobbyRepository.findByLobbyNameIgnoreCase(lobbyName);
    }

    public Optional<List<Lobby>> findOpenLobbies() {
        return lobbyRepository.findByLobbyStatus(LobbyStatus.OPEN);
    }

    public List<Lobby> findAll() {
        return lobbyRepository.findAll();
    }

    public Lobby saveLobby(Lobby lobby) {
        return lobbyRepository.save(lobby);
    }

}
