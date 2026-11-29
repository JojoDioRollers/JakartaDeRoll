package com.jakartaderoll.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jakartaderoll.entity.EventGame;

public interface EventGameRepository extends JpaRepository<EventGame, Long> {

    // Historique d'une campagne : du plus récent au plus ancien (R11)
    List<EventGame> findByCampaignIdOrderByCreatedAtDesc(Long campaignId);

    // Recherche dans l'historique par nom d'événement
    List<EventGame> findByCampaignIdAndNameContainingIgnoreCaseOrderByCreatedAtDesc(Long campaignId, String text);

    // Événements où apparaît ce personnage
    List<EventGame> findByCharacterGamesId(Long characterGameId);

    // Événements rattachés à cette session
    List<EventGame> findBySessionId(Long sessionId);
}
