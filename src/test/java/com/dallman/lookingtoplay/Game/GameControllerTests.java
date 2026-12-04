package com.dallman.lookingtoplay.game;

import com.dallman.lookingtoplay.controller.GameController;
import com.dallman.lookingtoplay.dto.IgdbGame;
import com.dallman.lookingtoplay.exception.GameAlreadyExistsException;
import com.dallman.lookingtoplay.service.GameService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.ModelAndViewAssert;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource("/.env.test.properties")
public class GameControllerTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private GameController gameController;

    @Autowired
    private GameService gameService;

    @Autowired
    MockMvc mockMvc;

    /*
        Tests to create:
        1. Saving a new, non-duplicate game
        2. Saving a duplicate game
        3. Viewing a games details
        4. Searching for a game
     */

    /*
        Start each test from a known state by having at least one game already in the database
    */
    @BeforeEach
    void setupDatabase() {
        System.out.println("setupDatabase");
        jdbcTemplate.execute("insert into games(name, summary, url, game_type, igdb_id, first_release_date, rating, cover_id, release_status)" +
                                "values ('CS2', 'pew pew', 'cs2.com', 1, 1, 1347926400, 2.2, 12345, 1);");
    }

    /*
        Clean up after each test, removing any data from the db
        Remove all games and reset the autonumber/pk
     */
    @AfterEach
    void cleanDatabase() {
        System.out.println("cleanDatabase");
        jdbcTemplate.execute("delete from platform_game");
        jdbcTemplate.execute("delete from platforms");
        jdbcTemplate.execute("delete from games");
        jdbcTemplate.execute("ALTER TABLE games ALTER COLUMN game_id RESTART WITH 1");
    }

    @Test
    @WithMockUser(username = "user", roles = "USER") // Users need to be logged in to save a game so use a mock user
    @DisplayName("1. Save new, non-duplicate game")
    void saveNewGame() throws Exception {

        IgdbGame igdbGame = createNewIgdbGame();

        MvcResult mvcResult = mockMvc.perform(post("/games/savegame")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("id", String.valueOf(igdbGame.id()))
                        .param("name", igdbGame.name())
                        .param("summary", igdbGame.summary())
                        .param("firstReleaseDate", igdbGame.firstReleaseDate().toString())
                        .param("totalRating", igdbGame.totalRating().toString())
                        .param("url", igdbGame.url())
                        .param("cover", igdbGame.cover().toString())
                        .param("gameType", igdbGame.gameType().toString())
                        .param("platforms", "1", "2", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/games/viewgamedetails/2"))
                .andReturn();

        ModelAndView modelAndView = mvcResult.getModelAndView();
        // Check the game has been saved
        Game savedGame = gameService.findByIgdbId(igdbGame.id());
        System.out.println("savedGame: " + savedGame);
        assertNotNull(savedGame);

        // Check we are re-directed correctly
        ModelAndViewAssert.assertViewName(modelAndView, "redirect:/games/viewgamedetails/2");
    }


    @Test
    @WithMockUser(username = "user", roles = "USER") // Users need to be logged in to save a game so use a mock user
    @DisplayName("2. Save new, duplicate game")
    void saveNewGameDuplicate() throws Exception {
        IgdbGame igdbGame = createDuplicateGame();

        MvcResult mvcResult = mockMvc.perform(post("/games/savegame")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("id", String.valueOf(igdbGame.id()))
                        .param("name", igdbGame.name())
                        .param("summary", igdbGame.summary())
                        .param("firstReleaseDate", igdbGame.firstReleaseDate().toString())
                        .param("totalRating", igdbGame.totalRating().toString())
                        .param("url", igdbGame.url())
                        .param("cover", igdbGame.cover().toString())
                        .param("gameType", igdbGame.gameType().toString())
                        .param("platforms", "1", "2", "3"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(result -> assertTrue(result.getResolvedException() instanceof GameAlreadyExistsException))
                .andReturn();

        ModelAndView modelAndView = mvcResult.getModelAndView();
        // We should be on the same page
        ModelAndViewAssert.assertViewName(modelAndView, "/games/addnewgame");

        // Check the game is not in the database
        assertTrue(gameService.findAll().size() == 1);
        assertTrue(gameService.findByName(igdbGame.name()).stream().count() == 1);
    }

    @Test
    @DisplayName("3. Viewing a games details")
    @WithMockUser(username = "user", roles = "USER") // Users need to be logged in to save a game so use a mock user
    void viewGameDetails() throws Exception {
        // Retrieve the game from the database that is created during test setup
        Game game = gameService.findByIgdbId(1);
        MvcResult mvcResult = mockMvc.perform(get("/games/viewgamedetails")
                        .with(csrf())
                        .param("id", game.getId().toString()))
                .andReturn();

        ModelAndView modelAndView = mvcResult.getModelAndView();
        ModelAndViewAssert.assertViewName(modelAndView, "/games/viewgamedetails");
        ModelAndViewAssert.assertModelAttributeValue(modelAndView, "game", game);
    }


    /*
        Create a new IGDB Game that is not the same as any Game already in the database
     */
    IgdbGame createNewIgdbGame() {
        IgdbGame igdbGame = new IgdbGame(2, "Hitman", "hitman summary", 1347926400L, 2.2, 1, 1, "hitman-game.com", 2,
                new ArrayList<Integer>(List.of(1, 2, 3)));

        return igdbGame;
    }

    /*
        Create an IGDB Game instance for a Game that already exists in the database
        The Game is inserted during setUpDatabase()
     */
    IgdbGame createDuplicateGame() {
        IgdbGame igdbGame = new IgdbGame(1, "CS2", "CS2 summary", 1347926400L, 4.4, 1, 1, "cs2-game.com", 2,
                new ArrayList<Integer>(List.of(1, 2, 3)));

        return igdbGame;
    }
}
