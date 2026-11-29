package com.jakartaderoll.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jakartaderoll.entity.CharacterGame;

public interface CharacterGameRepository extends JpaRepository<CharacterGame, Long> {

    List<CharacterGame> findByCampaignId(Long campaignId);
}
