package com.dallman.lookingtoplay.service;

import com.dallman.lookingtoplay.exception.ExistingLobbyException;
import com.dallman.lookingtoplay.exception.LobbyClosedException;
import com.dallman.lookingtoplay.exception.LobbyNotFoundException;
import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.participation.ParticipationRole;
import com.dallman.lookingtoplay.repository.LobbyRepository;
import com.dallman.lookingtoplay.repository.ParticipationRepository;
import com.dallman.lookingtoplay.user.User;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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


    private final UserService userService;



    public LobbyService(LobbyRepository lobbyRepository, ParticipationService participationService,
                        UserService userService) {
        this.lobbyRepository = lobbyRepository;
        this.participationService = participationService;
        this.userService = userService;
    }

    public Lobby findById(int id) {
        return lobbyRepository.findById(id);
    }

    public Optional<Lobby> findByLobbyNameIgnoreCaseAndLobbyStatusOpen(String lobbyName) {
        return lobbyRepository.findByLobbyNameIgnoreCaseAndLobbyStatus(lobbyName, LobbyStatus.OPEN);
    }

    public List<Lobby> findByGameNameIgnoreCase(String lobbyName) {
        return lobbyRepository.findByGameNameIgnoreCaseAndLobbyStatus(lobbyName, LobbyStatus.OPEN);
    }

    public List<Lobby> findByLobbyStatus(LobbyStatus lobbyStatus) {
        return lobbyRepository.findByLobbyStatus(lobbyStatus);
    }

    public List<Lobby> findAll() {
        return lobbyRepository.findAll();
    }

    @Transactional
    public Lobby saveLobby(Lobby lobby) {
        return lobbyRepository.save(lobby);
    }

    public List<Lobby> findOpenLobbiesByUserId(User user, LobbyStatus lobbyStatus) {
        return lobbyRepository.findByLobbyStatusAndUserId(user.getId(), lobbyStatus);
    }

    public Optional<Lobby> findByParticipationId(Integer participationId) {
       return participationService.getLobbyFromParticipationId(participationId);
    }

    public Lobby createNewLobby(User user, Game game) {
        if (!lobbyRepository.findByLobbyStatusAndUserId(user.getId(), LobbyStatus.OPEN).isEmpty()) {
            throw new ExistingLobbyException("You are already in an OPEN lobby and cannot join or create another");
        } else {
            Lobby lobby = new Lobby(game);
            Participation participation = new Participation(user, lobby, ParticipationRole.OWNER );
            lobby.addParticipation(participation);
            return lobby;
        }
    }

    @Transactional
    public Lobby joinLobby(int lobbyId, int userId) {
        User user = userService.findById(userId);
        if (user == null) {
            throw new EntityNotFoundException("User not found with id " + userId);
        }
        List<Lobby> existingLobbies = lobbyRepository.findByLobbyStatusAndUserId(userId, LobbyStatus.OPEN);
        if (!existingLobbies.isEmpty() || existingLobbies.size() > 0) {
            throw new ExistingLobbyException("You are already in an open lobby and cannot join or create another");
        }

        Lobby lobby = lobbyRepository.findById(lobbyId);
        if (lobby == null) {
            throw new LobbyNotFoundException("Lobby not found with id " + lobbyId);
        }
        if (!lobby.getLobbyStatus().equals(LobbyStatus.OPEN)) {
            throw new LobbyClosedException("You cannot join a closed lobby");
        }
        Participation participation = new Participation(user, lobby, ParticipationRole.MEMBER);
        lobby.addParticipation(participation);

        return lobbyRepository.save(lobby);
    }

    //TODO
    // Move to UserService?
    // RENAME?
    public List<User> findUsersByLobbyId(Integer lobbyId) {
            return participationService.findUsersByLobbyId(lobbyId);
    }
}
