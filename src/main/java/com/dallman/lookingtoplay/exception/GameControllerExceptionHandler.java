package com.dallman.lookingtoplay.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/*
 * Handles errors from game controllers that render Thymeleaf views.
 */

@ControllerAdvice
public class GameControllerExceptionHandler {

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleExceptionGameNotFoundException(GameNotFoundException exc, Model model) {


        GameErrorResponse error = new GameErrorResponse();

        error.setHttpStatus(HttpStatus.NOT_FOUND.value());
        error.setMessage(exc.getMessage());
        error.setTimestamp(System.currentTimeMillis());

        model.addAttribute("errorResponse", error);
        return "error";
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleGameAlreadyExistsException(GameAlreadyExistsException exc, Model model) {
        GameErrorResponse error = new GameErrorResponse();

        error.setHttpStatus(HttpStatus.NOT_FOUND.value());
        error.setMessage(exc.getMessage());
        error.setTimestamp(System.currentTimeMillis());

        model.addAttribute("errorResponse", error);
        return "error";
    }
}
