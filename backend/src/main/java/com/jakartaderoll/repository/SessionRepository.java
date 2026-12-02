package com.jakartaderoll.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jakartaderoll.entity.Session;

public interface SessionRepository extends JpaRepository<Session, Long> {

    List<Session> findByCampaignIdOrderByDateAsc(Long campaignId);
}
