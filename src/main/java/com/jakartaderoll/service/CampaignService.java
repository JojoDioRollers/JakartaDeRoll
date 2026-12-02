package com.jakartaderoll.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jakartaderoll.entity.Campaign;
import com.jakartaderoll.entity.Player;
import com.jakartaderoll.repository.CampaignRepository;
import com.jakartaderoll.repository.CharacterGameRepository;
import com.jakartaderoll.repository.EventGameRepository;
import com.jakartaderoll.repository.PlayerRepository;
import com.jakartaderoll.repository.SessionRepository;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final PlayerRepository playerRepository;
    private final SessionRepository sessionRepository;
    private final EventGameRepository eventGameRepository;
    private final CharacterGameRepository characterGameRepository;

    public CampaignService(CampaignRepository campaignRepository,
                           PlayerRepository playerRepository,
                           SessionRepository sessionRepository,
                           EventGameRepository eventGameRepository,
                           CharacterGameRepository characterGameRepository) {
        this.campaignRepository = campaignRepository;
        this.playerRepository = playerRepository;
        this.sessionRepository = sessionRepository;
        this.eventGameRepository = eventGameRepository;
        this.characterGameRepository = characterGameRepository;
    }

    // ---------- Vérification des droits (aussi utilisées par les autres services) ----------

    public Campaign findById(Long campaignId) {
        return campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    // R4 : il faut être membre ou Game Master de la campagne, sinon 403.
    public void checkMember(Campaign campaign, Long playerId) {
        if (!campaign.isMember(findPlayer(playerId))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    // R3 : seul le Game Master peut modifier la campagne, sinon 403.
    public void checkGameMaster(Campaign campaign, Long playerId) {
        if (!campaign.isGameMaster(findPlayer(playerId))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    public Campaign getForMember(Long campaignId, Long playerId) {
        Campaign campaign = findById(campaignId);
        checkMember(campaign, playerId);
        return campaign;
    }

    public Campaign getForGameMaster(Long campaignId, Long playerId) {
        Campaign campaign = findById(campaignId);
        checkGameMaster(campaign, playerId);
        return campaign;
    }

    // ---------- Tableau de bord ----------

    public List<Campaign> findGameMasterCampaigns(Long playerId) {
        return campaignRepository.findByGameMasterId(playerId);
    }

    public List<Campaign> findPlayerCampaigns(Long playerId) {
        return campaignRepository.findByPlayersId(playerId);
    }

    // Toutes les campagnes du joueur : celles qu'il dirige, puis celles où il joue.
    public List<Campaign> findMyCampaigns(Long playerId) {
        List<Campaign> campaigns = new ArrayList<>(findGameMasterCampaigns(playerId));
        campaigns.addAll(findPlayerCampaigns(playerId));
        return campaigns;
    }

    // ---------- Création, modification, suppression ----------

    // R2 : le créateur devient Game Master (il n'est pas ajouté à players).
    @Transactional
    public Campaign create(Long playerId, String name, String description) {
        Player gameMaster = findPlayer(playerId);
        Campaign campaign = new Campaign(name, description, gameMaster);
        return campaignRepository.save(campaign);
    }

    @Transactional
    public Campaign update(Long campaignId, Long playerId, Campaign data) {
        Campaign campaign = getForGameMaster(campaignId, playerId);
        campaign.setName(data.getName());
        campaign.setDescription(data.getDescription());
        return campaignRepository.save(campaign);
    }

    // R10 : on supprime dans l'ordre les événements, les personnages, les sessions, puis la campagne.
    @Transactional
    public void delete(Long campaignId, Long playerId) {
        Campaign campaign = getForGameMaster(campaignId, playerId);
        eventGameRepository.deleteAll(eventGameRepository.findByCampaignIdOrderByCreatedAtDesc(campaignId));
        characterGameRepository.deleteAll(characterGameRepository.findByCampaignId(campaignId));
        sessionRepository.deleteAll(sessionRepository.findByCampaignIdOrderByDateAsc(campaignId));
        campaignRepository.delete(campaign);
    }

    // ---------- Joueurs de la campagne ----------

    @Transactional
    public void addPlayer(Long campaignId, Long playerId, String username) {
        Campaign campaign = getForGameMaster(campaignId, playerId);
        Player player = playerRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        campaign.addPlayer(player);
        campaignRepository.save(campaign);
    }

    // Recherche des joueurs que le Game Master peut encore ajouter (ceux qui ne sont pas déjà membres).
    public List<Player> searchPlayersToAdd(Long campaignId, Long playerId, String text) {
        Campaign campaign = getForGameMaster(campaignId, playerId);
        List<Player> results = new ArrayList<>();
        for (Player player : playerRepository.findByUsernameContainingIgnoreCaseOrderByUsernameAsc(text.trim())) {
            if (!campaign.isMember(player)) {
                results.add(player);
            }
        }
        return results;
    }

    @Transactional
    public void removePlayer(Long campaignId, Long playerId, Long memberId) {
        Campaign campaign = getForGameMaster(campaignId, playerId);
        campaign.removePlayer(findPlayer(memberId));
        campaignRepository.save(campaign);
    }

    private Player findPlayer(Long playerId) {
        return playerRepository.findById(playerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
