package com.dallman.lookingtoplay.lobby;

import com.dallman.lookingtoplay.authority.Authority;
import com.dallman.lookingtoplay.controller.LobbyController;
import com.dallman.lookingtoplay.exception.DuplicateLobbyException;
import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.participation.ParticipationRole;
import com.dallman.lookingtoplay.repository.*;
import com.dallman.lookingtoplay.service.GameService;
import com.dallman.lookingtoplay.service.LobbyService;
import com.dallman.lookingtoplay.service.ParticipationService;
import com.dallman.lookingtoplay.service.UserService;
import com.dallman.lookingtoplay.user.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(locations = "/.env.test.properties") // I want to use an in-memory H2 Database for testing, so I don't affect 'prod' data
public class LobbyTests {

    @Autowired
    ParticipationService participationService;

    @Autowired
    ParticipationRepository participationRepository;

    @Autowired
    private LobbyRepository lobbyRepository;

    @Autowired
    private LobbyService lobbyService;

    @Autowired
    private LobbyController lobbyController;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private GameService gameService;

    @Autowired
    private PlatformRepository platformRepository;

    @BeforeEach
    public void setup() {
        System.out.println("Setting up LobbyTests");
        Game hitman = new Game(1, "hitman", 1, "hitman summary", 1234567890L, 4.5, "hitman-game.com", 1, 1);
        gameRepository.save(hitman);

        User owner = new User("Owner", "Rich", "Dallman", "owner@email.com", new BCryptPasswordEncoder().encode("test123!"), true);
        Authority authorityOwner = new Authority(owner, "USER");

        User playerOne = new User("playerOne", "Player", "One" , "playerone@email.com",new BCryptPasswordEncoder().encode("test123!"), true);
        Authority authorityPlayerOne = new Authority(playerOne, "USER");

        User playerTwo = new User("playerTwo", "Player", "Two", "playertwo@email.com", new BCryptPasswordEncoder().encode("test123!"), true);
        Authority authorityPlayerTwo = new Authority(playerTwo, "USER");

        userRepository.save(owner);
        userRepository.save(playerOne);
        userRepository.save(playerTwo);

    }

