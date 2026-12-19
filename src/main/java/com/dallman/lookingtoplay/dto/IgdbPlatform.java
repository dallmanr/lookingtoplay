package com.dallman.lookingtoplay.dto;


/** Holds the identifying details returned for one supported device in provider responses. */
public record IgdbPlatform(
        Integer id,
        String abbreviation,
        String name
) {}
