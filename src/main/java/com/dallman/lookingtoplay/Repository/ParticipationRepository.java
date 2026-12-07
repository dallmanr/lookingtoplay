package com.dallman.lookingtoplay.repository;

import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.user.User;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ParticipationRepository extends JpaRepository<Participation, Integer> {

    List<Participation> findByLobby(Lobby lobby);

    List<Participation> findByUser(User user);

    List<Participation> findAllByLobbyAndUser(Lobby lobby, User user);

    List<Participation> findAllByLobbyAndUserAndLobbyLobbyStatus(Lobby lobby, User user, LobbyStatus lobbyStatus);

    @Query("select distinct p.user from Participation p where p.lobby.id = :lobbyId and p.active")
    List<User> findUsersByLobbyId(@Param("lobbyId") int lobbyId);
}