    @AfterEach
    void cleanup() {
        System.out.println("Cleaning up LobbyTests");
        participationRepository.deleteAll();
        lobbyRepository.deleteAll();
        platformRepository.deleteAll();
        gameRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Create a new lobby and add several players")
    void createNewLobbyAndAddPlayers() {
        Game game = gameRepository.findByIgdbId(1);

        User owner = userRepository.findByUsername("Owner");
        User playerOne = userRepository.findByUsername("playerOne");
        User playerTwo = userRepository.findByUsername("playerTwo");

        List<User> expectedUsers = Arrays.asList(owner, playerOne, playerTwo);

        Lobby lobby = lobbyService.createNewLobby(owner, game);
        lobby.setLobbyName("My first lobby");
        lobbyRepository.save(lobby);

        Participation participationOwner = new Participation(owner, lobby, ParticipationRole.OWNER);
        participationService.save(participationOwner);

        Participation participationPlayerOne = new Participation(playerOne, lobby, ParticipationRole.MEMBER);
        participationService.save(participationPlayerOne);

        Participation participationPlayerTwo = new Participation(playerTwo, lobby, ParticipationRole.MEMBER);
        participationService.save(participationPlayerTwo);

        lobby.addParticipation(participationOwner);
        lobby.addParticipation(participationPlayerOne);
        lobby.addParticipation(participationPlayerTwo);

        lobbyService.saveLobby(lobby);

        //Check the lobby has been saved properly
        Lobby savedLobby = lobbyService.findById(lobby.getId());
        assertNotNull(savedLobby, "Lobby should not be null");

        //Check for correct Participation roles
        //Owner
        assertEquals(participationService.getUserParticipationByIdLobbyIdAndUserId(participationOwner.getId(),owner.getId(),savedLobby.getId()).get().getParticipationRole().name(),"OWNER");
        //PlayerOne
        assertEquals(participationService.getUserParticipationByIdLobbyIdAndUserId(participationPlayerOne.getId(),playerOne.getId(),savedLobby.getId()).get().getParticipationRole().name(),"MEMBER");
        //PlayerTwo
        assertEquals(participationService.getUserParticipationByIdLobbyIdAndUserId(participationPlayerTwo.getId(),playerTwo.getId(),savedLobby.getId()).get().getParticipationRole().name(),"MEMBER");


    }

    @Test
    @DisplayName("Own no more than 1 active lobby at any given time")
    void ownNoMoreThanOneLobby() {
        User owner = userRepository.findByUsername("Owner");
        Game game = createNewGame();
        gameRepository.save(game);
        Lobby lobbyOne = lobbyService.createNewLobby(owner, game);
        lobbyOne.setLobbyName("My first lobby");
        Participation pOne = new Participation(owner, lobbyOne, ParticipationRole.OWNER);
        lobbyOne.addParticipation(pOne);
        lobbyService.saveLobby(lobbyOne);

        assertThrows(DuplicateLobbyException.class, () ->lobbyService.createNewLobby(owner, game), "Should throw DuplicateLobbyException");

        List<Lobby> lobbies = lobbyService.findAll();
        System.out.println("Lobbies: " + lobbies);
        assertEquals(lobbyService.findAll().size() == 1, "Shouldn't be able to save a new lobby as already in one");
    }

    /*
        TODO
        Can't join a lobby already part of
     */

    /*
        TODO
        Can't join a second lobby as a different role
     */

    @Test
    @DisplayName("findUsersByLobbyId")
    void findUsersByLobbyId() {
        Game game = gameService.findById(1);

        Lobby lobby = new Lobby("lobby test", "This is a test lobby", game);

        Lobby emptyLobby = new Lobby("empty lobby test", "", game);
        lobbyService.saveLobby(emptyLobby);

        User owner = userService.findByUsername("Owner");
        User playerOne = userService.findByUsername("playerOne");
        User playerTwo = userService.findByUsername("playerTwo");
        User inactivePlayer = new User("Inactive", "Inactive", "Player", "inactiveplayer@email.com", new BCryptPasswordEncoder().encode("test123!"), true);
        userService.save(inactivePlayer);

        Participation participationOwner = new Participation(owner, lobby, ParticipationRole.OWNER);
        lobby.addParticipation(participationOwner);

        Participation participationPlayerOne = new Participation(playerOne, lobby, ParticipationRole.MEMBER);
        lobby.addParticipation(participationPlayerOne);

        Participation participationPlayerTwo = new Participation(playerTwo, lobby, ParticipationRole.MEMBER);
        lobby.addParticipation(participationPlayerTwo);

        Participation participationInactive = new  Participation(inactivePlayer, lobby, ParticipationRole.MEMBER);
        lobby.addParticipation(participationInactive);
        participationInactive.setActive(false);

        lobbyService.saveLobby(lobby);
        participationService.save(participationOwner);
        participationService.save(participationPlayerOne);
        participationService.save(participationPlayerTwo);
        participationService.save(participationInactive);

        List<User> expectedUsers = Arrays.asList(owner, playerOne, playerTwo);
        List<User> users =  lobbyService.findUsersByLobbyId(lobby.getId());

        assertNotNull(users, "Users should not be null");
        assertEquals(users.size(), 3, "Should be 3 users, Owner, PlayerOne, PlayerTwo");
        assertTrue(users.containsAll(expectedUsers), "Users should contain expected users");
        assertTrue(!users.contains(inactivePlayer), "Inactive user should not be present in lobby");

        List<User> emptyLobbyUsers = lobbyService.findUsersByLobbyId(emptyLobby.getId());
        assertTrue(emptyLobbyUsers.size() == 0, "Empty users size should be 0");

    }

    @Test
    @DisplayName("Get a Users Participation by participation id, user id and lobby id ")
    void getUserParticipationByIdLobbyIdAndUserId() {
        //Setup
        Participation participation = createNewParticipation();
        Game game = createNewGame();
        Lobby lobby = createNewLobby(game);
        User owner = createNewUser();

        lobby.addParticipation(participation);

        participation.setLobby(lobby);
        participation.setUser(owner);
        participation.setParticipationRole(ParticipationRole.OWNER);

        userRepository.save(owner);
        gameService.save(game);
        lobbyService.saveLobby(lobby);

        // Validate
        Optional<Participation> p = participationService.getUserParticipationByIdLobbyIdAndUserId(participation.getId(), owner.getId(), lobby.getId());
        assertTrue(p.isPresent(), "Participation should not be null");
        assertEquals(userService.findById(owner.getId()).getUsername(), "playerThree");
        assertEquals(lobbyService.findById(lobby.getId()).getId(), 1);
        assertEquals(p.get().isActive(), true, "Participation should be active");
        assertEquals(p.get().getParticipationRole(), ParticipationRole.OWNER, "Participation should have the expected role OWNER");
        assertTrue(participationRepository.findById(10).isEmpty(), "Participation should not be present for an unknown ID");
    }

    Participation createNewParticipation() {
        Participation participation = new Participation();
        return participation;
    }

    User createNewUser() {
        User playerThree = new User("playerThree", "Player", "Three", "playerthree@email.com", new BCryptPasswordEncoder().encode("test123!"), true);
        Authority authorityPlayerThree = new Authority(playerThree, "USER");
        playerThree.setAuthorities(Arrays.asList(authorityPlayerThree));
        return playerThree;
    }

    Lobby createNewLobby(Game game) {
        Lobby lobby = new Lobby("lobby test", "This is a test lobby", game);
        return lobby;
    }

    Game createNewGame() {
        Game game = new Game(2, "CS2", 2, "CS2 summary", 12345678910L, 2.5, "cs2-game.com", 2, 2);
        return game;
    }
}
