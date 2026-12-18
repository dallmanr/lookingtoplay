package com.dallman.lookingtoplay.controller;

import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.repository.GameRepository;
import com.dallman.lookingtoplay.repository.LobbyRepository;
import com.dallman.lookingtoplay.repository.ParticipationRepository;
import com.dallman.lookingtoplay.repository.UserRepository;
import com.dallman.lookingtoplay.user.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "/.env.test.properties")
class LobbyControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LobbyRepository lobbyRepository;

    @Autowired
    private ParticipationRepository participationRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Game game;

    @BeforeEach
    void setUp() {
        game = gameRepository.save(new Game(101, "Test Game", 1, "A test game", 123L, 4.0, "test.example", 1, 1));
        userRepository.save(new User("lobby-owner", "Test", "Owner", "owner@example.com", "password", true));
    }

    @AfterEach
    void cleanUp() {
        participationRepository.deleteAll();
        lobbyRepository.deleteAll();
        gameRepository.deleteAll();
        userRepository.deleteAll();
        jdbcTemplate.execute("ALTER TABLE games ALTER COLUMN game_id RESTART WITH 1");
        jdbcTemplate.execute("ALTER TABLE lobbies ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.execute("ALTER TABLE participations ALTER COLUMN id RESTART WITH 1");
        jdbcTemplate.execute("ALTER TABLE users ALTER COLUMN user_id RESTART WITH 1");
    }

    @Test
    @WithMockUser(username = "lobby-owner", roles = "USER")
    void rendersNewLobbyFormWithNullablePlatformSelection() throws Exception {
        String html = mockMvc.perform(get("/lobbies/createlobby/" + game.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("/lobbies/newlobby"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertTrue(html.contains("/lobbies/savelobby/" + game.getId()));
        assertTrue(html.contains("name=\"platformId\""));
        assertTrue(html.contains("<option value=\"\">Select Platform</option>"));
    }

    @Test
    @WithMockUser(username = "lobby-owner", roles = "USER")
    void savesLobbyWithSelectedGameAndOpenStatus() throws Exception {
        mockMvc.perform(post("/lobbies/savelobby")
                        .with(csrf())
                        .param("gameId", game.getId().toString())
                        .param("name", "Test lobby")
                        .param("lobbyInfo", "Lobby details")
                        .param("maxPlayers", "4")
                        .param("lobbyStatus", "CLOSED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/lobbies/viewlobby?id=*"));

        Lobby savedLobby = lobbyRepository.findAll().get(0);
        assertEquals("Test lobby", savedLobby.getName());
        assertEquals("Lobby details", savedLobby.getLobbyInfo());
        assertEquals(4, savedLobby.getMaxPlayers());
        assertEquals(game.getId(), savedLobby.getGame().getId());
        assertEquals(LobbyStatus.OPEN, savedLobby.getLobbyStatus());
    }
}