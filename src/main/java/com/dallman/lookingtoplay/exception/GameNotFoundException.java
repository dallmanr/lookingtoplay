package com.dallman.lookingtoplay.exception;

/** Signals that a requested catalogue entry is unavailable locally. */
public class GameNotFoundException extends RuntimeException{
    public GameNotFoundException(String message) {
        super(message);
    }
}
