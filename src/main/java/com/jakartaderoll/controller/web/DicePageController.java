package com.jakartaderoll.controller.web;

import java.util.TreeSet;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.jakartaderoll.entity.CharacterGame;
import com.jakartaderoll.entity.Res;
import com.jakartaderoll.entity.Skills;
import com.jakartaderoll.service.CampaignService;
import com.jakartaderoll.service.CharacterGameService;
import com.jakartaderoll.service.DiceService;

// Lancer de dés et test de caractéristique d'un personnage (cas d'utilisation « Lancer des dés »).
@Controller
public class DicePageController {

    private final DiceService diceService;
    private final CampaignService campaignService;
    private final CharacterGameService characterGameService;

    public DicePageController(DiceService diceService,
                              CampaignService campaignService,
                              CharacterGameService characterGameService) {
        this.diceService = diceService;
        this.campaignService = campaignService;
        this.characterGameService = characterGameService;
    }

    @GetMapping("/campaigns/{id}/dice")
    public String dice(@PathVariable Long id,
                       @RequestParam(defaultValue = "1") int count,
                       @RequestParam(defaultValue = "20") int faces,
                       @RequestParam(required = false) Long characterGameId,
                       @RequestParam(defaultValue = "Perception") String ability,
                       @RequestParam(defaultValue = "100") int difficulty,
                       @RequestParam(required = false) String action,
                       @SessionAttribute("playerId") Long playerId,
                       Model model) {
        model.addAttribute("campaign", campaignService.getForMember(id, playerId));
        model.addAttribute("characterGames", characterGameService.findByCampaign(id, playerId));

        model.addAttribute("skills", new TreeSet<>(Skills.list.keySet()));
        model.addAttribute("resistances", Res.values());

        // Valeurs à réafficher dans les formulaires
        model.addAttribute("count", count);
        model.addAttribute("faces", faces);
        model.addAttribute("characterGameId", characterGameId);
        model.addAttribute("ability", ability);
        model.addAttribute("difficulty", difficulty);

        // "action" indique quel bouton a été cliqué
        if ("roll".equals(action)) {
            model.addAttribute("roll", diceService.roll(count, faces));
        }
        if ("check".equals(action) && characterGameId != null) {
            CharacterGame characterGame = characterGameService.findById(characterGameId, playerId);
            model.addAttribute("check", diceService.abilityCheck(characterGame, ability, difficulty));
        }
        return "dice";
    }
}