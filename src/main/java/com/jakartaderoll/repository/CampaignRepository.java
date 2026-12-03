package com.jakartaderoll.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jakartaderoll.entity.Campaign;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    // Campagnes dirigées par ce joueur
    List<Campaign> findByGamemasterId(Long playerId);

    // Campagnes où ce joueur est inscrit
    List<Campaign> findByPlayersId(Long playerId);
}
