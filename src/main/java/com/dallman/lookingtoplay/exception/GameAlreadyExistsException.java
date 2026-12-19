package com.dallman.lookingtoplay.exception;

/** Signals an attempt to import a catalogue entry whose provider identifier is already stored. */
public class GameAlreadyExistsException extends RuntimeException{
    public GameAlreadyExistsException(String message) {
        super(message);
    }
}
