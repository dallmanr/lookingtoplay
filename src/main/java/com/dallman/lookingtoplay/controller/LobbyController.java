package com.dallman.lookingtoplay.controller;

import com.dallman.lookingtoplay.dto.CreateLobbyForm;
import com.dallman.lookingtoplay.dto.LobbyView;
import com.dallman.lookingtoplay.exception.ExistingLobbyException;
import com.dallman.lookingtoplay.exception.LobbyNotFoundException;
import com.dallman.lookingtoplay.exception.PlatformNotFoundException;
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
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Coordinates browser workflows for discovering sessions and managing membership. */
@Controller
@RequestMapping("/lobbies")
public class LobbyController {

    private final LobbyService lobbyService;

    private final GameService gameService;

    private final UserService userService;

    private final PlatformService platformService;

    private final ParticipationService participationService;

    /*
        *   TODO - Add merge/update lobby method
        *   TODO - Leave lobby method
        *   TODO - Fix form submission to get just the selected platform for the given lobby in saveLobby()
        *   TODO - Delete lobby method
        *   TODO - Fix ability to join lobby multiple times/multiple participations
        *
     */

    @Autowired
    public LobbyController(LobbyService lobbyService, GameService gameService, UserService userService, PlatformService platformService, ParticipationService participationService) {
        this.lobbyService = lobbyService;
        this.gameService = gameService;
        this.userService = userService;
        this.platformService = platformService;
        this.participationService = participationService;
    }

//    TODO
//    Use of QueryParam to limit results/pagination?
//    LobbyView is a DTO, so remove instance variables that refer to persistent objects, e.g. game, owner, and store the values only
//    Add sorting
    /** Assembles a browseable summary of sessions that are accepting participants. */
    @GetMapping("/openlobbies")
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
                lobbyView.setLobbyName(lobby.getLobbyName());
                lobbyView.setLobbyStatus(lobby.getLobbyStatus());
                lobbyView.setMaxPlayers(lobby.getMaxPlayers());
                lobbyView.setLobbyDescription(lobby.getLobbyInfo());
                lobbyView.setPlatform(lobby.getPlatform());
                lobbyViews.add(lobbyView);
            }
            model.addAttribute("lobbyViews", lobbyViews);
            return "/lobbies/lobbies";
        } else {
            return "error";
        }
    }

    /** Prepares a creation form using the chosen title, its supported systems, and the signed-in person. */
    @GetMapping("/createlobby/{gameid}")
    public String createLobby(@PathVariable int gameid, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getUserFromSession(userDetails);
        Game game = gameService.findById(gameid);
        if (game != null && user != null) {
            CreateLobbyForm createLobbyForm = lobbyService.createNewLobbyForm(user);
            model.addAttribute("createLobbyForm", createLobbyForm);
            model.addAttribute("game", game);
            model.addAttribute("platforms", platformService.getGamePlatforms(game));
            return "/lobbies/newlobby";
        } else {
            model.addAttribute("error", new ExistingLobbyException("You are already in a lobby"));
            return "error";
        }
    }

    /** Validates submitted session details, persists them, or restores the form with validation feedback. */
    @PostMapping("/savelobby/{gameId}")
    public String saveNewLobby(@PathVariable int gameId, @Valid @ModelAttribute("createLobbyForm") CreateLobbyForm form,
                            BindingResult bindingResult, @AuthenticationPrincipal UserDetails userDetails, Model model) {

        User owner = getUserFromSession(userDetails);
        Game game = gameService.findById(gameId);
        if (bindingResult.hasErrors()) {
            model.addAttribute("game", game);
            model.addAttribute("platforms", platformService.getGamePlatforms(game));
            return "/lobbies/newlobby";
        }

        try {
            Lobby lobby = lobbyService.saveNewLobby(form, owner, game);
            return "redirect:/lobbies/viewlobby/" + lobby.getId();
        } catch (PlatformNotFoundException e) {
            bindingResult.rejectValue("platformId", "invalid", e.getMessage());
            model.addAttribute("game", game);
            model.addAttribute("platforms", platformService.getGamePlatforms(game));
            return "/lobbies/newlobby";
        }

    }

    /** Adds the signed-in person to a selected session and directs them to its detail page. */
    @PostMapping("/joinlobby/{id}")
    public String joinLobby(@PathVariable int id, @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUserFromSession(userDetails);
        Lobby lobby = lobbyService.joinLobby(id, user.getId());
        if (lobby == null) {
            return "error";
        } else {
            return "redirect:/lobbies/viewlobby/" + lobby.getId();
        }
    }

    //TODO edit should be restricted to owner
    //edit lobby needs list of platforms for the given game
    /** Gathers session, host, and membership data required by the detail view. */
    @GetMapping("/viewlobby/{id}")
    public String viewLobby(@PathVariable("id")int id, Model model) {
        Optional<Lobby> lobby = lobbyService.findById(id);
        if (lobby.isPresent()) {
            List<Platform> platforms = platformService.getGamePlatforms(lobby.get().getGame());
            model.addAttribute("lobby", lobby.get());
            model.addAttribute("lobbyStatuses", LobbyStatus.values());
            model.addAttribute("platforms", platforms);
            List<Participation> participations = participationService.findByLobbyId(lobby.get().getId());
            model.addAttribute("participations", participationService.findByLobbyId(lobby.get().getId()));
//            model.addAttribute("members", participationService.findUsersByParticipationRoleForLobby(lobby.getId(), ParticipationRole.MEMBER));
            model.addAttribute("owner", participationService.findUsersByParticipationRoleForLobby(lobby.get().getId(), ParticipationRole.OWNER).getFirst());
            return "/lobbies/lobbydetails";
        } else {
            return "error";
        }
    }

    @PostMapping("/removeparticipation/{pid}/{lid}")
    public String removeParticipationFromLobby(@PathVariable("pid") int pid, @PathVariable("lid") int lid) {
        // Get the lobby by id/model(?)
        // Find the participation by id
        // Remove Participation from lobby
        // Update lobby
        System.out.println("remove participation from lobby");
        return "redirect:/lobbies/edit/" + lid;
    }

    /** Deactivates the signed-in person's membership and returns to the session directory. */
    @PostMapping("/leavelobby/{id}")
    public String leaveLobby(@PathVariable("id") int id, @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUserFromSession(userDetails);
        Optional<Lobby> lobby = lobbyService.findById(id);
        if (lobby.isPresent()) {
            Optional<Participation> participation = participationService.getParticipationByLobbyIdAndUserId(user.getId(), lobby.get().getId());
            if (participation.isPresent()) {
                lobbyService.removeParticipation(lobby.get(), participation);
            } else {
                throw new RuntimeException("Participation for lobby " + lobby.get().getId() + " not found");
            }
        } else throw new LobbyNotFoundException("Lobby with id " + id + " not found");

        return "redirect:/lobbies/openlobbies";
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
