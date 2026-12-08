package com.dallman.lookingtoplay.lobby;

import com.dallman.lookingtoplay.game.Game;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.user.User;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name="lobbies")
public class Lobby {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name="name", nullable = false, unique = true)
    private String name;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "lobby", orphanRemoval = true)
    private List<Participation> participations;

    /*
    * There can be many lobbies to one game as other users can create their own instances
    * A lobby is only ever for one game.
    * Use LAZY load because we don't want to retrieve all historical lobbies
    * Do not cascade DELETE because deleting a lobby should not delete the game
    * */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="game_id")
    private Game game;

    /*
    * Only valid statuses are: OPEN, CLOSED, IN_PROGRESS
    * */
    @Enumerated(EnumType.STRING)
    @Column(name="status", nullable=false)
    private LobbyStatus lobbyStatus;

    @Column(name="lobby_info")
    private String lobbyInfo;

    public Lobby() {
    }

    public Lobby(Game game) {
        this.game = game;
        this.lobbyStatus = LobbyStatus.OPEN;
        this.participations = new ArrayList<>();
    }

    public Lobby(String name, String lobbyInfo, Game game) {
        this.name = name;
        this.lobbyInfo = lobbyInfo;
        this.game = game;
        this.lobbyStatus = LobbyStatus.OPEN;
        this.participations = new ArrayList<>();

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

    public List<Participation> getParticipations() {
        if (this.participations == null) {
            this.participations = new ArrayList<>();
        }
        return participations;
    }

    public void addParticipation(Participation participation) {
        if (this.participations == null) {
            this.participations = new ArrayList<>();
        }
        if (!this.participations.contains(participation)) {
            this.participations.add(participation);
            participation.setLobby(this);
        } else {
            throw new IllegalArgumentException("You are already a part of this lobby");
        }
    }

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
}
