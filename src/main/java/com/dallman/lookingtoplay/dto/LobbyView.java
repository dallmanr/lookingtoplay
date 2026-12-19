package com.dallman.lookingtoplay.dto;

import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.game.Platform;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.user.User;

import java.time.Instant;
import java.util.List;

/** Bundles the details required to render one session in the browse interface. */
public class LobbyView {

    private Game game;

    private int lobbyId;

    private User owner;

    private int ownerRating;

    private Platform platform;

    private List<User> participationMembers;

    private int maxPlayers;

    private String lobbyName;

    private String lobbyDescription;

    private LobbyStatus lobbyStatus;

    private Instant createdDate;

    public int getLobbyId() {
        return lobbyId;
    }

    public void setLobbyId(int lobbyId) {
        this.lobbyId = lobbyId;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public int getOwnerRating() {
        return ownerRating;
    }

    public void setOwnerRating(int ownerRating) {
        this.ownerRating = ownerRating;
    }

    public Platform getPlatform() {
        return platform;
    }

    public void setPlatform(Platform platform) {
        this.platform = platform;
    }

    public List<User> getParticipationMembers() {
        return participationMembers;
    }

    public void setParticipationMembers(List<User> participationMembers) {
        this.participationMembers = participationMembers;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public String getLobbyName() {
        return lobbyName;
    }

    public void setLobbyName(String lobbyName) {
        this.lobbyName = lobbyName;
    }

    public String getLobbyDescription() {
        return lobbyDescription;
    }

    public void setLobbyDescription(String lobbyDescription) {
        this.lobbyDescription = lobbyDescription;
    }

    public LobbyStatus getLobbyStatus() {
        return lobbyStatus;
    }

    public void setLobbyStatus(LobbyStatus lobbyStatus) {
        this.lobbyStatus = lobbyStatus;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public Game getGame() {
        return game;
    }
}
