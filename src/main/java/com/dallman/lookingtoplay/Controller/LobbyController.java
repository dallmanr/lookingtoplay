package com.dallman.lookingtoplay.controller;

import com.dallman.lookingtoplay.dto.CreateLobbyForm;
import com.dallman.lookingtoplay.dto.LobbyView;
import com.dallman.lookingtoplay.exception.GameNotFoundException;
import com.dallman.lookingtoplay.exception.LobbyNotFoundException;
import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.game.Platform;
import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.participation.ParticipationRole;
import com.dallman.lookingtoplay.service.*;
import com.dallman.lookingtoplay.user.User;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/lobbies")
public class LobbyController {

    private final LobbyService lobbyService;

    private final GameService gameService;

    private final UserService userService;

    private final PlatformService platformService;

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
    public String viewOpenLobbies(Model model) {
        List<Lobby> openLobbies = lobbyService.findByLobbyStatus(LobbyStatus.OPEN);

        if (openLobbies != null) {
            List<LobbyView> lobbyViews = new ArrayList<>();
            for (Lobby lobby : openLobbies) {
                User ownerParticipation = participationService.findUsersByParticipationRoleForLobby(lobby.getId(), ParticipationRole.OWNER).getFirst();
                LobbyView lobbyView = new LobbyView();
                lobbyView.setLobbyId(lobby.getId());
                lobbyView.setOwner(ownerParticipation);
                lobbyView.setOwnerRating(5);
                lobbyView.setGame(lobby.getGame());
                lobbyView.setParticipationMembers(participationService.findUsersByParticipationRoleForLobby(lobby.getId(), ParticipationRole.MEMBER));
                lobbyView.setLobbyName(lobby.getLobbyName());
                lobbyView.setLobbyStatus(lobby.getLobbyStatus());
                lobbyView.setMaxPlayers(lobby.getMaxPlayers());
                lobbyView.setLobbyDescription(lobby.getLobbyInfo());
                lobbyView.setPlatform(new Platform(6, "PC", "PC"));
                lobbyViews.add(lobbyView);
            }
            model.addAttribute("lobbyViews", lobbyViews);
            return "/lobbies/lobbies";
        } else {
            return "error";
        }
    }

    @GetMapping("/createlobby")
    public String createLobby(@RequestParam int gameid, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getUserFromSession(userDetails);
        List<Lobby> lobbies = lobbyService.findOpenLobbiesByUserId(user, LobbyStatus.OPEN);
        if (!lobbies.isEmpty()) {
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
        User user = getUserFromSession(userDetails);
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
        //TODO - Fix form submission to get just the selected platform for the given lobby
//        lobby.setLobbyPlatform(form.getPlatforms().getFirst());

        lobbyService.saveLobby(lobby);

        return "redirect:/lobbies/details" + lobby.getId();
    }

    //TODO
    // User shouldn't be able to join or see the button to join if already in the lobby
    @PostMapping("/joinlobby/{id}")
    public String joinLobby(@PathVariable int id, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        Lobby lobby = lobbyService.findById(id);
        if (lobby == null) {
            return "error";
        } else {
            User user = getUserFromSession(userDetails);
            Participation member = new Participation(user, lobby, ParticipationRole.MEMBER);
            lobby.addParticipation(member);
            lobbyService.saveLobby(lobby);
            return "redirect:/lobbies/viewlobby/" + lobby.getId();
        }
    }

    //TODO edit should be restricted to owner
    //edit lobby needs list of platforms for the given game
    //Game should not be editable when created
    //Needs delete lobby button
    @GetMapping("/viewlobby/{id}")
    public String viewLobby(@PathVariable("id")int id, Model model) {
        Lobby lobby = lobbyService.findById(id);
        if (lobby != null) {
            List<Platform> platforms = platformService.getGamePlatforms(lobby.getGame());
            model.addAttribute("lobby", lobby);
            model.addAttribute("lobbyStatuses", LobbyStatus.values());
            model.addAttribute("platforms", platforms);
            List<Participation> participations = participationService.findByLobbyId(lobby.getId());
            model.addAttribute("participations", participationService.findByLobbyId(lobby.getId()));
//            model.addAttribute("members", participationService.findUsersByParticipationRoleForLobby(lobby.getId(), ParticipationRole.MEMBER));
            model.addAttribute("owner", participationService.findUsersByParticipationRoleForLobby(lobby.getId(), ParticipationRole.OWNER).getFirst());
            return "/lobbies/lobbydetails";
        } else {
            return "error";
        }
    }

    @PostMapping("/removeparticipation/{pid}/{lid}")
    @Transactional
    public String removeParticipationFromLobby(@PathVariable("pid") int pid, @PathVariable("lid") int lid, Model model) {
        // Get the lobby by id/model(?)
        // Find the participation by id
        // Remove Participation from lobby
        // Update lobby
        System.out.println("remove participation from lobby");
        return "redirect:/lobbies/edit/" + lid;
    }

    @PostMapping
    @Transactional
    public String leaveLobby(@PathVariable("id") int id, Model model) {


        return "redirect:lobbies/";
    }

    @GetMapping("/viewparticipation/{id}")
    public String viewParticipation(@PathVariable("id") int id, Model model) {
        System.out.println("view participation from lobby");
        Optional<Participation> participation = participationService.findById(id);
        if (participation.isPresent()) {
            model.addAttribute("participation", participation);
//            return "/participation/viewparticipation";
            return "redirect:/lobbies/edit/" + 23;
        } else  {
            return "error";
        }
    }

    private User getUserFromSession(UserDetails userDetails) {
        return userService.findByUsername(userDetails.getUsername());
    }
}
