package com.dallman.lookingtoplay.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Maps session workflow failures to appropriate HTTP status codes and error-view data. */
@ControllerAdvice
public class LobbyControllerExceptionHandler {

    /** Reports an attempted second active membership as a conflict. */
    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleExceptionExistingLobbyException(ExistingLobbyException e, Model model) {
        LobbyErrorResponse error = new LobbyErrorResponse();
        error.setHttpStatus(HttpStatus.CONFLICT.value());
        error.setMessage(e.getMessage());
        error.setTimestamp(System.currentTimeMillis());

        model.addAttribute("errorResponse", error);
        return "error";
    }

    /** Reports an unknown session identifier as a not-found response. */
    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleLobbyNotFoundException(LobbyNotFoundException e, Model model) {
        LobbyErrorResponse error = new LobbyErrorResponse();
        error.setHttpStatus(HttpStatus.NOT_FOUND.value());
        error.setMessage(e.getMessage());
        error.setTimestamp(System.currentTimeMillis());

        model.addAttribute("errorResponse", error);
        return "error";
    }

    /** Reports a session that cannot accept participation as a conflict. */
    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleLobbyClosedException(LobbyClosedException e, Model model) {
        LobbyErrorResponse error = new LobbyErrorResponse();
        error.setHttpStatus(HttpStatus.CONFLICT.value());
        error.setMessage(e.getMessage());
        error.setTimestamp(System.currentTimeMillis());

        model.addAttribute("errorResponse", error);
        return "error";
    }

}
