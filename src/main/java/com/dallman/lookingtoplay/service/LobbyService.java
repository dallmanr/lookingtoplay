package com.dallman.lookingtoplay.service;

import com.dallman.lookingtoplay.dto.CreateLobbyForm;
import com.dallman.lookingtoplay.exception.*;
import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.game.Platform;
import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.participation.ParticipationRole;
import com.dallman.lookingtoplay.repository.LobbyRepository;
import com.dallman.lookingtoplay.user.User;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Enforces the rules that govern session creation, discovery, and participation. */
@Service
public class LobbyService {

    /*
        TODO
        -
     */

    private final LobbyRepository lobbyRepository;

    private final ParticipationService participationService;

    private final PlatformService platformService;

    private final UserService userService;

    private final GameService gameService;


    public LobbyService(LobbyRepository lobbyRepository, ParticipationService participationService,
                        UserService userService, PlatformService platformService, GameService gameService) {
        this.lobbyRepository = lobbyRepository;
        this.participationService = participationService;
        this.userService = userService;
        this.platformService = platformService;
        this.gameService = gameService;
    }

    public Optional<Lobby> findById(int id) {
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
    public void saveLobby(Lobby lobby) {
        lobbyRepository.save(lobby);
    }

    /** Builds a new session from validated form data after checking system compatibility and host eligibility. */
    @Transactional
    public Lobby saveNewLobby(CreateLobbyForm createLobbyForm, User owner, Game game) {
        if (createLobbyForm == null) {
            throw new RuntimeException("Lobby form is null");
        }

        List<Platform> platforms = platformService.getGamePlatforms(game);
        Platform platform = platforms.stream()
                .filter(availablePlatform -> Objects.equals(availablePlatform.getId(), createLobbyForm.getPlatformId()))
                .findFirst()
                .orElseThrow(() -> new PlatformNotFoundException("Selected platform is not available for this game"));

        Lobby lobby = new Lobby();
        lobby.setLobbyName(createLobbyForm.getLobbyName());
        lobby.setLobbyInfo(createLobbyForm.getLobbyInfo());
        lobby.setMaxPlayers(createLobbyForm.getMaxPlayers());
        lobby.setGame(game);
        lobby.setPlatform(platform);
        Participation participation = new Participation(owner, lobby, ParticipationRole.OWNER);
        lobby.addParticipation(participation);

        if (lobbyRepository.findByLobbyStatusAndUserId(owner.getId(), LobbyStatus.OPEN).isEmpty()) {
            return lobbyRepository.save(lobby);
        } else {
            throw new ExistingLobbyException("You are already in an OPEN lobby. Please close that one before creating another");
        }

    }

    public List<Lobby> findOpenLobbiesByUserId(User user, LobbyStatus lobbyStatus) {
        return lobbyRepository.findByLobbyStatusAndUserId(user.getId(), lobbyStatus);
    }

    public Optional<Lobby> findByParticipationId(Integer participationId) {
       return participationService.getLobbyFromParticipationId(participationId);
    }

    /** Prepares an unsaved form only when the person is free to host or join another session. */
    public CreateLobbyForm createNewLobbyForm(User user) {
        if (!lobbyRepository.findByLobbyStatusAndUserId(user.getId(), LobbyStatus.OPEN).isEmpty()) {
            throw new ExistingLobbyException("You are already in an OPEN lobby and cannot join or create another");
        }

        CreateLobbyForm createLobbyForm = new CreateLobbyForm();

        return  createLobbyForm;

    }

    /** Admits a participant only when the session is open, has capacity, and they have no active membership elsewhere. */
    @Transactional
    public Lobby joinLobby(int lobbyId, int userId) {
        User user = userService.findById(userId);
        if (user == null) {
            throw new EntityNotFoundException("User not found with id " + userId);
        }
        List<Lobby> existingLobbies = lobbyRepository.findByLobbyStatusAndUserId(userId, LobbyStatus.OPEN);
        if (!existingLobbies.isEmpty()) {
            throw new ExistingLobbyException("You are already in an open lobby and cannot join or create another");
        }

        Optional<Lobby> lobby = lobbyRepository.findById(lobbyId);
        if (lobby.isEmpty()) {
            throw new LobbyNotFoundException("Lobby not found with id " + lobbyId);
        }
        if (!lobby.get().getLobbyStatus().equals(LobbyStatus.OPEN)) {
            throw new LobbyClosedException("You cannot join a closed lobby");
        }

        List<Participation> activeParticipations = participationService.findAllByLobbyIdAndActiveStatus(lobbyId, true);

        if (activeParticipations.size() >= lobby.get().getMaxPlayers()) {
            throw new LobbyClosedException("The lobby is at the maximum number of players");
        }
        Participation participation = new Participation(user, lobby.get(), ParticipationRole.MEMBER);
        lobby.get().addParticipation(participation);

        return lobbyRepository.save(lobby.get());
    }

    //TODO
    // Move to UserService?
    // RENAME?
    public List<User> findUsersByLobbyId(Integer lobbyId) {
            return participationService.findUsersByLobbyId(lobbyId);
    }

    /** Retains the membership record for history while making it inactive. */
    @Transactional
    public void removeParticipation(Lobby lobby, Optional<Participation> participation) {
        participation.get().setActive(false);
        lobbyRepository.save(lobby);
    }
}
