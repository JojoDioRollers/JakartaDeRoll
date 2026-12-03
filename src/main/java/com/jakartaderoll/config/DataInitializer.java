package com.jakartaderoll.config;

import java.sql.Date;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.jakartaderoll.entity.Campaign;
import com.jakartaderoll.entity.CharacterGame;
import com.jakartaderoll.entity.CharacterSheet;
import com.jakartaderoll.entity.EventGame;
import com.jakartaderoll.entity.Player;
import com.jakartaderoll.entity.Session;
import com.jakartaderoll.repository.CampaignRepository;
import com.jakartaderoll.repository.CharacterGameRepository;
import com.jakartaderoll.repository.EventGameRepository;
import com.jakartaderoll.repository.PlayerRepository;
import com.jakartaderoll.repository.SessionRepository;
import com.jakartaderoll.service.PlayerService;

// Remplit la base avec des données de démo au premier démarrage (base vide).
@Component
public class DataInitializer implements CommandLineRunner {

    private final PlayerService playerService;
    private final PlayerRepository playerRepository;
    private final CampaignRepository campaignRepository;
    private final CharacterGameRepository characterGameRepository;
    private final SessionRepository sessionRepository;
    private final EventGameRepository eventGameRepository;

    public DataInitializer(PlayerService playerService,
                           PlayerRepository playerRepository,
                           CampaignRepository campaignRepository,
                           CharacterGameRepository characterGameRepository,
                           SessionRepository sessionRepository,
                           EventGameRepository eventGameRepository) {
        this.playerService = playerService;
        this.playerRepository = playerRepository;
        this.campaignRepository = campaignRepository;
        this.characterGameRepository = characterGameRepository;
        this.sessionRepository = sessionRepository;
        this.eventGameRepository = eventGameRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (playerRepository.count() > 0) {
            return; // la base contient déjà des données
        }

        // Joueurs (mot de passe "1234", haché par PlayerService)
        playerService.register("sorcero", "sorcero@example.com", "1234");
        playerService.register("lyra", "lyra@example.com", "1234");
        playerService.register("thorin", "thorin@example.com", "1234");
        Player sorcero = playerRepository.findByName("sorcero").orElseThrow();
        Player lyra = playerRepository.findByName("lyra").orElseThrow();
        Player thorin = playerRepository.findByName("thorin").orElseThrow();

        // Campagne dirigée par sorcero
        Campaign crypt = new Campaign(sorcero, "La Crypte d'Ébène");
        crypt.setDescription(
                "Sous la forêt de Brumeval dort une crypte oubliée. Les villageois disent qu'une lumière "
                        + "violette s'en échappe les nuits sans lune. Nos héros ont été engagés pour découvrir pourquoi.");
        crypt.addPlayer(lyra);
        crypt.addPlayer(thorin);
        campaignRepository.save(crypt);

        // Personnages
        CharacterGame elwyn = createCharacterGame("Elwyn", "Elfe magicienne, curieuse et un peu trop sûre d'elle.",
                "Connaît le sort Lumière dansante. Cherche un grimoire perdu.",
                lyra, crypt, 3, List.of(70, 50, 85, 80, 90, 75, 65, 92, 70, 40));
        CharacterGame brok = createCharacterGame("Brok", "Nain guerrier au bouclier cabossé.",
                "Ne recule jamais. Déteste les araignées.",
                thorin, crypt, 3, List.of(60, 92, 45, 50, 50, 45, 60, 50, 80, 93));
        CharacterGame guardian = createCharacterGame("Le Gardien", "Spectre qui veille sur l'entrée de la crypte.",
                "Ne laisse passer que ceux qui résolvent son énigme.",
                sorcero, crypt, 5, List.of(60, 85, 70, 75, 80, 90, 60, 75, 90, 75));

        // Session avec lyra et thorin présents (le GM est présent d'office)
        Session firstSession = new Session();
        firstSession.setDate(Date.valueOf("2026-12-05"));
        firstSession.setDescription("Arrivée à la crypte");
        firstSession.setCampaign(crypt);
        firstSession.addPlayer(lyra);
        firstSession.addPlayer(thorin);
        sessionRepository.save(firstSession);

        // Deux événements de cette session
        EventGame doors = new EventGame("Les portes scellées", crypt);
        doors.setDescription(
                "Le groupe découvre l'entrée de la crypte, fermée par deux lourdes portes gravées. "
                        + "Le Gardien apparaît et pose une énigme.");
        doors.addSession(firstSession);
        doors.addChars(elwyn);
        doors.addChars(brok);
        doors.addChars(guardian);
        eventGameRepository.save(doors);

        EventGame riddle = new EventGame("L'énigme résolue", crypt);
        riddle.setDescription(
                "Elwyn trouve la réponse à l'énigme. Le Gardien s'efface et les portes s'ouvrent sur un escalier.");
        riddle.addSession(firstSession);
        riddle.addChars(elwyn);
        riddle.addChars(guardian);
        eventGameRepository.save(riddle);
    }

    private CharacterGame createCharacterGame(String name, String description, String notes,
                                      Player owner, Campaign campaign, int level, List<Integer> baseStats) {
        CharacterGame characterGame = new CharacterGame();
        characterGame.setName(name);
        characterGame.setDescription(description);
        characterGame.setNotes(notes);
        characterGame.setPlayer(owner);
        characterGame.setCampaign(campaign);

        // Fiche par défaut, avec le niveau et les caractéristiques du personnage (ordre de l'enum Stat)
        CharacterSheet sheet = new CharacterSheet(characterGame);
        sheet.setLevel(level);
        sheet.setBaseStats(baseStats);
        sheet.computeDerivedAttributes();
        sheet.setHits_current(sheet.getHits_max());
        characterGame.setSheet(sheet);
        return characterGameRepository.save(characterGame);
    }
}
