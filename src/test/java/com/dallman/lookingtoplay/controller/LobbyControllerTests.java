package com.dallman.lookingtoplay.controller;

import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.game.Platform;
import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.repository.GameRepository;
import com.dallman.lookingtoplay.repository.LobbyRepository;
import com.dallman.lookingtoplay.repository.ParticipationRepository;
import com.dallman.lookingtoplay.repository.PlatformRepository;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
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
    private PlatformRepository platformRepository;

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
        platformRepository.deleteAll();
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
                .andExpect(model().attributeExists("platforms"))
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
        Platform platform = platformRepository.save(new Platform(101, "PC", "PC"));
        platform.addGame(game);
        platformRepository.save(platform);

        mockMvc.perform(post("/lobbies/savelobby/" + game.getId())
                        .with(csrf())
                        .param("lobbyName", "Test lobby")
                        .param("lobbyInfo", "Lobby details")
                        .param("maxPlayers", "4")
                        .param("platformId", Integer.toString(platform.getId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/lobbies/viewlobby/*"));

        Lobby savedLobby = lobbyRepository.findAll().get(0);
        assertEquals("Test lobby", savedLobby.getName());
        assertEquals("Lobby details", savedLobby.getLobbyInfo());
        assertEquals(4, savedLobby.getMaxPlayers());
        assertEquals(game.getId(), savedLobby.getGame().getId());
        assertEquals(LobbyStatus.OPEN, savedLobby.getLobbyStatus());
    }

    @Test
    @WithMockUser(username = "lobby-owner", roles = "USER")
    void rendersValidationErrorsWithGameAndPlatforms() throws Exception {
        mockMvc.perform(post("/lobbies/savelobby/" + game.getId()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("/lobbies/newlobby"))
                .andExpect(model().attributeExists("game", "platforms", "createLobbyForm"));

        assertTrue(lobbyRepository.findAll().isEmpty());
    }

    @Test
    @WithMockUser(username = "lobby-owner", roles = "USER")
    void returnsConflictPageWhenOwnerSubmitsAnotherLobby() throws Exception {
        Platform platform = platformRepository.save(new Platform(101, "PC", "PC"));
        platform.addGame(game);
        platformRepository.save(platform);

        postValidLobby("First lobby", platform.getId());

        String html = mockMvc.perform(post("/lobbies/savelobby/" + game.getId())
                        .with(csrf())
                        .param("lobbyName", "Second lobby")
                        .param("lobbyInfo", "Lobby details")
                        .param("maxPlayers", "4")
                        .param("platformId", Integer.toString(platform.getId())))
                .andExpect(status().isConflict())
                .andExpect(view().name("error"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertTrue(html.contains("already in an OPEN lobby"));
        assertEquals(1, lobbyRepository.findAll().size());
    }

    @Test
    @WithMockUser(username = "lobby-owner", roles = "USER")
    void returnsNotFoundPageForUnknownGame() throws Exception {
        mockMvc.perform(get("/lobbies/createlobby/999999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"));
    }

    private void postValidLobby(String lobbyName, int platformId) throws Exception {
        mockMvc.perform(post("/lobbies/savelobby/" + game.getId())
                        .with(csrf())
                        .param("lobbyName", lobbyName)
                        .param("lobbyInfo", "Lobby details")
                        .param("maxPlayers", "4")
                        .param("platformId", Integer.toString(platformId)))
                .andExpect(status().is3xxRedirection());
    }
}