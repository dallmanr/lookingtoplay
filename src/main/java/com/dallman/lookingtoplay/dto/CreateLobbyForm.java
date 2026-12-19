package com.dallman.lookingtoplay.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Carries validated browser input needed to propose a playable session. */
public class CreateLobbyForm {

    @NotBlank
    private String lobbyName;

    @NotBlank
    private String lobbyInfo;

    @Min(1)
    private int maxPlayers;

    private String gameName;


    @NotNull
    @Min(1)
    private Integer platformId;


    public CreateLobbyForm() {
    }

    public String getLobbyName() {
        return lobbyName;
    }

    public void setLobbyName(String lobbyName) {
        this.lobbyName = lobbyName;
    }

    public String getLobbyInfo() {
        return lobbyInfo;
    }

    public void setLobbyInfo(String lobbyInfo) {
        this.lobbyInfo = lobbyInfo;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }


    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }


    public Integer getPlatformId() {
        return platformId;
    }

    public void setPlatformId(Integer platformId) {
        this.platformId = platformId;
    }
}
