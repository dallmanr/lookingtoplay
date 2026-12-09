package com.dallman.lookingtoplay.lobby;

import com.dallman.lookingtoplay.authority.Authority;
import com.dallman.lookingtoplay.controller.LobbyController;
import com.dallman.lookingtoplay.exception.ExistingLobbyException;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import java.util.*;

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

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    public void setup() {
        System.out.println("Setting up LobbyTests");
        Game hitman = new Game(1, "hitman", 1, "hitman summary", 1234567890L, 4.5, "hitman-game.com", 1, 1);
        gameRepository.save(hitman);

        User owner = new User("Owner", "Rich", "Dallman", "owner@email.com", new BCryptPasswordEncoder().encode("test123!"), true);
        Authority authorityOwner = new Authority(owner, "USER");
        owner.setAuthorities(List.of(authorityOwner));

        User playerOne = new User("playerOne", "Player", "One" , "playerone@email.com",new BCryptPasswordEncoder().encode("test123!"), true);
        Authority authorityPlayerOne = new Authority(playerOne, "USER");
        playerOne.setAuthorities(List.of(authorityPlayerOne));

        User playerTwo = new User("playerTwo", "Player", "Two", "playertwo@email.com", new BCryptPasswordEncoder().encode("test123!"), true);
        Authority authorityPlayerTwo = new Authority(playerTwo, "USER");
        playerTwo.setAuthorities(List.of(authorityPlayerTwo));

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
        jdbcTemplate.execute("ALTER TABLE games ALTER COLUMN game_id RESTART WITH 1");
        jdbcTemplate.execute("ALTER TABLE platforms ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.execute("ALTER TABLE lobbies ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.execute("ALTER TABLE participations ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.execute("ALTER TABLE users ALTER COLUMN user_id RESTART WITH 1");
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

        //Check the lobby has been saved properly
        Lobby savedLobby = lobbyService.findById(lobby.getId());

        savedLobby = lobbyService.joinLobby(savedLobby.getId(), playerOne.getId());
        savedLobby = lobbyService.joinLobby(savedLobby.getId(), playerTwo.getId());

        assertNotNull(savedLobby, "Lobby should not be null");

        //Check for correct Participation roles
        List<User> lobbyUsers = participationService.findUsersByLobbyId(lobby.getId());
        assertEquals(expectedUsers.size(), lobbyUsers.size());
        lobbyUsers.forEach(l -> assertTrue(expectedUsers.contains(l)));

        Map<String, ParticipationRole> expectedRoles = new HashMap<>() {{
            put("Owner", ParticipationRole.OWNER);
            put("playerOne", ParticipationRole.MEMBER);
            put("playerTwo", ParticipationRole.MEMBER);
        }};

        // Get the participations
        List<Participation> participations = participationService.findByLobbyId(savedLobby.getId());
        for (Participation p : participations) {
            String username = participationService.getUserFromParticipationId(p.getId()).getUsername();
            assertEquals(expectedRoles.get(username), p.getParticipationRole(),
                    "Unexpected role for user " + username);
        }
    }

    @Test
    @DisplayName("Own no more than 1 active lobby at any given time")
    void ownNoMoreThanOneLobby() {
        User owner = userRepository.findByUsername("Owner");
        Game game = createNewGame();
        gameRepository.save(game);
        Lobby lobbyOne = lobbyService.createNewLobby(owner, game);
        lobbyOne.setLobbyName("My first lobby");
        lobbyService.saveLobby(lobbyOne);

        assertThrows(ExistingLobbyException.class, () ->lobbyService.createNewLobby(owner, game), "Should throw DuplicateLobbyException");

        List<Lobby> lobbies = lobbyService.findAll();
        System.out.println("Lobbies: " + lobbies);
        assertEquals(lobbies.size() , 1, "Shouldn't be able to save a new lobby as already in one");
        assertEquals(lobbies.getFirst().getLobbyName(), "My first lobby", "My first lobby should be in the list lobbies");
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

        User owner = userService.findByUsername("Owner");
        Lobby lobby = lobbyService.createNewLobby(owner, game);
        lobby.setLobbyName("My first lobby");
        Lobby savedLobby = lobbyService.saveLobby(lobby);

        User playerOne = userService.findByUsername("playerOne");
        savedLobby = lobbyService.joinLobby(savedLobby.getId(), playerOne.getId());

        User playerTwo = userService.findByUsername("playerTwo");
        savedLobby = lobbyService.joinLobby(savedLobby.getId(), playerTwo.getId());

        User inactivePlayer = new User("Inactive", "Inactive", "Player", "inactiveplayer@email.com", new BCryptPasswordEncoder().encode("test123!"), true);
        inactivePlayer = userService.save(inactivePlayer);

        savedLobby = lobbyService.joinLobby(lobby.getId(), inactivePlayer.getId());

        List<Participation> participations = participationService.findByLobbyId(savedLobby.getId());

        // Set Participation status to false for inactivePlayer
        Optional<Participation> inactivePlayerParticipation = participationService.getParticipationByLobbyIdAndUserId(inactivePlayer.getId(), savedLobby.getId());
        assertTrue(inactivePlayerParticipation.isPresent(), "inactivePlayerParticipation should be present");
        inactivePlayerParticipation.ifPresent(participation -> {
            participation.setActive(false);});

        inactivePlayerParticipation = Optional.ofNullable(participationService.save(inactivePlayerParticipation.get()));


        List<User> expectedUsers = Arrays.asList(owner, playerOne, playerTwo);
        List<User> users =  lobbyService.findUsersByLobbyId(lobby.getId());

        assertNotNull(users, "Users should not be null");
        assertEquals(users.size(), 3, "Should be 3 users, Owner, PlayerOne, PlayerTwo");
        assertTrue(users.containsAll(expectedUsers), "Users should contain expected users");
        assertFalse(users.contains(inactivePlayer), "Inactive user should not be present in lobby");


    }

    @Test
    @DisplayName("Get a Users Participation by user id and lobby id ")
    void getUserParticipationByIdLobbyIdAndUserId() {
        //Setup
        Game game = createNewGame();
        gameService.save(game);

        User owner = userService.findByUsername("Owner");
        User playerOne = userService.findByUsername("playerOne");
        User playerTwo = userService.findByUsername("playerTwo");

        Lobby lobby = lobbyService.createNewLobby(owner, game);
        lobby.setLobbyName("My first lobby");
        lobbyService.saveLobby(lobby);

        Lobby savedLobby = lobbyService.findById(lobby.getId());

        lobbyService.joinLobby(savedLobby.getId(), playerOne.getId());
        lobbyService.joinLobby(savedLobby.getId(), playerTwo.getId());

        // Validate
        Optional<Participation> ownerP = participationService.getParticipationByLobbyIdAndUserId(owner.getId(), lobby.getId());
        assertTrue(ownerP.isPresent(), "Participation should not be null");
        assertEquals(ownerP.get().isActive(), true, "Participation should be active");
        assertEquals(ownerP.get().getParticipationRole(), ParticipationRole.OWNER, "Participation should have the expected role OWNER");

        Optional<Participation> playerOneP = participationService.getParticipationByLobbyIdAndUserId(playerOne.getId(), lobby.getId());
        assertTrue(playerOneP.isPresent(), "Participation should not be null");
        assertEquals(playerOneP.get().isActive(), true, "Participation should be active");
        assertEquals(playerOneP.get().getParticipationRole(), ParticipationRole.MEMBER, "Participation should have the expected role MEMBER");

        Optional<Participation> playerTwoP = participationService.getParticipationByLobbyIdAndUserId(playerTwo.getId(), lobby.getId());
        assertTrue(playerTwoP.isPresent(), "Participation should not be null");
        assertEquals(playerTwoP.get().isActive(), true, "Participation should be active");
        assertEquals(playerTwoP.get().getParticipationRole(), ParticipationRole.MEMBER, "Participation should have the expected role MEMBER");
    }

    User createNewUser() {
        User playerThree = new User("playerThree", "Player", "Three", "playerthree@email.com", new BCryptPasswordEncoder().encode("test123!"), true);
        Authority authorityPlayerThree = new Authority(playerThree, "USER");
        playerThree.setAuthorities(Arrays.asList(authorityPlayerThree));
        return playerThree;
    }

    Game createNewGame() {
        Game game = new Game(2, "CS2", 2, "CS2 summary", 12345678910L, 2.5, "cs2-game.com", 2, 2);
        return game;
    }
}
