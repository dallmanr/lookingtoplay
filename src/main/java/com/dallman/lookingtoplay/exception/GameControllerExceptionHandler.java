package com.dallman.lookingtoplay.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Converts catalogue-related failures into status codes and details for the shared error view. */
@ControllerAdvice
public class GameControllerExceptionHandler {

    /** Presents a missing-record failure as a not-found response. */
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

    /** Presents a duplicate-import failure as a conflict response. */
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
