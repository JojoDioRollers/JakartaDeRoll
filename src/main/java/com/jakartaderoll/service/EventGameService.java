package com.jakartaderoll.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jakartaderoll.entity.Campaign;
import com.jakartaderoll.entity.CharacterGame;
import com.jakartaderoll.entity.EventGame;
import com.jakartaderoll.entity.Session;
import com.jakartaderoll.repository.CharacterGameRepository;
import com.jakartaderoll.repository.EventGameRepository;
import com.jakartaderoll.repository.SessionRepository;

@Service
public class EventGameService {

    private final EventGameRepository eventGameRepository;
    private final SessionRepository sessionRepository;
    private final CharacterGameRepository characterGameRepository;
    private final CampaignService campaignService;

    public EventGameService(EventGameRepository eventGameRepository,
                        SessionRepository sessionRepository,
                        CharacterGameRepository characterGameRepository,
                        CampaignService campaignService) {
        this.eventGameRepository = eventGameRepository;
        this.sessionRepository = sessionRepository;
        this.characterGameRepository = characterGameRepository;
        this.campaignService = campaignService;
    }

    // R11 : historique = événements du plus récent au plus ancien.
    public List<EventGame> getHistory(Long campaignId, Long playerId) {
        campaignService.getForMember(campaignId, playerId);
        return eventGameRepository.findByCampaignIdOrderByCreatedAtDesc(campaignId);
    }

    // Recherche dans l'historique par nom d'événement. Texte vide = tout l'historique.
    public List<EventGame> search(Long campaignId, Long playerId, String text) {
        if (text == null || text.isBlank()) {
            return getHistory(campaignId, playerId);
        }
        campaignService.getForMember(campaignId, playerId);
        return eventGameRepository.findByCampaignIdAndNameContainingIgnoreCaseOrderByCreatedAtDesc(campaignId, text.trim());
    }

    public EventGame findById(Long eventGameId, Long playerId) {
        EventGame eventGame = findEventGame(eventGameId);
        campaignService.checkMember(eventGame.getCampaign(), playerId);
        return eventGame;
    }

    @Transactional
    public EventGame create(Long campaignId, Long playerId, EventGame data, Long sessionId) {
        Campaign campaign = campaignService.getForGameMaster(campaignId, playerId);
        Session session = findSessionOfCampaign(sessionId, campaign);

        EventGame eventGame = new EventGame(data.getName(), data.getDescription(), campaign, session);
        eventGame.setCreatedAt(LocalDateTime.now()); // R11
        return eventGameRepository.save(eventGame);
    }

    @Transactional
    public EventGame update(Long eventGameId, Long playerId, EventGame data, Long sessionId) {
        EventGame eventGame = getForGameMaster(eventGameId, playerId);
        eventGame.setName(data.getName());
        eventGame.setDescription(data.getDescription());
        eventGame.setSession(findSessionOfCampaign(sessionId, eventGame.getCampaign()));
        return eventGameRepository.save(eventGame);
    }

    @Transactional
    public void delete(Long eventGameId, Long playerId) {
        EventGame eventGame = getForGameMaster(eventGameId, playerId);
        eventGameRepository.delete(eventGame);
    }

    // R9 : le personnage doit appartenir à la même campagne que l'événement.
    @Transactional
    public void addCharacterGame(Long eventGameId, Long playerId, Long characterGameId) {
        EventGame eventGame = getForGameMaster(eventGameId, playerId);
        CharacterGame characterGame = characterGameRepository.findById(characterGameId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!characterGame.getCampaign().getId().equals(eventGame.getCampaign().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        eventGame.addCharacterGame(characterGame);
        eventGameRepository.save(eventGame);
    }

    @Transactional
    public void removeCharacterGame(Long eventGameId, Long playerId, Long characterGameId) {
        EventGame eventGame = getForGameMaster(eventGameId, playerId);
        CharacterGame characterGame = characterGameRepository.findById(characterGameId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        eventGame.removeCharacterGame(characterGame);
        eventGameRepository.save(eventGame);
    }

    private EventGame findEventGame(Long eventGameId) {
        return eventGameRepository.findById(eventGameId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    // R3 : seul le Game Master de la campagne gère ses événements.
    public EventGame getForGameMaster(Long eventGameId, Long playerId) {
        EventGame eventGame = findEventGame(eventGameId);
        campaignService.checkGameMaster(eventGame.getCampaign(), playerId);
        return eventGame;
    }

    // R9 : la session doit appartenir à la même campagne. Renvoie null si aucune session n'est demandée.
    private Session findSessionOfCampaign(Long sessionId, Campaign campaign) {
        if (sessionId == null) {
            return null;
        }
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!session.getCampaign().getId().equals(campaign.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return session;
    }
}
