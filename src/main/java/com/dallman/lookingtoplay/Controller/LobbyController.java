package com.dallman.lookingtoplay.controller;

import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.service.LobbyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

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

    @GetMapping
    public String viewOpenLobbies() {
        Optional<List<Lobby>> lobbies = lobbyService.findAllOpenLobbies();
        if (lobbies.isPresent()) {
            return "/lobbies";
        } else {
            return "error";
        }
    }
}
