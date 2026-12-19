package com.dallman.lookingtoplay.participation;

import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/** Records a person's role and active period within a multiplayer session. */
@Entity
@Table(name="participations")
public class Participation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private int id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    @NotNull
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="lobby_id")
    @NotNull
    private Lobby lobby;

    @Enumerated(EnumType.STRING)
    @NotNull
    @Column(name="role")
    private ParticipationRole participationRole;

    @Column(name="active")
    private boolean active = true;

    @Column(name="joined_at")
    private Instant joinedAt = Instant.now();

    public Participation() {
    }

    public Participation(ParticipationRole participationRole) {
        this.participationRole = participationRole;
    }

    public Participation(User user, Lobby lobby, ParticipationRole participationRole) {
        this.user = user;
        this.lobby = lobby;
        this.participationRole = participationRole;
    }

    public Lobby getLobby() {
        return lobby;
    }

    public void setLobby(Lobby lobby) {
        this.lobby = lobby;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ParticipationRole getParticipationRole() {
        return participationRole;
    }

    public void setParticipationRole(ParticipationRole participationRole) {
        this.participationRole = participationRole;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(Instant joinedAt) {
        this.joinedAt = joinedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Participation{" +
                "id=" + id +
                ", participationRole=" + participationRole +
                ", active=" + active +
                ", joinedAt=" + joinedAt +
                '}';
    }
}
