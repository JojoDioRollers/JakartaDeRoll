package com.jakartaderoll.controller.api;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.jakartaderoll.entity.Player;
import com.jakartaderoll.service.PlayerService;

import jakarta.servlet.http.HttpSession;

// Connexion en JSON pour utiliser l'API. Même session que les pages Thymeleaf.
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final PlayerService playerService;

    public AuthApiController(PlayerService playerService) {
        this.playerService = playerService;
    }

    // Corps attendu : { "username": "sorcero", "password": "1234" }
    @PostMapping("/login")
    public Player login(@RequestBody Map<String, String> credentials, HttpSession session) {
        Player player = playerService.login(credentials.get("username"), credentials.get("password"));
        if (player == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        session.setAttribute("playerId", player.getId());
        session.setAttribute("username", player.getUsername());
        return player;
    }

    @PostMapping("/logout")
    public void logout(HttpSession session) {
        session.invalidate();
    }

}
