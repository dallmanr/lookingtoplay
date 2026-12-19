package com.dallman.lookingtoplay.participation;

/** Distinguishes the session organizer from people who join afterward. */
public enum ParticipationRole {
    /** Created and manages the session. */
    OWNER,
    /** Joins a session hosted by someone else. */
    MEMBER,
}
