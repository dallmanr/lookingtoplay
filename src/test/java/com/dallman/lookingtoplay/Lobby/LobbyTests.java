package com.dallman.lookingtoplay.lobby;

import com.dallman.lookingtoplay.authority.Authority;
import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.participation.ParticipationRole;
import com.dallman.lookingtoplay.repository.*;
import com.dallman.lookingtoplay.service.LobbyService;
import com.dallman.lookingtoplay.service.ParticipationService;
import com.dallman.lookingtoplay.user.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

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
    private UserRepository userRepository;

    @Autowired
    private GameRepository gameRepository;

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

        Lobby lobby = new Lobby("lobby test", "This is a test lobby", game);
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

        //Get all the users from the saved lobby
        List<User> users = participationService.findUsersByLobbyId(savedLobby.getId());

        // For each user, check they are in the same lobby together
        for (User user : users) {
            //TODO
        }
        //Check owner, PlayerOne and PlayerTwo exist and with the correct role status

        List<Participation> participations = participationService.findAll();
        assertEquals(3, participations.size(), "Owner, PlayerOne and PlayerTwo should be Participants");


        assertTrue(lobbyService.findAll().size() == 1, "There should be one lobby");
        assertTrue(lobbyService.findOpenLobbies().size() == 1, "There should be one open lobbies");



    }


    @DisplayName("Own no more than 1 lobby")
    void ownNoMoreThanOneLobby() {

    }
}
