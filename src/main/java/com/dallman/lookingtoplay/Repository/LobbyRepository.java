package com.dallman.lookingtoplay.repository;

import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


/*
* findBy... Spring will automatically determine what to find by so long as the method signature is findBy... This is a derived query
* Appending additional information to the query can be achieved with the use of And...
* */
public interface LobbyRepository extends JpaRepository<Lobby,Integer> {

    Lobby findByLobbyNameIgnoreCase(String lobbyName);

    Optional<Lobby> findByLobbyNameIgnoreCaseAndLobbyStatus(String lobbyName, LobbyStatus lobbyStatus);

    List<Lobby> findByGameNameIgnoreCaseAndLobbyStatus(String gameName, LobbyStatus lobbyStatus);

    List<Lobby>findByLobbyStatus(LobbyStatus lobbyStatus);

    Lobby findByParticipationsId(Integer participationId);

}
