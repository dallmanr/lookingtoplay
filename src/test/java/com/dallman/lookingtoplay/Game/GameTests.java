package com.dallman.lookingtoplay.game;

import com.dallman.lookingtoplay.dto.IgdbGame;
import com.dallman.lookingtoplay.exception.GameAlreadyExistsException;
import com.dallman.lookingtoplay.repository.GameRepository;
import com.dallman.lookingtoplay.repository.PlatformRepository;
import com.dallman.lookingtoplay.service.GameService;
import com.dallman.lookingtoplay.service.PlatformService;
import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(locations = "/.env.test.properties")
public class GameTests {

    @Autowired
    private GameService gameService;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private PlatformRepository platformRepository;

    @Autowired
    private PlatformService platformService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    EntityManager em;

    @BeforeEach
    void beforeEach() {
        jdbcTemplate.execute("insert into games(name, summary, url, game_type, " +
                "igdb_id, first_release_date, rating, cover_id, release_status)" +
                "values ('CS2', 'pew pew', 'cs2.com', 1, 1, 1347926400, 2.2, 12345, 1);");

        Game gameOne = new Game(2,"Game One", 1,"Game summary", 1L, 1.0, "www.website.com", 1, 1);
        Game gameTwo = new Game(3,"Game Two", 2,"Game summary", 2L, 2.0, "www.website.com", 2, 2);
        gameRepository.save(gameOne);
        gameRepository.save(gameTwo);
    }

    @AfterEach
    public void afterEach() {
        platformRepository.deleteAll();
        gameRepository.deleteAll();

//        jdbcTemplate.execute("delete from platforms"); // Delete from the joinColumns (association holder) first
//        jdbcTemplate.execute("delete from games");
        jdbcTemplate.execute("ALTER TABLE games ALTER COLUMN game_id RESTART WITH 1");
        jdbcTemplate.execute("ALTER TABLE platforms ALTER COLUMN id RESTART WITH 1");
    }

    /*
    * Console commands:
    * a. mvn clean test - Cleans and runs tests - Will also create code coverage report now JaCoCo has been added to POM
    * b. mvn site - HTML reports with SureFire. target/site/surefire/index.html
    * assertThrows needs lambda expression ExceptionType.class, () -> method that throws
    * 1. Check what lobbies the game belongs to
    * 2. Check what platforms the game is on
    * 3. Check a game cannot be saved twice
    * 4. Fuzzy name search
    * */

    @Test
    @DisplayName("Checking a game cannot be saved twice with the same Igdb ID")
    public void cannotSaveGameTwice() {
        // An example Igdb Game
        // "values ('CS2', 'pew pew', 'cs2.com', 1, 1, 1347926400, 2.2, 12345, 1)"); - From our @BeforeEach for reference

        IgdbGame duplicateGame = getDuplicateGame();
        // Trying to add a game with the same ID should throw an exception
        assertThrows(GameAlreadyExistsException.class, () -> gameService.save(duplicateGame, duplicateGame.platforms()), "Shouldn't be able to add a game with the same Igdb ID");

        // We should only have the tree games from our @BeforeEach in our db
        assertEquals(3, gameRepository.count());
        Optional<List<Game>> findByName = gameRepository.findByNameIgnoreCase(duplicateGame.name());

        assertTrue(gameRepository.findByNameIgnoreCase(duplicateGame.name()).get().size() == 1, "Game with IGDB ID 1 should only exist once");
    }

    @Test
    @DisplayName("Adding Platforms to a game")
    @Transactional
    public void addPlatformsToGame()  {
        // Obtain our game from the @BeforeEach
        Game game = gameService.findById(1);

        // Create a list of new platforms that do not currently exist in the database
        // findOrCreateByPlatformIgdbId will return the newly created platforms so add these to our saved list
        List<Platform> saved = new ArrayList<>();
        for (Platform platform : List.of(
                new Platform(1, "PC", "Computer"),
                new Platform(2, "SW", "Nintendo Switch"),
                new Platform(3, "XBOX", "Xbox"))) {
            saved.add(platformService.findOrCreateByPlatformIgdbId(platform));
        }

        // For our newly created and saved platforms, add the game
        for (Platform platform : saved) {
            platformService.addGameToPlatform(platform, game);
        }

        assertEquals(3, platformRepository.count(), "Should still be 3 platforms in the database");
        assertEquals(3, gameRepository.count(), "Should be 3 games in the database");

        // Clear anything held in memory so that we then check against the saved objects
        em.flush();
        em.clear();

        for (Platform platform : saved) {
            // We check that the game is on the platform using our boolean query
            assertTrue(platformRepository.existsGameOnPlatform(platform.getId(), game.getId()));

            // We get the platform the game is on
            Platform found = platformRepository.findByIdWithGames(platform.getId()).orElseThrow();
            assertTrue(Hibernate.isInitialized(found.getGames()), "fetch join should have loaded games");
            // The current platform should have just our one game
            assertEquals(1, found.getGames().size());
            // The single game on our platform should match our existing game
            assertEquals(game.getId(), found.getGames().get(0).getId());

            // Check from the game side that the game is also on the platform
            assertTrue(found.getGames().get(0).getPlatforms().stream()
                    .anyMatch(p -> p.getId() ==platform.getId()));
        }

    }


    static IgdbGame getDuplicateGame() {
        IgdbGame igdbGame = new IgdbGame(1, "CS2", "A Summary",
                1457654400L, 4.5, 123456, 2, "website.com", 1, new ArrayList<>(List.of(1)));

        return igdbGame;
    }


    static IgdbGame getUniqueGame() {
        IgdbGame igdbGame = new IgdbGame(4, "Another new game", "A Summary for another new game",
                1457654400L, 2.5, 654321, 3, "website.com", 1, new ArrayList<>(List.of(1)));

        return igdbGame;
    }

    @Test
    @DisplayName("Find by name containing, ignore case")
    public void findByNameContainingIgnoreCase() {
        assertNotNull(gameService.findByName("cs"), "Should return 'CS2'");
        Optional<List<Game>> foundByName = gameService.findByName("game");
        assertTrue(foundByName.isPresent(), "Should not be null");

        List<String> expected = List.of("Game One", "Game Two");

        assertTrue(
                expected.stream().allMatch(expectedName ->
                        foundByName.get().stream().anyMatch(game ->
                                expectedName.equals(game.getName())
                        )
                ),
                "Should contain every expected game name"
        );
    }
}
