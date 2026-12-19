package com.dallman.lookingtoplay.repository;

import com.dallman.lookingtoplay.game.Game;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Defines database lookups used to find catalogue entries by source key, title, or supported system. */
public interface GameRepository extends JpaRepository<Game, Integer> {

    Optional<List<Game>> findByNameIgnoreCase(String name);

    Optional<Game> findByPlatforms(int platformId);

    Game findByIgdbId(Integer id);

    Optional<List<Game>> findByNameContainingIgnoreCase(String name);
}
