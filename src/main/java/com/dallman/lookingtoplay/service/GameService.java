package com.dallman.lookingtoplay.service;

import com.dallman.lookingtoplay.dto.IgdbGame;
import com.dallman.lookingtoplay.exception.GameAlreadyExistsException;
import com.dallman.lookingtoplay.exception.GameNotFoundException;
import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.repository.GameRepository;
import com.dallman.lookingtoplay.repository.PlatformRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Coordinates retrieval and persistence of locally maintained catalogue records. */
@Service
public class GameService {

    private final GameRepository gameRepository;

    private final PlatformRepository platformRepository;

    private final PlatformService platformService;

    public GameService(GameRepository gameRepository, PlatformRepository platformRepository, PlatformService platformService) {
        this.gameRepository = gameRepository;
        this.platformRepository = platformRepository;
        this.platformService = platformService;
    }

    /** Resolves a stored entry or raises the domain signal used when it is absent. */
    public Game findById(Integer id) {
        return gameRepository.findById(id).orElseThrow(() -> new GameNotFoundException("Game with not found with id: "+ id));
    }

    /** Locates a catalogue entry associated with a local system identifier. */
    public Optional<Game> findByPlatformId(int platformId) {
        return gameRepository.findByPlatforms(platformId);
    }

    /** Supports partial, case-insensitive matching for catalogue selection. */
    public Optional<List<Game>> findByName(String name) {
        Optional<List<Game>> games = gameRepository.findByNameContainingIgnoreCase(name);
        return games;
    }

    /** Supplies all locally available entries for browse views. */
    public List<Game> findAll() {
        List<Game> games = gameRepository.findAll();
        return games;
    }

    @Transactional
    public Game save(Game game) {
        return gameRepository.save(game);
    }

    @Transactional
    public void deleteById(int id) {
        Optional<Game> result = gameRepository.findById(id);
        Game tempGame = null;
        if (result.isPresent()) {
            tempGame = result.get();
            gameRepository.delete(tempGame);
        }
    }

    /** Imports selected external metadata, resolves its systems, and rejects duplicate source identifiers. */
    @Transactional
    public Game save(IgdbGame igdbGame, List<Integer> platformIds) {
        if (gameRepository.findByIgdbId(igdbGame.id()) != null) {
            throw new GameAlreadyExistsException(String.format("Game with id %d already exists", igdbGame.id()));
        }

        Game game = new Game();
        game.setIgdbId(igdbGame.id());
        game.setName(igdbGame.name());
        game.setSummary(igdbGame.summary());
        game.setFirstReleaseDate(igdbGame.firstReleaseDate());
        game.setRating(igdbGame.totalRating());
        game.setCoverId(igdbGame.cover());
        game.setReleaseStatus(igdbGame.gameStatus());
        game.setGameType(igdbGame.gameType());
        game.setUrl(igdbGame.url());
        game.setPlatforms(platformService.findOrCreateByIgdbIds(platformIds));

        return gameRepository.save(game);
    }

    public Game find() {
        return null;
    }
}
