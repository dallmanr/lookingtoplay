package com.dallman.lookingtoplay.lobby;

/** Describes whether a session can accept members, is underway, or has finished accepting activity. */
public enum LobbyStatus {
    /** Available for new participants. */
    OPEN,
    /** Currently being played. */
    IN_PROGRESS,
    /** No longer available for participation. */
    CLOSED
}
