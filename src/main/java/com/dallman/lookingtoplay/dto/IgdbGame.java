package com.dallman.lookingtoplay.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Carries the provider fields needed to present a candidate and import it into the local catalogue. */
public record IgdbGame(
        int id,
        String name,
        String summary,
        @JsonProperty("first_release_date")
        Long firstReleaseDate,
        @JsonProperty("total_rating")
        Double totalRating,
        Integer cover,
        @JsonProperty("game_status")
        Integer gameStatus,
        String url,
        @JsonProperty("game_type")
        Integer gameType,
        List<Integer> platforms
) { }

