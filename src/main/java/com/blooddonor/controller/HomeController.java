package com.blooddonor.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Handles public pages that anyone can visit without logging in.
 */
@Controller
public class HomeController {
    // Shows the homepage (index.html) when visiting the root URL "/"
    @GetMapping("/") public String home() { return "index"; }

    // Shows the login page (login.html)
    @GetMapping("/login") public String login() { return "login"; }
}
