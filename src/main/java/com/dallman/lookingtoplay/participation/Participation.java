package com.dallman.lookingtoplay.participation;

import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.user.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class Participation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    private Lobby lobby;

    private ParticipationRole participationRole;

    private boolean active = true;

    private Instant joinedAt = Instant.now();

}
