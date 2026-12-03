package com.jakartaderoll.service;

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

    public EventGameService(
            EventGameRepository eventGameRepository,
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
        return eventGameRepository.findByCampaignIdOrderByIdDesc(campaignId);
    }

    // Recherche dans l'historique par nom d'événement.
    // Texte vide = tout l'historique.
    public List<EventGame> search(Long campaignId, Long playerId, String text) {
        if (text == null || text.isBlank()) {
            return getHistory(campaignId, playerId);
        }

        campaignService.getForMember(campaignId, playerId);

        return eventGameRepository
                .findByCampaignIdAndNameContainingIgnoreCaseOrderByIdDesc(
                        campaignId, text.trim());
    }

    public EventGame findById(Long eventGameId, Long playerId) {
        EventGame eventGame = findEventGame(eventGameId);

        campaignService.checkMember(eventGame.getCampaign(), playerId);

        return eventGame;
    }

    // Ancienne signature conservée pour compatibilité.
    @Transactional
    public EventGame create(Long campaignId, Long playerId,
            EventGame data, List<Long> sessionIds) {

        return create(campaignId, playerId, data, sessionIds, null);
    }

    // Création avec association des sessions et des personnages.
    @Transactional
    public EventGame create(Long campaignId, Long playerId,
            EventGame data, List<Long> sessionIds,
            List<Long> characterIds) {

        Campaign campaign = campaignService.getForGameMaster(campaignId, playerId);

        EventGame eventGame = new EventGame(data.getName(), campaign);

        eventGame.setDescription(data.getDescription());

        setSessions(eventGame, sessionIds);
        setCharacters(eventGame, characterIds);

        return eventGameRepository.save(eventGame);
    }

    // Ancienne signature : conserve les personnages déjà associés.
    @Transactional
    public EventGame update(Long eventGameId, Long playerId,
            EventGame data, List<Long> sessionIds) {

        EventGame eventGame = getForGameMaster(eventGameId, playerId);

        eventGame.setName(data.getName());
        eventGame.setDescription(data.getDescription());

        setSessions(eventGame, sessionIds);

        return eventGameRepository.save(eventGame);
    }

    // Modification avec mise à jour des sessions et des personnages.
    @Transactional
    public EventGame update(Long eventGameId, Long playerId,
            EventGame data, List<Long> sessionIds,
            List<Long> characterIds) {

        EventGame eventGame = getForGameMaster(eventGameId, playerId);

        eventGame.setName(data.getName());
        eventGame.setDescription(data.getDescription());

        setSessions(eventGame, sessionIds);
        setCharacters(eventGame, characterIds);

        return eventGameRepository.save(eventGame);
    }

    @Transactional
    public void delete(Long eventGameId, Long playerId) {
        EventGame eventGame = getForGameMaster(eventGameId, playerId);

        eventGameRepository.delete(eventGame);
    }

    // R9 : le personnage doit appartenir à la même campagne.
    @Transactional
    public void addCharacterGame(Long eventGameId, Long playerId,
            Long characterGameId) {

        EventGame eventGame = getForGameMaster(eventGameId, playerId);

        CharacterGame characterGame = findCharacterOfCampaign(
                characterGameId, eventGame.getCampaign());

        eventGame.addChars(characterGame);

        eventGameRepository.save(eventGame);
    }

    @Transactional
    public void removeCharacterGame(Long eventGameId, Long playerId,
            Long characterGameId) {

        EventGame eventGame = getForGameMaster(eventGameId, playerId);

        CharacterGame characterGame = findCharacterOfCampaign(
                characterGameId, eventGame.getCampaign());

        eventGame.getCharacters().remove(characterGame);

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

    // Remplace les sessions de l'événement (relation N-N).
    // Liste vide ou absente = aucune session.
    private void setSessions(EventGame eventGame, List<Long> sessionIds) {
        eventGame.getSessions().clear();

        if (sessionIds != null) {
            for (Long sessionId : sessionIds) {
                eventGame.addSession(
                        findSessionOfCampaign(
                                sessionId, eventGame.getCampaign()));
            }
        }
    }

    // Remplace les personnages associés à l'événement.
    // Liste vide ou absente = aucun personnage.
    private void setCharacters(EventGame eventGame,
            List<Long> characterIds) {

        eventGame.getCharacters().clear();

        if (characterIds != null) {
            for (Long characterId : characterIds) {

                CharacterGame characterGame = findCharacterOfCampaign(
                        characterId, eventGame.getCampaign());

                eventGame.addChars(characterGame);
            }
        }
    }

    // R9 : la session doit appartenir à la même campagne.
    private Session findSessionOfCampaign(Long sessionId, Campaign campaign) {

        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (!session.getCampaign().getId().equals(campaign.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        return session;
    }

    // R9 : le personnage doit appartenir à la même campagne.
    private CharacterGame findCharacterOfCampaign(
            Long characterId, Campaign campaign) {

        CharacterGame characterGame = characterGameRepository
                .findById(characterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (!characterGame.getCampaign().getId().equals(campaign.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        return characterGame;
    }
}