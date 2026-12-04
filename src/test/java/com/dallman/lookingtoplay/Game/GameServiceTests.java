package com.dallman.lookingtoplay.game;


import com.dallman.lookingtoplay.exception.GameAlreadyExistsException;
import com.dallman.lookingtoplay.service.GameService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource("/.env.test.properties")
public class GameServiceTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private GameService gameService;

    /*
        Tests to create:
        1. Find a game by name - Should ignore casing
        2. Adding a new game
        3. Saving a duplicate game
        4. Viewing a games details
        5. Searching for a game
     */

    /*
        Start each test from a known state by having at least one game already in the database
    */
    @BeforeEach
    void setupDatabase() {
        System.out.println("setupDatabase");
        jdbcTemplate.execute("insert into games(name, summary, url, game_type, " +
                "igdb_id, first_release_date, rating, cover_id, release_status)" +
                "values ('CS2', 'pew pew', 'cs2.com', 1, 1, 1347926400, 2.2, 12345, 1);");
    }

    /*
        Clean up after each test, removing any data from the db
        Remove all games and reset the autonumber/pk
     */
    @AfterEach
    void cleanDatabase() {
        System.out.println("cleanDatabase");
        jdbcTemplate.execute("delete from games");
        jdbcTemplate.execute("ALTER TABLE games ALTER COLUMN game_id RESTART WITH 1");
    }

    /*
        Test that a game can be retrieved by name.
        Uses the setupDatabase data for validation.
     */
    @Test
    @DisplayName("1. Find game by name")
    void findGameByName() {
        System.out.println("findGameByName");
        Optional<List<Game>> game = gameService.findByName("CS2");

        System.out.println("Game by name: " + game.get().get(0).toString());
        assertFalse(game.get().isEmpty());
        assert (game.get().getFirst().getName().equals("CS2"));

    }

    /*
        Test to add a new, non-existing game.
        Game should be added to db.
        Controller should re-direct to the game details page.
    */
    @Test
    @DisplayName("2. Adding a new non-existing game")
    void saveNewGame() {
        Game newGame = new Game(2, "Hitman", 2, "hitman summary", 1347926400L, 4.4, "hitman-game.com", 2, 2,
                new ArrayList<>(List.of(new Platform(1), new Platform(2), new Platform(3))));

        gameService.save(newGame);

        System.out.printf("New game: %s%n", newGame);

        // Check the game exists
        assert (gameService.findByIgdbId(newGame.getIgdbId()).getIgdbId().equals(newGame.getIgdbId()));
        // Check we have 2 games
        assertEquals(2, gameService.findAll().size(), "Should be two games, CS2 and Hitman");

        // Check we are re-directed
    }


    /*
        Test to check you can't save the same game twice to the database, based on the igdb id.
        Should throw a game already exists exception.
     */
    @Test
    @DisplayName("3. Adding a duplicate game")
    void cantAddDuplicateGame() {
        // Create the duplicate game
        Game duplicateGame = new Game(1, "CS2", 1, "CS2 summary", 1347926400L, 2.2, "cs2.com", 1, 1,
                new ArrayList<>(List.of(new Platform(1), new Platform(2), new Platform(3))));

        // Verify GameAlreadyExistsException is thrown
        assertThrows(GameAlreadyExistsException.class, () -> gameService.save(duplicateGame));

        // Verify we still have just one game
        assert (gameService.findAll().size() == 1);
    }
}