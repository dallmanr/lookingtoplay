package com.dallman.lookingtoplay.service;

import com.dallman.lookingtoplay.dto.CreateLobbyForm;
import com.dallman.lookingtoplay.exception.ExistingLobbyException;
import com.dallman.lookingtoplay.exception.LobbyClosedException;
import com.dallman.lookingtoplay.exception.LobbyNotFoundException;
import com.dallman.lookingtoplay.exception.PlatformNotFoundException;
import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.game.Platform;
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

    private final PlatformService platformService;

    private final UserService userService;



    public LobbyService(LobbyRepository lobbyRepository, ParticipationService participationService,
                        UserService userService, PlatformService platformService) {
        this.lobbyRepository = lobbyRepository;
        this.participationService = participationService;
        this.userService = userService;
        this.platformService = platformService;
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

    @Transactional
    public Lobby saveNewLobby(CreateLobbyForm createLobbyForm) {
        if (createLobbyForm == null) {
            throw new RuntimeException("Lobby form is null");
        }

        Lobby lobby = new Lobby();
        lobby.setLobbyName(createLobbyForm.getLobbyName());
        lobby.setLobbyInfo(createLobbyForm.getLobbyInfo());
        lobby.setMaxPlayers(createLobbyForm.getMaxPlayers());
        lobby.setGame(createLobbyForm.getGame());
        lobby.addParticipation(createLobbyForm.getParticipation());
        Platform platform = platformService.findById(createLobbyForm.getPlatformId());
        if (platform == null) {
            throw new PlatformNotFoundException("Platform not found");
        }
        lobby.setPlatform(platform);

        return lobbyRepository.save(lobby);
    }

    public List<Lobby> findOpenLobbiesByUserId(User user, LobbyStatus lobbyStatus) {
        return lobbyRepository.findByLobbyStatusAndUserId(user.getId(), lobbyStatus);
    }

    public Optional<Lobby> findByParticipationId(Integer participationId) {
       return participationService.getLobbyFromParticipationId(participationId);
    }

    /**
     * A CreateLobbyForm is used so that no Lobby is created up front.
     * A lobby is not created or saved at this stage to avoid incomplete Lobbies from being displayed in the list of open lobbies
     * @param user This user is the owner of the lobby that will be created
     * @param game The game that the lobby is being created for
     * @return CreateLobbyForm - A DTO for storing the relevant lobby information
     * @Throws ExistingLobbyException if the given user is already an owner or a member of a lobby
     */

    public CreateLobbyForm createNewLobby(User user, Game game) {
        if (!lobbyRepository.findByLobbyStatusAndUserId(user.getId(), LobbyStatus.OPEN).isEmpty()) {
            throw new ExistingLobbyException("You are already in an OPEN lobby and cannot join or create another");
        } else {
            List<Platform> platforms = platformService.getGamePlatforms(game);
            CreateLobbyForm createLobbyForm = new CreateLobbyForm();
            createLobbyForm.setGame(game);
            createLobbyForm.setPlatforms(platforms);
            createLobbyForm.getParticipation().setUser(user);
            return createLobbyForm;
        }
    }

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

    @Transactional
    public void removeParticipation(Lobby lobby, User user, Optional<Participation> participation) {
        participation.get().setActive(false);
        lobby.removeParticipation(participation.get());
        lobbyRepository.save(lobby);
    }
}
