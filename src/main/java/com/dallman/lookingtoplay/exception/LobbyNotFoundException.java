package com.dallman.lookingtoplay.exception;

/** Signals that a requested multiplayer session is unavailable locally. */
public class LobbyNotFoundException extends RuntimeException {
    public LobbyNotFoundException(String message) {
        super(message);
    }
}
