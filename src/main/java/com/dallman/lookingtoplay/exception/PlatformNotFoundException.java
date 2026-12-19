package com.dallman.lookingtoplay.exception;

/** Signals that a chosen system is not supported by the selected catalogue entry. */
public class PlatformNotFoundException extends RuntimeException {
    public PlatformNotFoundException(String message) {
        super(message);
    }
}
