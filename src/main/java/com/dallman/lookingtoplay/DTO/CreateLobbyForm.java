package com.dallman.lookingtoplay.dto;

import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.game.Platform;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.participation.ParticipationRole;
import com.dallman.lookingtoplay.user.User;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

public class CreateLobbyForm {

    @NotBlank
    private String lobbyName;

    @NotBlank
    private String lobbyInfo;

    @Min(1)
    private int maxPlayers;

    @NotBlank
    private Game game;

    private List<Platform> platforms = new ArrayList<>();

    private int platformId;

    private Participation participation;

    public CreateLobbyForm() {
        this.participation = new Participation();
        this.participation.setParticipationRole(ParticipationRole.OWNER);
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

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public List<Platform> getPlatforms() {
        return platforms;
    }

    public void setPlatforms(List<Platform> platforms) {
        this.platforms = platforms;
    }

    public int getPlatformId() {
        return platformId;
    }

    public void setPlatformId(int platformId) {
        this.platformId = platformId;
    }

    public Participation getParticipation() {
        return participation;
    }

    public void setParticipation(Participation participation) {
        this.participation = participation;
    }
}
