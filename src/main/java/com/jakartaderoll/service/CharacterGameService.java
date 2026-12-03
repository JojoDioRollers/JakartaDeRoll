package com.jakartaderoll.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jakartaderoll.entity.Campaign;
import com.jakartaderoll.entity.CharacterGame;
import com.jakartaderoll.entity.CharacterSheet;
import com.jakartaderoll.entity.EventGame;
import com.jakartaderoll.entity.Player;
import com.jakartaderoll.entity.Res;
import com.jakartaderoll.entity.Stat;
import com.jakartaderoll.entity.Skills;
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
        List<CharacterGame> characters = characterGameRepository.findByCampaignId(campaignId);

        return characters;
    }

    public CharacterGame findById(Long characterGameId, Long playerId) {
        CharacterGame characterGame = findCharacterGame(characterGameId);
        campaignService.checkMember(characterGame.getCampaign(), playerId);
        return characterGame;
    }

    // R4, R5, R7. R6 : un personnage dont le joueur est le Game Master est un PNJ.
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

            if (!campaignService.isMember(campaign, owner)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            }
        }

        CharacterGame characterGame = new CharacterGame();

        characterGame.setSheet(new CharacterSheet(characterGame));

        copyFields(data, characterGame);

        // Initialisation des PV actuels au maximum
        characterGame.getSheet().setHits_current(
                characterGame.getSheet().getHits_max());

        characterGame.setPlayer(owner);
        characterGame.setCampaign(campaign);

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
        for (EventGame eventGame : eventGameRepository.findByCharactersId(characterGameId)) {
            eventGame.getCharacters().remove(characterGame);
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
        if (!characterGame.getPlayer().getId().equals(playerId)) {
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
    // On ne recopie jamais l'id, le propriétaire ni la campagne : c'est le
    // serveur qui décide.
    private void copyFields(CharacterGame from, CharacterGame to) {
        validateSheet(from.getSheet());
        to.setName(from.getName());
        to.setDescription(from.getDescription());
        to.setNotes(from.getNotes());

        CharacterSheet values = from.getSheet();
        if (values != null) {
            CharacterSheet sheet = to.getSheet();
            sheet.setLevel(values.getLevel());
            // Listes absentes : on garde les valeurs actuelles
            if (!values.getBase_stats().isEmpty()) {
                checkValues(values.getBase_stats(), Stat.values().length);
                sheet.setBaseStats(values.getBase_stats());
            }
            if (!values.getBase_res().isEmpty()) {
                checkValues(values.getBase_res(), Res.values().length);
                sheet.setBaseRes(values.getBase_res());
            }
            sheet.setBase_hits(values.getBase_hits());
            sheet.setHits_current(values.getHits_current());
            sheet.setEndurance(values.getEndurance());
            sheet.setRecovery(values.getRecovery());
            sheet.setSize(values.getSize());
            sheet.setStride(values.getStride());
            sheet.setHeight(values.getHeight());
            sheet.setWeight(values.getWeight());

            // 0 rang = compétence non entraînée : elle ne doit pas être dans training
            Map<String, Integer> training = new HashMap<>(values.getTraining());
            training.values().removeIf(ranks -> ranks == null || ranks <= 0);
            sheet.setTraining(training);

            sheet.computeDerivedAttributes();
        }
    }

    private void validateSheet(CharacterSheet sheet) {
        if (sheet == null) {
            return;
        }
        checkRange(sheet.getLevel(), 0, 1000000, "level");
        checkRange(sheet.getBase_hits(), 1, 1000, "base_hits");
        checkRange(sheet.getHits_current(), -10000, 10000, "hits_current");
        checkRange(sheet.getEndurance(), -1000, 1000, "endurance");
        checkRange(sheet.getRecovery(), 0.0, 365.0, "recovery");
        checkRange(sheet.getSize(), -4, 1000, "size");
        checkRange(sheet.getStride(), -50, 1000, "stride");
        checkRange(sheet.getHeight(), 0, 1000000, "height");
        checkRange(sheet.getWeight(), 0, 1000000, "weight");
        if (!sheet.getBase_stats().isEmpty())
            checkValues(sheet.getBase_stats(), Stat.values().length);
        if (!sheet.getBase_res().isEmpty())
            checkValues(sheet.getBase_res(), Res.values().length);
        for (int value : sheet.getBase_stats())
            checkRange(value, 1, 100, "Statistique");
        for (int value : sheet.getBase_res())
            checkRange(value, -1000, 1000, "Résistance");
        for (Map.Entry<String, Integer> entry : sheet.getTraining().entrySet()) {
            if (!Skills.list.containsKey(entry.getKey()) || entry.getValue() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Compétence invalide.");
            }
            checkRange(entry.getValue(), 0, 1000, "Rang de compétence");
        }
    }

    private void checkRange(double value, double min, double max, String field) {
        if (!Double.isFinite(value) || value < min || value > max) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    field + " : valeur attendue entre " + min + " et " + max + ".");
        }
    }

    // Une valeur par Stat (ou par Res), sinon 400.
    private void checkValues(List<Integer> values, int size) {
        if (values.size() != size || values.contains(null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }
}
