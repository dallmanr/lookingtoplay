package com.dallman.lookingtoplay.lobby;

import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.game.Platform;
import com.dallman.lookingtoplay.participation.Participation;
import jakarta.persistence.*;

import java.util.*;

/** Represents a multiplayer session, including its selected title, capacity, state, and participants. */
@Entity
@Table(name="lobbies")
public class Lobby {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name="name", nullable = false, unique = true)
    private String name;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "lobby")
    private List<Participation> participations = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id")
    private Game game;

    @Column(name="max_players", nullable = false)
    private int maxPlayers;

    /*
    * Only valid statuses are: OPEN, CLOSED, IN_PROGRESS
    * */
    @Enumerated(EnumType.STRING)
    @Column(name="status", nullable=false)
    private LobbyStatus lobbyStatus;

    @Column(name="lobby_info")
    private String lobbyInfo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="platform_id")
    private Platform platform;

    public Lobby() {
        this.lobbyStatus = LobbyStatus.OPEN;
    }

    public Lobby(Game game) {
        this.game = game;
        this.lobbyStatus = LobbyStatus.OPEN;
    }

    public Lobby(String name, String lobbyInfo, Game game) {
        this.name = name;
        this.lobbyInfo = lobbyInfo;
        this.game = game;
        this.lobbyStatus = LobbyStatus.OPEN;
    }


    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public LobbyStatus getLobbyStatus() {
        return lobbyStatus;
    }

    public void setLobbyStatus(LobbyStatus lobbyStatus) {
        this.lobbyStatus = lobbyStatus;
    }

    public String getLobbyInfo() {
        return lobbyInfo;
    }

    public void setLobbyInfo(String lobbyInfo) {
        this.lobbyInfo = lobbyInfo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLobbyName() {
        return name;
    }

    public void setLobbyName(String name) {
        this.name = name;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public List<Participation> getParticipations() {
        return this.participations;
    }

    public void setParticipations(List<Participation> participations) {
        this.participations = participations;
    }

    public Platform getPlatform() {
        return platform;
    }

    public void setPlatform(Platform platform) {
        this.platform = platform;
    }

    /** Attaches a membership record and synchronizes its owning reference. */
    public void addParticipation(Participation participation) {
        if (!this.participations.contains(participation)) {
            this.participations.add(participation);
            participation.setLobby(this);
        } else {
            throw new IllegalArgumentException("You are already a part of this lobby");
        }
    }

    /** Detaches a membership record and clears its owning reference when present. */
    public void removeParticipation(Participation participation) {
        if (this.participations.contains(participation)) {
            this.participations.remove(participation);
            participation.setLobby(null);
        }
    }

    /** Finds the membership with the requested local key, returning {@code null} when absent. */
    public Participation findParticipationById(int id) {
        return this.participations.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Lobby{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", lobbyInfo='" + lobbyInfo + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Lobby lobby = (Lobby) o;
        return id == lobby.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
