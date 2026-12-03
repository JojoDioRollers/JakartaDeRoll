package com.jakartaderoll.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jakartaderoll.entity.Campaign;
import com.jakartaderoll.entity.EventGame;
import com.jakartaderoll.entity.Player;
import com.jakartaderoll.entity.Session;
import com.jakartaderoll.repository.EventGameRepository;
import com.jakartaderoll.repository.PlayerRepository;
import com.jakartaderoll.repository.SessionRepository;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final EventGameRepository eventGameRepository;
    private final PlayerRepository playerRepository;
    private final CampaignService campaignService;

    public SessionService(SessionRepository sessionRepository,
                          EventGameRepository eventGameRepository,
                          PlayerRepository playerRepository,
                          CampaignService campaignService) {
        this.sessionRepository = sessionRepository;
        this.eventGameRepository = eventGameRepository;
        this.playerRepository = playerRepository;
        this.campaignService = campaignService;
    }

    public List<Session> findByCampaign(Long campaignId, Long playerId) {
        campaignService.getForMember(campaignId, playerId);
        return sessionRepository.findByCampaignIdOrderByDateAsc(campaignId);
    }

    public Session findById(Long sessionId, Long playerId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        campaignService.checkMember(session.getCampaign(), playerId);
        return session;
    }

    @Transactional
    public Session create(Long campaignId, Long playerId, Session data) {
        Campaign campaign = campaignService.getForGameMaster(campaignId, playerId);
        Session session = new Session();
        session.setDate(data.getDate());
        session.setDescription(data.getDescription());
        session.setCampaign(campaign);
        return sessionRepository.save(session);
    }

    @Transactional
    public Session update(Long sessionId, Long playerId, Session data) {
        Session session = getForGameMaster(sessionId, playerId);
        session.setDate(data.getDate());
        session.setDescription(data.getDescription());
        return sessionRepository.save(session);
    }

    @Transactional
    public void delete(Long sessionId, Long playerId) {
        Session session = getForGameMaster(sessionId, playerId);

        // Les événements de cette session restent dans l'historique, mais sans cette session.
        for (EventGame eventGame : eventGameRepository.findBySessionsId(sessionId)) {
            eventGame.getSessions().remove(session);
            eventGameRepository.save(eventGame);
        }
        sessionRepository.delete(session);
    }

    // R8 : seuls les membres de la campagne peuvent être notés présents.
    // Le Game Master est présent d'office : on ne le stocke pas.
    @Transactional
    public Session addPlayer(Long sessionId, Long playerId, Long memberId) {
        Session session = getForGameMaster(sessionId, playerId);
        Player member = findPlayer(memberId);
        Campaign campaign = session.getCampaign();

        if (!campaignService.isMember(campaign, member)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (!campaignService.isGameMaster(campaign, member)) {
            session.addPlayer(member);
        }
        return sessionRepository.save(session);
    }

    @Transactional
    public void removePlayer(Long sessionId, Long playerId, Long memberId) {
        Session session = getForGameMaster(sessionId, playerId);
        session.getPlayers().removeIf(p -> p.getId().equals(memberId));
        sessionRepository.save(session);
    }

    // R3 : seul le Game Master de la campagne gère ses sessions.
    public Session getForGameMaster(Long sessionId, Long playerId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        campaignService.checkGameMaster(session.getCampaign(), playerId);
        return session;
    }

    private Player findPlayer(Long playerId) {
        return playerRepository.findById(playerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
