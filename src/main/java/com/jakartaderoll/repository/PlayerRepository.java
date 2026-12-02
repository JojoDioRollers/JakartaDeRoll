package com.jakartaderoll.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jakartaderoll.entity.Player;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    Optional<Player> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // Recherche : pseudos qui contiennent le texte, sans tenir compte des majuscules
    List<Player> findByUsernameContainingIgnoreCaseOrderByUsernameAsc(String text);
}
