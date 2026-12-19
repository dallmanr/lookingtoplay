package com.dallman.lookingtoplay.repository;

import com.dallman.lookingtoplay.lobby.Lobby;
import com.dallman.lookingtoplay.lobby.LobbyStatus;
import com.dallman.lookingtoplay.participation.Participation;
import com.dallman.lookingtoplay.participation.ParticipationRole;
import com.dallman.lookingtoplay.user.User;

import java.util.List;
import java.util.Optional;

import jakarta.servlet.http.Part;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;

public interface ParticipationRepository extends JpaRepository<Participation, Integer> {

    @Query("Select p from Participation p where p.lobby.id = :lobbyId")
    List<Participation> findByLobbyId(@Param("lobbyId") int lobbyId);

    List<Participation> findByUser(User user);

    List<Participation> findAllByLobbyAndUser(Lobby lobby, User user);

    List<Participation> findAllByLobbyAndUserAndLobbyLobbyStatus(Lobby lobby, User user, LobbyStatus lobbyStatus);

    @Query("select distinct p.user from Participation p where p.lobby.id = :lobbyId and p.active")
    List<User> findUsersByLobbyId(@Param("lobbyId") int lobbyId);

    @Query("select p from Participation p where p.user.id = :userId and p.lobby.id = :lobbyId")
    Optional<Participation> getParticipationByLobbyIdAndUserId(@Param("userId") Integer userId, @Param("lobbyId") Integer lobbyId);

    @Query("select p.user from Participation p where p.id = :participationId")
    User getUserFromParticipationId(@Param("participationId") Integer participationId);

    @Query("select p.lobby from Participation p where p.id =: participationId")
    Optional<Lobby> getLobbyFromParticipationId(@Param("participationId") Integer participationId);

    @Query("select p.user from Participation p where p.lobby.id = :lobbyId and p.participationRole = :participationRole")
    List<User> findUsersByParticipationRoleForLobby(@Param("lobbyId") Integer lobbyId, @Param("participationRole") ParticipationRole participationRole);

    @Query("select p from Participation p where p.lobby.id = :lobbyId and p.active = :active")
    List<Participation> findAllByLobbyIdAndActiveStatus(@Param("lobbyId")int lobbyId, @Param("active") boolean active);
}
