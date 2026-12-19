package com.dallman.lookingtoplay.controller;

import com.dallman.lookingtoplay.dto.IgdbGame;
import com.dallman.lookingtoplay.dto.IgdbPlatform;
import com.dallman.lookingtoplay.exception.GameNotFoundException;
import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.service.GameService;
import com.dallman.lookingtoplay.service.IgdbGamesClient;
import com.dallman.lookingtoplay.service.IgdbPlatformsClient;
import com.dallman.lookingtoplay.service.PlatformService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Translates browser interactions with the title catalogue into views and persistence actions. */
@Controller
@RequestMapping("/games")
public class GameController {

    private final GameService gameService;
    private final PlatformService platformService;
    private final IgdbGamesClient igdbGamesClient;
    private final IgdbPlatformsClient igdbPlatformsClient;

    @Autowired
    public GameController(GameService gameService, PlatformService platformService,
                          IgdbGamesClient igdbGamesClient,  IgdbPlatformsClient igdbPlatformsClient) {
        this.gameService = gameService;
        this.igdbGamesClient = igdbGamesClient;
        this.platformService = platformService;
        this.igdbPlatformsClient = igdbPlatformsClient;
    }


    /** Populates the landing view with entries currently available in the local catalogue. */
    @RequestMapping("/")
    public String index(Model model) {
        List<Game> games = gameService.findAll();
        model.addAttribute("games", games);
        return "index";
    }

    /** Supplies locally stored matches to the results view. */
    @GetMapping("/search")
    public String search(Model model, @RequestParam(name="name") String name) {
        Optional<List<Game>> games = gameService.findByName(name);
        if (!games.isPresent()) {
            model.addAttribute("games", new ArrayList<Game>());
        } else {
            model.addAttribute("games", games.get());
        }
        return "/games/searchgame";
    }

    /** Retrieves external catalogue candidates when the local collection is insufficient. */
    @GetMapping("/addnewgame")
    public String searchForNewGame(@RequestParam(name="name") String name, Model model) {
        List<IgdbGame> response = igdbGamesClient.searchGameName(name);
        if  (response != null && !response.isEmpty()) {
            model.addAttribute("response", response);
        }
        return "/games/addnewgame";
    }

    /** Prepares a confirmation view with selected external metadata and supported systems. */
    @GetMapping("/newgamedetails")
    public String newGameDetails(@RequestParam(name="id") int id, Model model) {
        IgdbGame igdbGame = igdbGamesClient.findById(id);
        if (igdbGame != null) {
            model.addAttribute("igdbGame", igdbGame);
            List<IgdbPlatform> platforms = igdbPlatformsClient.getPlatformInfo(igdbGame.platforms());
            if (platforms != null && !platforms.isEmpty()) {
                model.addAttribute("platforms", platforms);
            }
        }
        return "/games/newgamedetails";
    }

    /** Builds the detail page for a stored entry, or routes missing records to the error view. */
    @GetMapping("/viewgamedetails")
    public String viewGameDetails(@RequestParam("id")int id, Model model) {
        Game game = gameService.findById(id);
        if (game != null) {
            model.addAttribute("game", game);
            Long epochSeconds = game.getFirstReleaseDate();
            String firstReleaseDate = epochSeconds == null ? "?" : epochSeconds.toString();
            model.addAttribute("firstReleaseDate", firstReleaseDate);
            return "/games/viewgamedetails";
        } else {
            model.addAttribute("error", new GameNotFoundException("Game not found"));
            return "error";
        }
    }

    /** Persists selected external metadata and directs the browser to the new entry's detail page. */
    @PostMapping("/savegame")
    public String saveNewGame(@ModelAttribute IgdbGame igdbGame, @RequestParam(name="platformIds", required=false) List<Integer> platformIds, Model model) {
        Game game = gameService.save(igdbGame,  platformIds);
        model.addAttribute("game", game);
        Long epochSeconds  = game.getFirstReleaseDate();
        String firstReleaseDate = epochSeconds == null ? "?" : epochSeconds.toString();
        model.addAttribute("firstReleaseDate", firstReleaseDate);
        return "redirect:/games/viewgamedetails?id=" + game.getId();
    }

}
