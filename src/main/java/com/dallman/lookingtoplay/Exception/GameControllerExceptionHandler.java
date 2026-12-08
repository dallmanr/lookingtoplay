package com.dallman.lookingtoplay.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/*
* Controller Advice because it's for managing our GameController which returns thymeleaf views and is NOT a RestController.
* We can add errors to our model and then check against the errors in tests instead of checking http statuses which would
* usually be set when errors occur on REST APIs.
* */

@ControllerAdvice
public class GameControllerExceptionHandler {

    @ExceptionHandler
    public String handleExceptionGameNotFoundException(GameNotFoundException exc, Model model) {


        GameErrorResponse error = new GameErrorResponse();

        error.setHttpStatus(HttpStatus.NOT_FOUND.value());
        error.setMessage(exc.getMessage());
        error.setTimestamp(System.currentTimeMillis());

        model.addAttribute("errorResponse", error);
        return "error";
    }

    @ExceptionHandler
    public String handleGameAlreadyExistsException(GameAlreadyExistsException exc, Model model) {
        model.addAttribute("error", exc.getMessage());

        return "/games/addnewgame";
    }
}
