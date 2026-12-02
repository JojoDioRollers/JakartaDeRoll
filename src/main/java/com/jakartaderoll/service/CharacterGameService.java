package com.jakartaderoll.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jakartaderoll.entity.Campaign;
import com.jakartaderoll.entity.CharacterGame;
import com.jakartaderoll.entity.CharacterSheet;
import com.jakartaderoll.entity.EventGame;
import com.jakartaderoll.entity.Player;
import com.jakartaderoll.repository.CharacterGameRepository;
import com.jakartaderoll.repository.EventGameRepository;
import com.jakartaderoll.repository.PlayerRepository;

@Service
public class CharacterGameService {

    private final CharacterGameRepository characterGameRepository;
    private final EventGameRepository eventGameRepository;
    private final PlayerRepository playerRepository;
    private final CampaignService campaignService;

    public CharacterGameService(CharacterGameRepository characterGameRepository,
            EventGameRepository eventGameRepository,
            PlayerRepository playerRepository,
            CampaignService campaignService) {
        this.characterGameRepository = characterGameRepository;
        this.eventGameRepository = eventGameRepository;
        this.playerRepository = playerRepository;
        this.campaignService = campaignService;
    }

    public List<CharacterGame> findByCampaign(Long campaignId, Long playerId) {
        campaignService.getForMember(campaignId, playerId);
        return characterGameRepository.findByCampaignId(campaignId);
    }

    public CharacterGame findById(Long characterGameId, Long playerId) {
        CharacterGame characterGame = findCharacterGame(characterGameId);
        campaignService.checkMember(characterGame.getCampaign(), playerId);
        return characterGame;
    }

    // R4, R5, R6, R7
    @Transactional
    public CharacterGame create(Long campaignId, Long playerId, CharacterGame data) {
        return create(campaignId, playerId, data, null);
    }

    @Transactional
    public CharacterGame create(Long campaignId, Long playerId,
            CharacterGame data, Long ownerId) {

        Campaign campaign = campaignService.getForMember(campaignId, playerId);

        Player owner = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (ownerId != null && !ownerId.equals(playerId)) {

            campaignService.checkGameMaster(campaign, playerId);

            owner = playerRepository.findById(ownerId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

            if (!campaign.isMember(owner)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            }
        }

        CharacterGame characterGame = new CharacterGame();

        characterGame.setSheet(new CharacterSheet());

        copyFields(data, characterGame);

        characterGame.setOwner(owner);
        characterGame.setCampaign(campaign);
        characterGame.setNpc(campaign.isGameMaster(owner));

        return characterGameRepository.save(characterGame);
    }

    @Transactional
    public CharacterGame update(Long characterGameId, Long playerId, CharacterGame data) {
        CharacterGame characterGame = getForGameMaster(characterGameId, playerId);
        copyFields(data, characterGame);
        return characterGameRepository.save(characterGame);
    }

    @Transactional
    public void delete(Long characterGameId, Long playerId) {
        CharacterGame characterGame = getForGameMaster(characterGameId, playerId); 

        // On retire d'abord le personnage de ses événements, sinon la clé étrangère
        // bloque la suppression.
        for (EventGame eventGame : eventGameRepository.findByCharacterGamesId(characterGameId)) {
            eventGame.removeCharacterGame(characterGame);
            eventGameRepository.save(eventGame);
        }
        // R7 : la fiche est supprimée avec le personnage (cascade)
        characterGameRepository.delete(characterGame);
    }

    private CharacterGame findCharacterGame(Long characterGameId) {
        return characterGameRepository.findById(characterGameId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    // R5 : seul le propriétaire peut modifier ou supprimer son personnage.
    public CharacterGame getForOwner(Long characterGameId, Long playerId) {
        CharacterGame characterGame = findCharacterGame(characterGameId);
        if (!characterGame.getOwner().getId().equals(playerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return characterGame;
    }

    public CharacterGame getForGameMaster(Long characterGameId, Long playerId) {
        CharacterGame characterGame = findCharacterGame(characterGameId);
        campaignService.checkGameMaster(characterGame.getCampaign(), playerId);

        return characterGame;
    }

    // Copie les champs modifiables envoyés par le client.
    // On ne recopie jamais l'id, le propriétaire, la campagne ni npc : c'est le
    // serveur qui décide.
    private void copyFields(CharacterGame from, CharacterGame to) {
        to.setName(from.getName());
        to.setDescription(from.getDescription());
        to.setNotes(from.getNotes());

        CharacterSheet values = from.getSheet();
        if (values != null) {
            CharacterSheet sheet = to.getSheet();
            sheet.setLevel(values.getLevel());
            sheet.setHp(values.getHp());
            sheet.setStrength(values.getStrength());
            sheet.setDexterity(values.getDexterity());
            sheet.setIntelligence(values.getIntelligence());
            sheet.setCharisma(values.getCharisma());
        }
    }
}
