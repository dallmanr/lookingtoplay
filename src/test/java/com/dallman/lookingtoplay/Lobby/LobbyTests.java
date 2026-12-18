package com.dallman.lookingtoplay.lobby;

import com.dallman.lookingtoplay.authority.Authority;
import com.dallman.lookingtoplay.dto.CreateLobbyForm;
import com.dallman.lookingtoplay.exception.ExistingLobbyException;
import com.dallman.lookingtoplay.exception.LobbyClosedException;
import com.dallman.lookingtoplay.exception.PlatformNotFoundException;
import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.game.Platform;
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
@TestPropertySource(locations = "/.env.test.properties")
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

    /*
        TODO
        * Tests for joining a closed/in progress lobby
        * Test for closing a lobby
        * Test for leaving a lobby
        * Test for max players
     */

    @BeforeEach
    public void setup() {
        Game hitman = new Game(1, "hitman", 1, "hitman summary", 1234567890L, 4.5, "hitman-game.com", 1, 1);
        Platform pc = new Platform(1, "PC", "PC");
        pc.addGame(hitman);
        hitman.addPlatform(pc);
        platformRepository.save(pc);
        gameRepository.save(hitman);


        User owner = new User("Owner", "Rich", "Dallman", "owner@email.com", new BCryptPasswordEncoder().encode("test123!"), true);
        Authority authorityOwner = new Authority(owner, "USER");
        owner.setAuthorities(List.of(authorityOwner));

        User playerOne = new User("playerOne", "Player", "One", "playerone@email.com", new BCryptPasswordEncoder().encode("test123!"), true);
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
        List<Platform> platforms = platformRepository.findAll();

        User owner = userRepository.findByUsername("Owner");
        User playerOne = userRepository.findByUsername("playerOne");
        User playerTwo = userRepository.findByUsername("playerTwo");

        List<User> expectedUsers = Arrays.asList(owner, playerOne, playerTwo);

        CreateLobbyForm createLobbyForm = lobbyService.createNewLobbyForm(owner);
        createLobbyForm.setLobbyName("My first lobby");
        createLobbyForm.setLobbyInfo("My first lobby info");
        createLobbyForm.setMaxPlayers(5);
//        createLobbyForm.setPlatforms(new ArrayList<>(List.of(new Platform(1, "PC", "PC"))));
        createLobbyForm.setPlatformId(platforms.get(0).getId());
        Lobby lobby = lobbyService.saveNewLobby(createLobbyForm, owner, game);
        assertEquals(platforms.get(0).getId(), lobby.getPlatform().getId());

        //Check the lobby has been saved properly
        Optional<Lobby> savedLobby = lobbyService.findById(lobby.getId());

        savedLobby = Optional.ofNullable(lobbyService.joinLobby(savedLobby.get().getId(), playerOne.getId()));
        savedLobby = Optional.ofNullable(lobbyService.joinLobby(savedLobby.get().getId(), playerTwo.getId()));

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
        List<Participation> participations = participationService.findByLobbyId(savedLobby.get().getId());
        for (Participation p : participations) {
            String username = participationService.getUserFromParticipationId(p.getId()).getUsername();
            assertEquals(expectedRoles.get(username), p.getParticipationRole(),
                    "Unexpected role for user " + username);
        }
    }

    @Test
    @DisplayName("Reject a platform that is not supported by the selected game")
    void rejectPlatformNotSupportedByGame() {
        User owner = userRepository.findByUsername("Owner");
        Game game = gameRepository.findByIgdbId(1);
        CreateLobbyForm form = lobbyService.createNewLobbyForm(owner);
        form.setLobbyName("Invalid platform lobby");
        form.setLobbyInfo("Lobby info");
        form.setMaxPlayers(5);
        form.setPlatformId(Integer.MAX_VALUE);

        assertThrows(PlatformNotFoundException.class, () -> lobbyService.saveNewLobby(form, owner, game));
        assertTrue(lobbyRepository.findAll().isEmpty());
    }

    @Test
    @DisplayName("Own no more than 1 active lobby at any given time")
    void ownNoMoreThanOneLobby() {
        User owner = userRepository.findByUsername("Owner");
        Game game = gameService.findAll().get(0);
        List<Platform> platforms = platformRepository.findAll();

        CreateLobbyForm createLobbyForm = lobbyService.createNewLobbyForm(owner);
        createLobbyForm.setLobbyName("My first lobby");
        createLobbyForm.setLobbyInfo("My first lobby info");
        createLobbyForm.setMaxPlayers(5);
//        createLobbyForm.setPlatforms(new ArrayList<>(List.of(new Platform(1, "PC", "PC"))));
        createLobbyForm.setPlatformId(platforms.get(0).getId());
        Lobby lobby = lobbyService.saveNewLobby(createLobbyForm, owner, game);

        assertThrows(ExistingLobbyException.class, () -> lobbyService.createNewLobbyForm(owner));

        List<Lobby> lobbies = lobbyService.findAll();
        assertEquals(1, lobbies.size(), "Shouldn't be able to save a new lobby as already in one");
        assertEquals(createLobbyForm.getLobbyName(), lobbies.getFirst().getLobbyName(), "My first lobby should be in the list lobbies");
    }

    @Test
    @DisplayName("Cannot create a second open lobby by submitting directly")
    void cannotSaveSecondOpenLobbyDirectly() {
        User owner = userRepository.findByUsername("Owner");
        Game game = gameRepository.findByIgdbId(1);
        Integer platformId = platformRepository.findAll().getFirst().getId();

        CreateLobbyForm firstForm = lobbyService.createNewLobbyForm(owner);
        firstForm.setLobbyName("First lobby");
        firstForm.setLobbyInfo("Lobby info");
        firstForm.setMaxPlayers(5);
        firstForm.setPlatformId(platformId);
        lobbyService.saveNewLobby(firstForm, owner, game);

        CreateLobbyForm secondForm = new CreateLobbyForm();
        secondForm.setLobbyName("Second lobby");
        secondForm.setLobbyInfo("Lobby info");
        secondForm.setMaxPlayers(5);
        secondForm.setPlatformId(platformId);

        assertThrows(ExistingLobbyException.class, () -> lobbyService.saveNewLobby(secondForm, owner, game));
        assertEquals(1, lobbyRepository.findAll().size());
    }

    /*
        TODO
        Can't join a lobby already part of
     */


    @Test
    @DisplayName("Can't join a second lobby")
    void cantJoinASecondLobby() {
        //Get first user who creates the lobby
        User userOne = userRepository.findAll().get(0);

        //Get a second user
        User userTwo = userRepository.findAll().get(1);

        //Get a third user that will create a second lobby
        User userThree = userRepository.findAll().get(2);

        //Get a game
        Game game = gameService.findAll().getFirst();

        //Get all saved Platforms as we want one
        List<Platform> platforms = platformRepository.findAll();

        //UserOne creates the lobby
        CreateLobbyForm createLobbyFormOne = lobbyService.createNewLobbyForm(userOne);

        createLobbyFormOne.setLobbyName("User one lobby");
        createLobbyFormOne.setLobbyInfo("My first lobby info");
        createLobbyFormOne.setMaxPlayers(5);
//        createLobbyFormOne.setPlatforms(platforms);
        createLobbyFormOne.setPlatformId(platforms.get(0).getId());
        Lobby lobby = lobbyService.saveNewLobby(createLobbyFormOne, userOne, game);

        //UserTwo joins the lobby
        lobbyService.joinLobby(lobby.getId(), userTwo.getId());

        //User three creates a new loby
        CreateLobbyForm createLobbyFormTwo = lobbyService.createNewLobbyForm(userThree);
        createLobbyFormTwo.setLobbyName("User three lobby");
        createLobbyFormTwo.setLobbyInfo("My first lobby info");
        createLobbyFormTwo.setMaxPlayers(5);
//        createLobbyFormTwo.setPlatforms(platforms);
        createLobbyFormTwo.setPlatformId(platforms.get(0).getId());
        Lobby lobbyTwo = lobbyService.saveNewLobby(createLobbyFormTwo, userThree, game);

        List<Lobby> expectedLobbies = new ArrayList<>(List.of(lobby, lobbyTwo));
        List<Lobby> actualLobbies = lobbyService.findAll();

        assertEquals(2, lobbyService.findAll().size(), "Should be two lobbies");
        assertTrue(actualLobbies.containsAll(expectedLobbies), "Actual lobbies should contain expected lobbies");

        //UserTwo tries to join userThree lobby
        assertThrows(ExistingLobbyException.class, () -> lobbyService.joinLobby(lobbyTwo.getId(), userTwo.getId()));

    }

    @Test
    @DisplayName("Can't join a closed lobby")
    void cantJoinAClosedLobby() {
        //Get a game for the lobby
        Game game = gameService.findAll().getFirst();
        List<Platform> platform = platformRepository.findAll();

        //Get a user to create a lobby
        User userOne = userRepository.findAll().getFirst();

        CreateLobbyForm createLobbyForm = lobbyService.createNewLobbyForm(userOne);
        createLobbyForm.setLobbyName("My first lobby");
        createLobbyForm.setLobbyInfo("My first lobby info");
        createLobbyForm.setMaxPlayers(5);
        createLobbyForm.setGameName(game.getName());
        createLobbyForm.setPlatformId(platform.get(0).getId());

        Lobby lobby = lobbyService.saveNewLobby(createLobbyForm, userOne, game);


        //Check lobby has been saved and status is open
        Lobby savedLobby = lobbyService.findAll().getFirst();
        assertEquals(lobby, savedLobby, "savedLobby and Lobby should be the same lobby");

        //Close the lobby
        savedLobby.setLobbyStatus(LobbyStatus.CLOSED);
        lobbyService.saveLobby(savedLobby);

        assertEquals(createLobbyForm.getLobbyName(), savedLobby.getLobbyName(), "CreateLobbyForm name and savedLobby name should be the same");

        //Validate lobby is closed
        assertEquals(LobbyStatus.CLOSED, savedLobby.getLobbyStatus(), "Lobby should be closed");

        //Get a second user to join the now closed lobby
        User userTwo = userRepository.findAll().get(1);

        //Validate LobbyClosedException
        assertThrows(LobbyClosedException.class, () -> lobbyService.joinLobby(lobby.getId(), userTwo.getId()), "Should throw LobbyClosedException");

        //Validate lobby participation count
        assertEquals(1, participationService.findUsersByLobbyId(savedLobby.getId()).size(), "Lobby should contain just userOne");

        //Validate the second users participation count
        assertEquals(0, participationService.findAllByUser(userTwo).size(), "User two participations should be empty");

        //Validate total number of participations
        assertEquals(1, participationService.findAll().size(), "There should be just one participation");
    }

    @Test
    @DisplayName("findUsersByLobbyId")
    void findUsersByLobbyId() {
        Game game = gameService.findById(1);
        List<Platform> platform = platformRepository.findAll();

        User owner = userService.findByUsername("Owner");

        CreateLobbyForm createLobbyForm = lobbyService.createNewLobbyForm(owner);
        createLobbyForm.setLobbyName("My first lobby");
        createLobbyForm.setLobbyInfo("My first lobby info");
        createLobbyForm.setMaxPlayers(5);
        createLobbyForm.setGameName(game.getName());
        createLobbyForm.setPlatformId(platform.get(0).getId());

        Lobby lobby = lobbyService.saveNewLobby(createLobbyForm, owner, game);

        User playerOne = userService.findByUsername("playerOne");
        lobby = lobbyService.joinLobby(lobby.getId(), playerOne.getId());

        User playerTwo = userService.findByUsername("playerTwo");
        lobby = lobbyService.joinLobby(lobby.getId(), playerTwo.getId());

        User inactivePlayer = new User("Inactive", "Inactive", "Player", "inactiveplayer@email.com", new BCryptPasswordEncoder().encode("test123!"), true);
        inactivePlayer = userService.save(inactivePlayer);

        lobby = lobbyService.joinLobby(lobby.getId(), inactivePlayer.getId());

        // Set Participation status to false for inactivePlayer
        Optional<Participation> inactivePlayerParticipation = participationService.getParticipationByLobbyIdAndUserId(inactivePlayer.getId(), lobby.getId());
        assertTrue(inactivePlayerParticipation.isPresent(), "inactivePlayerParticipation should be present");
        inactivePlayerParticipation.ifPresent(participation -> participation.setActive(false));
        participationService.save(inactivePlayerParticipation.get());

        List<User> expectedUsers = Arrays.asList(owner, playerOne, playerTwo);
        List<User> actualUsers =  lobbyService.findUsersByLobbyId(lobby.getId());

        assertNotNull(actualUsers, "Users should not be null");
        assertEquals(3, actualUsers.size(), "Should be 3 users, Owner, PlayerOne, PlayerTwo");
        assertTrue(actualUsers.containsAll(expectedUsers), "Users should contain expected users");
        assertFalse(actualUsers.contains(inactivePlayer), "Inactive user should not be present in lobby");


    }

    @Test
    @DisplayName("Get a Users Participation by user id and lobby id ")
    void getUserParticipationByIdLobbyIdAndUserId() {
        //Setup
        Game game = gameService.findAll().get(0);
        List<Platform> platform = platformRepository.findAll();

        User owner = userService.findByUsername("Owner");
        User playerOne = userService.findByUsername("playerOne");
        User playerTwo = userService.findByUsername("playerTwo");


        CreateLobbyForm createLobbyForm = lobbyService.createNewLobbyForm(owner);
        createLobbyForm.setLobbyName("My first lobby");
        createLobbyForm.setLobbyInfo("My first lobby info");
        createLobbyForm.setMaxPlayers(5);
        createLobbyForm.setPlatformId(platform.get(0).getId());

        Lobby lobby = lobbyService.saveNewLobby(createLobbyForm, owner, game);

        Optional<Lobby> savedLobby = lobbyService.findById(lobby.getId());

        lobbyService.joinLobby(savedLobby.get().getId(), playerOne.getId());
        lobbyService.joinLobby(savedLobby.get().getId(), playerTwo.getId());

        // Validate
        Optional<Participation> ownerP = participationService.getParticipationByLobbyIdAndUserId(owner.getId(), lobby.getId());
        assertTrue(ownerP.isPresent(), "Participation should not be null");
        assertTrue(ownerP.get().isActive(), "Participation should be active");
        assertEquals(ParticipationRole.OWNER, ownerP.get().getParticipationRole(), "Participation should have the expected role OWNER");

        Optional<Participation> playerOneP = participationService.getParticipationByLobbyIdAndUserId(playerOne.getId(), lobby.getId());
        assertTrue(playerOneP.isPresent(), "Participation should not be null");
        assertTrue(playerOneP.get().isActive(), "Participation should be active");
        assertEquals(ParticipationRole.MEMBER, playerOneP.get().getParticipationRole(), "Participation should have the expected role MEMBER");

        Optional<Participation> playerTwoP = participationService.getParticipationByLobbyIdAndUserId(playerTwo.getId(), lobby.getId());
        assertTrue(playerTwoP.isPresent(), "Participation should not be null");
        assertTrue(playerTwoP.get().isActive(), "Participation should be active");
        assertEquals(ParticipationRole.MEMBER, playerTwoP.get().getParticipationRole(), "Participation should have the expected role MEMBER");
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
