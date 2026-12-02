package com.jakartaderoll.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.jakartaderoll.entity.Player;
import com.jakartaderoll.service.PlayerService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final PlayerService playerService;

    public AuthController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String email,
                           @RequestParam String password,
                           Model model) {
        String error = playerService.register(username, email, password);
        if (error != null) {
            // On réaffiche le formulaire avec le message et les valeurs déjà saisies
            model.addAttribute("error", error);
            model.addAttribute("username", username);
            model.addAttribute("email", email);
            return "register";
        }
        return "redirect:/login?registered";
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        Player player = playerService.login(username, password);
        if (player == null) {
            model.addAttribute("error", "Pseudo ou mot de passe incorrect.");
            model.addAttribute("username", username);
            return "login";
        }
        session.setAttribute("playerId", player.getId());
        session.setAttribute("username", player.getUsername());
        return "redirect:/dashboard";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
