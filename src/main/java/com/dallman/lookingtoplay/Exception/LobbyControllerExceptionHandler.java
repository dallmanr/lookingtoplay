package com.dallman.lookingtoplay.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class LobbyControllerExceptionHandler {

    @ExceptionHandler
    public String handleExceptionExistingLobbyException(ExistingLobbyException e, Model model) {
        LobbyErrorResponse error = new LobbyErrorResponse();
        error.setHttpStatus(HttpStatus.CONFLICT.value());
        error.setMessage(e.getMessage());
        error.setTimestamp(System.currentTimeMillis());

        model.addAttribute("errorResponse", error);
        return "error";
    }

    @ExceptionHandler
    public String handleLobbyNotFoundException(LobbyNotFoundException e, Model model) {
        LobbyErrorResponse error = new LobbyErrorResponse();
        error.setHttpStatus(HttpStatus.NOT_FOUND.value());
        error.setMessage(e.getMessage());
        error.setTimestamp(System.currentTimeMillis());

        model.addAttribute("errorResponse", error);
        return "error";
    }

    @ExceptionHandler
    public String handleLobbyClosedException(LobbyClosedException e, Model model) {
        LobbyErrorResponse error = new LobbyErrorResponse();
        error.setHttpStatus(HttpStatus.NOT_FOUND.value());
        error.setMessage(e.getMessage());
        error.setTimestamp(System.currentTimeMillis());

        model.addAttribute("errorResponse", error);
        return "error";
    }
}
