package com.dallman.lookingtoplay.repository;

import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


/** Defines persistence lookups for session discovery and active membership checks. */
public interface LobbyRepository extends JpaRepository<Lobby,Integer> {

    Lobby findByLobbyNameIgnoreCase(String lobbyName);

    Optional<Lobby> findByLobbyNameIgnoreCaseAndLobbyStatus(String lobbyName, LobbyStatus lobbyStatus);

    List<Lobby> findByGameNameIgnoreCaseAndLobbyStatus(String gameName, LobbyStatus lobbyStatus);

    List<Lobby>findByLobbyStatus(LobbyStatus lobbyStatus);

    @Query("select p.lobby from Participation p where p.id = :participationId")
    Lobby findByParticipationId(@Param("participationId")Integer participationId);

    /** Finds sessions of the requested state that still have an active membership for the given person. */
    @Query("select p.lobby from Participation p where p.lobby.lobbyStatus = :lobbyStatus and p.active and p.user.id = :userId")
    List<Lobby> findByLobbyStatusAndUserId(@Param("userId")int userId, @Param("lobbyStatus")LobbyStatus lobbyStatus);
}
