package com.jakartaderoll.controller.web;

import java.util.TreeSet;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam; // MODIFICATION
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.jakartaderoll.entity.CharacterGame;
import com.jakartaderoll.entity.CharacterSheet;
import com.jakartaderoll.entity.Res;
import com.jakartaderoll.entity.Skills;
import com.jakartaderoll.entity.Stat;
import com.jakartaderoll.service.CampaignService;
import com.jakartaderoll.service.CharacterGameService;

// Création, modification et suppression des personnages (formulaire character-game-form.html).
@Controller
public class CharacterGamePageController {

    private final CharacterGameService characterGameService;
    private final CampaignService campaignService;

    public CharacterGamePageController(CharacterGameService characterGameService, CampaignService campaignService) {
        this.characterGameService = characterGameService;
        this.campaignService = campaignService;
    }

    // Libellés de la fiche, utilisés par le formulaire
    private void addSheetLabels(Model model) {
        model.addAttribute("stats", Stat.values());
        model.addAttribute("resistances", Res.values());
        model.addAttribute("skills", new TreeSet<>(Skills.list.keySet()));
    }

    @GetMapping("/campaigns/{id}/character-games/new")
    public String newForm(@PathVariable Long id,
                          @SessionAttribute("playerId") Long playerId,
                          Model model) {
        CharacterGame characterGame = new CharacterGame();
        characterGame.setSheet(new CharacterSheet(characterGame)); // valeurs par défaut
        model.addAttribute("campaign", campaignService.getForMember(id, playerId));
        model.addAttribute("characterGame", characterGame);
        addSheetLabels(model);
        return "character-game-form";
    }

    // Séquence 3 : les champs "sheet.level", "sheet.base_stats[0]"... remplissent directement la fiche
    @PostMapping("/campaigns/{id}/character-games")
    public String create(@PathVariable Long id,
                         @ModelAttribute("characterGame") CharacterGame data,
                         @RequestParam(required = false) Long ownerId, // MODIFICATION
                         @SessionAttribute("playerId") Long playerId,
                         RedirectAttributes redirect) {
        // MODIFICATION
        CharacterGame characterGame = characterGameService.create(id, playerId, data, ownerId);
        redirect.addFlashAttribute("message", characterGame.getName() + " a été créé.");
        return "redirect:/campaigns/" + id;
    }

    @GetMapping("/campaigns/{id}/character-games/{characterGameId}/edit")
    public String editForm(@PathVariable Long characterGameId,
                           @SessionAttribute("playerId") Long playerId,
                           Model model) {
        // MODIFICATION
        CharacterGame characterGame = characterGameService.getForGameMaster(characterGameId, playerId);
        model.addAttribute("campaign", characterGame.getCampaign());
        model.addAttribute("characterGame", characterGame);
        addSheetLabels(model);
        return "character-game-form";
    }

    @PostMapping("/campaigns/{id}/character-games/{characterGameId}/edit")
    public String edit(@PathVariable Long id,
                       @PathVariable Long characterGameId,
                       @ModelAttribute("characterGame") CharacterGame data,
                       @SessionAttribute("playerId") Long playerId,
                       RedirectAttributes redirect) {
        characterGameService.update(characterGameId, playerId, data);
        redirect.addFlashAttribute("message", "Personnage modifié.");
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/campaigns/{id}/character-games/{characterGameId}/delete")
    public String delete(@PathVariable Long id,
                         @PathVariable Long characterGameId,
                         @SessionAttribute("playerId") Long playerId,
                         RedirectAttributes redirect) {
        characterGameService.delete(characterGameId, playerId);
        redirect.addFlashAttribute("message", "Personnage supprimé.");
        return "redirect:/campaigns/" + id;
    }
}