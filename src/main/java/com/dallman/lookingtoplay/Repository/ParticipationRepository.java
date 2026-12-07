package com.dallman.lookingtoplay.repository;

import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.user.User;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipationRepository extends JpaRepository<Participation, Integer> {

    List<Participation> findByLobby(Lobby lobby);

    List<Participation> findByUser(User user);

    List<Participation> findAllByLobbyAndUser(Lobby lobby, User user);

    List<Participation> findAllByLobbyAndUserAndLobbyLobbyStatus(Lobby lobby, User user, LobbyStatus lobbyStatus);
}
