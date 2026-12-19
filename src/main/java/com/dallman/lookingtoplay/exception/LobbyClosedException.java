package com.dallman.lookingtoplay.exception;

/** Signals that a session cannot accept another participant because of its state or capacity. */
public class LobbyClosedException extends RuntimeException {
    public LobbyClosedException(String message) {
        super(message);
    }
}
