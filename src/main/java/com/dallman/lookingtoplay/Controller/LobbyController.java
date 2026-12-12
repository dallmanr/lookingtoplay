package com.dallman.lookingtoplay.controller;

import com.dallman.lookingtoplay.dto.CreateLobbyForm;
import com.dallman.lookingtoplay.exception.GameNotFoundException;
import com.dallman.lookingtoplay.exception.LobbyNotFoundException;
import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.game.Platform;
import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.participation.ParticipationRole;
import com.dallman.lookingtoplay.security.CustomUserDetailsService;
import com.dallman.lookingtoplay.service.*;
import com.dallman.lookingtoplay.user.User;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/lobbies")
public class LobbyController {

    private LobbyService lobbyService;

    private GameService gameService;

    private UserService userService;

    private PlatformService platformService;

    private ParticipationService participationService;


    @Autowired
    public LobbyController(LobbyService lobbyService, GameService gameService, UserService userService, PlatformService platformService, ParticipationService participationService) {
        this.lobbyService = lobbyService;
        this.gameService = gameService;
        this.userService = userService;
        this.platformService = platformService;
        this.participationService = participationService;
    }

    @GetMapping("/lobbies")
    public String viewOpenLobbies() {
        List<Lobby> lobbies = lobbyService.findOpenLobbies();
        if (lobbies != null) {
            return "/lobbies//viewlobbies";
        } else {
            return "error";
        }
    }

    @GetMapping("/createlobby")
    public String createLobby(@RequestParam int gameid, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getUserfromSession(userDetails);
        List<Lobby> lobbies = lobbyService.findOpenLobbiesByUserId(user, LobbyStatus.OPEN);
        if  (lobbies.size() > 0) {
            model.addAttribute("error", new RuntimeException("You are already in an active lobby and cannot be in another"));
            return "error";
        }

        Game game = gameService.findById(gameid);
        if (game == null) {
            model.addAttribute("error", new GameNotFoundException("Game with id " + gameid + " not found"));
            return "error";
        }

        List<Platform> platforms = platformService.getGamePlatforms(game);
        CreateLobbyForm createLobbyForm = new CreateLobbyForm();
        createLobbyForm.setPlatforms(platforms);
        model.addAttribute("createLobbyForm", createLobbyForm);
        model.addAttribute("game", game);

        return "/lobbies/newlobby";
    }

    @PostMapping("/savelobby")
    public String saveLobby(@Valid @ModelAttribute CreateLobbyForm form, @RequestParam int gameId,
                            @AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getUserfromSession(userDetails);
        Game game = gameService.findById(gameId);
        if (game == null) {
            model.addAttribute("error", new GameNotFoundException("Game with id " + gameId + " not found"));
            return "error";
        }

        Lobby lobby = new Lobby();
        lobby.setGame(game);
        lobby.setLobbyName(form.getLobbyName());
        lobby.setLobbyInfo(form.getLobbyInfo());
        lobby.setLobbyStatus(LobbyStatus.OPEN);
        lobby.setMaxPlayers(form.getMaxPlayers());
        lobby.addParticipation(form.getParticipation());
        //Participation
        form.getParticipation().setLobby(lobby);
        form.getParticipation().setUser(user);


        lobbyService.saveLobby(lobby);

        return "redirect:/lobbies/lobbyinfo" + lobby.getId();
    }

    @GetMapping("/viewlobby")
    public String viewLobbyInfo(@RequestParam("id") int id, Model model) {
        Lobby lobby = lobbyService.findById(id);
        if (lobby != null) {
            model.addAttribute("lobby", lobby);
            return "/lobbies/lobbyinfo";
        } else {
            LobbyNotFoundException lobbyNotFoundException = new LobbyNotFoundException("Lobby with id: " + id + " not found");
            model.addAttribute("exception", lobbyNotFoundException);
            return "error";
        }
    }

    private User getUserfromSession(UserDetails userDetails) {
        return userService.findByUsername(userDetails.getUsername());
    }
}
