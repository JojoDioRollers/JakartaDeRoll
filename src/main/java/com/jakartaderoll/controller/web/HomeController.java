package com.jakartaderoll.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(HttpSession session) {

        if (session.getAttribute("playerId") != null) {
            return "redirect:/dashboard";
        }

        return "index";
    }
}