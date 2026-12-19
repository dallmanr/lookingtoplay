package com.dallman.lookingtoplay.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Provides the sign-in and denied-access pages used by the browser security flow. */
@Controller
public class LoginController {

    /** Selects the view through which visitors submit their credentials. */
    @GetMapping("/showMyLoginPage")
    public String showMyLoginPage() {

        return "login";
    }

    // add request mapping for /access-denied

    /** Selects the page shown when an authenticated visitor lacks required permissions. */
    @GetMapping("/access-denied")
    public String showAccessDenied() {

        return "access-denied";
    }

}
