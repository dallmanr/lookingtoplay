package com.dallman.lookingtoplay.controller;

import com.dallman.lookingtoplay.exception.LobbyNotFoundException;
import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.service.LobbyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/lobbies")
public class LobbyController {

    private LobbyService lobbyService;

    @Autowired
    public LobbyController(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    @GetMapping("/lobbies")
    public String viewOpenLobbies() {
        Optional<List<Lobby>> lobbies = lobbyService.findOpenLobbies();
        if (lobbies.isPresent()) {
            return "/viewlobbies";
        } else {
            return "error";
        }
    }

    @GetMapping("/newlobby")
    public String createLobby(@ModelAttribute Lobby lobby, Model model) {
        model.addAttribute("lobby", new Lobby());
        return "/newlobby";
    }

    @PostMapping("/savelobby")
    public String saveLobby(@ModelAttribute Lobby lobby, Model model) {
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
            LobbyNotFoundException lobbyNotFoundException = new LobbyNotFoundException("Lobby with id: " + lobby.getId() + " not found");
            model.addAttribute("exception", lobby);
            return "error";
        }
    }
}
