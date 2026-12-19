package com.dallman.lookingtoplay.repository;

import com.dallman.lookingtoplay.game.Platform;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Defines data lookups for supported systems and their catalogue associations. */
public interface PlatformRepository extends JpaRepository<Platform, Integer> {

    Optional<Platform> findByIgdbPlatformId(Integer id);

    Optional<List<Platform>> findByGamesId(Integer id);

    Optional<Platform> findByNameIgnoreCase(String name);

    /** Checks whether a stored title is already linked to a given device. */
    @Query("""
        select case when count(p) > 0 then true else false end
        from Platform p
        join p.games g
        where p.id = :platformId
          and g.id = :gameId
    """)
    boolean existsGameOnPlatform(
            @Param("platformId") Integer platformId,
            @Param("gameId") Integer gameId
    );

    /** Loads one device together with its associated titles for operations that need both sides. */
    @Query("""
        select distinct p
        from Platform p
        left join fetch p.games
        where p.id = :platformId
    """)
    Optional<Platform> findByIdWithGames(@Param("platformId") Integer platformId);

    Optional<Platform> findByNameContainingIgnoreCase(String name);

    /** Finds every device currently associated with the requested catalogue entry. */
    @Query("""
    select distinct p
    from Platform p
    join p.games g
    where g.id = :gameId
    """)
    List<Platform> getGamePlatforms(@Param("gameId") Integer gameId);
}
