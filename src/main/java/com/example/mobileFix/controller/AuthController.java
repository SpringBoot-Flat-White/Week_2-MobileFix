package com.example.mobileFix.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller for authentication views (login and dashboard).
 */
@Controller
public class AuthController {

    /**
     * Display the login page
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * Display the dashboard page (requires authentication)
     */
    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    /**
     * Redirect root path to dashboard
     */
    @GetMapping("/")
    public String index() {
        return "redirect:/dashboard";
    }
}
