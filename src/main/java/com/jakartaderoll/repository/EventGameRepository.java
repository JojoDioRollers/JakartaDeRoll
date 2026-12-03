package com.jakartaderoll.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jakartaderoll.entity.EventGame;

public interface EventGameRepository extends JpaRepository<EventGame, Long> {

    // Historique d'une campagne : du plus récent au plus ancien (R11), l'id suit l'ordre de création
    List<EventGame> findByCampaignIdOrderByIdDesc(Long campaignId);

    // Recherche dans l'historique par nom d'événement
    List<EventGame> findByCampaignIdAndNameContainingIgnoreCaseOrderByIdDesc(Long campaignId, String text);

    // Événements où apparaît ce personnage
    List<EventGame> findByCharactersId(Long characterGameId);

    // Événements rattachés à cette session
    List<EventGame> findBySessionsId(Long sessionId);
}
