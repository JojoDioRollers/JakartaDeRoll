package com.jakartaderoll.service;

import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.jakartaderoll.entity.Player;
import com.jakartaderoll.repository.PlayerRepository;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    // Inscrit un joueur (R1 : pseudo et email uniques).
    // Renvoie un message d'erreur à afficher, ou null si tout s'est bien passé.
    public String register(String username, String email, String password) {
        username = username.trim();
        email = email.trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            return "Tous les champs sont obligatoires.";
        }
        // BCrypt n'accepte pas plus de 72 octets
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            return "Le mot de passe est trop long (72 caractères maximum).";
        }
        if (playerRepository.existsByName(username)) {
            return "Ce pseudo est déjà pris.";
        }
        if (playerRepository.existsByEmail(email)) {
            return "Cet email est déjà utilisé.";
        }

        Player player = new Player();
        player.setName(username);
        player.setEmail(email);
        player.setPassword(passwordEncoder.encode(password));
        playerRepository.save(player);
        return null;
    }

    // Renvoie le joueur si le pseudo et le mot de passe sont corrects, sinon null.
    public Player login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        Player player = playerRepository.findByName(username.trim()).orElse(null);
        if (player == null || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            return null;
        }
        if (!passwordEncoder.matches(password, player.getPassword())) {
            return null;
        }
        return player;
    }

    public Player findById(Long playerId) {
        return playerRepository.findById(playerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
