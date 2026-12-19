package com.dallman.lookingtoplay.exception;

/** Signals that a person already has an active session membership and cannot join or host another. */
public class ExistingLobbyException extends RuntimeException {
    public ExistingLobbyException(String message) {
        super(message);
    }
}
