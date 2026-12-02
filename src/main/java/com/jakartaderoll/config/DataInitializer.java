package com.jakartaderoll.config;

import java.time.LocalDate;
import java.time.LocalDateTime;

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
        Player sorcero = playerRepository.findByUsername("sorcero").orElseThrow();
        Player lyra = playerRepository.findByUsername("lyra").orElseThrow();
        Player thorin = playerRepository.findByUsername("thorin").orElseThrow();

        // Campagne dirigée par sorcero
        Campaign crypt = new Campaign("La Crypte d'Ébène",
                "Sous la forêt de Brumeval dort une crypte oubliée. Les villageois disent qu'une lumière "
                        + "violette s'en échappe les nuits sans lune. Nos héros ont été engagés pour découvrir pourquoi.",
                sorcero);
        crypt.addPlayer(lyra);
        crypt.addPlayer(thorin);
        campaignRepository.save(crypt);

        // Personnages
        CharacterGame elwyn = createCharacterGame("Elwyn", "Elfe magicienne, curieuse et un peu trop sûre d'elle.",
                "Connaît le sort Lumière dansante. Cherche un grimoire perdu.",
                lyra, crypt, false, new CharacterSheet(3, 18, 8, 14, 17, 12));
        CharacterGame brok = createCharacterGame("Brok", "Nain guerrier au bouclier cabossé.",
                "Ne recule jamais. Déteste les araignées.",
                thorin, crypt, false, new CharacterSheet(3, 32, 17, 10, 9, 8));
        CharacterGame guardian = createCharacterGame("Le Gardien", "Spectre qui veille sur l'entrée de la crypte.",
                "Ne laisse passer que ceux qui résolvent son énigme.",
                sorcero, crypt, true, new CharacterSheet(5, 40, 14, 12, 13, 16));

        // Session avec lyra et thorin présents (le GM est présent d'office)
        Session firstSession = new Session(LocalDate.of(2026, 12, 5), "Arrivée à la crypte", crypt);
        firstSession.addPlayer(lyra);
        firstSession.addPlayer(thorin);
        sessionRepository.save(firstSession);

        // Deux événements de cette session
        EventGame doors = new EventGame("Les portes scellées",
                "Le groupe découvre l'entrée de la crypte, fermée par deux lourdes portes gravées. "
                        + "Le Gardien apparaît et pose une énigme.",
                crypt, firstSession);
        doors.setCreatedAt(LocalDateTime.now().minusHours(1));
        doors.addCharacterGame(elwyn);
        doors.addCharacterGame(brok);
        doors.addCharacterGame(guardian);
        eventGameRepository.save(doors);

        EventGame riddle = new EventGame("L'énigme résolue",
                "Elwyn trouve la réponse à l'énigme. Le Gardien s'efface et les portes s'ouvrent sur un escalier.",
                crypt, firstSession);
        riddle.setCreatedAt(LocalDateTime.now());
        riddle.addCharacterGame(elwyn);
        riddle.addCharacterGame(guardian);
        eventGameRepository.save(riddle);
    }

    private CharacterGame createCharacterGame(String name, String description, String notes,
                                      Player owner, Campaign campaign, boolean npc, CharacterSheet sheet) {
        CharacterGame characterGame = new CharacterGame();
        characterGame.setName(name);
        characterGame.setDescription(description);
        characterGame.setNotes(notes);
        characterGame.setOwner(owner);
        characterGame.setCampaign(campaign);
        characterGame.setNpc(npc);
        characterGame.setSheet(sheet);
        return characterGameRepository.save(characterGame);
    }
}
