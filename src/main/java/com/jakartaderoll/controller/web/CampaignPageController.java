package com.jakartaderoll.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.jakartaderoll.entity.Campaign;
import com.jakartaderoll.entity.Stat;
import com.jakartaderoll.service.CampaignService;
import com.jakartaderoll.service.CharacterGameService;
import com.jakartaderoll.service.EventGameService;
import com.jakartaderoll.service.SessionService;

@Controller
public class CampaignPageController {

    private final CampaignService campaignService;
    private final CharacterGameService characterGameService;
    private final SessionService sessionService;
    private final EventGameService eventGameService;

    public CampaignPageController(CampaignService campaignService,
                                  CharacterGameService characterGameService,
                                  SessionService sessionService,
                                  EventGameService eventGameService) {
        this.campaignService = campaignService;
        this.characterGameService = characterGameService;
        this.sessionService = sessionService;
        this.eventGameService = eventGameService;
    }

    // Page d'une campagne (R4 : membre ou Game Master, sinon page d'erreur 403).
    // Avec ?search=texte, le Game Master voit les joueurs qu'il peut ajouter.
    @GetMapping("/campaigns/{id}")
    public String campaign(@PathVariable Long id,
                           @RequestParam(required = false) String search,
                           @SessionAttribute("playerId") Long playerId,
                           Model model) {
        Campaign campaign = campaignService.getForMember(id, playerId);
        boolean isGameMaster = campaign.getGamemaster().getId().equals(playerId);

        model.addAttribute("campaign", campaign);
        model.addAttribute("isGameMaster", isGameMaster);
        model.addAttribute("currentPlayerId", playerId);
        model.addAttribute("characterGames", characterGameService.findByCampaign(id, playerId));
        model.addAttribute("stats", Stat.values());
        model.addAttribute("sessions", sessionService.findByCampaign(id, playerId));

        if (isGameMaster && search != null && !search.isBlank()) {
            model.addAttribute("search", search);
            model.addAttribute("searchResults", campaignService.searchPlayersToAdd(id, playerId, search));
        }
        return "campaign";
    }

    // ---------- Modifier / supprimer la campagne (Game Master) ----------

    @GetMapping("/campaigns/{id}/edit")
    public String editForm(@PathVariable Long id,
                           @SessionAttribute("playerId") Long playerId,
                           Model model) {
        model.addAttribute("campaign", campaignService.getForGameMaster(id, playerId));
        return "campaign-form";
    }

    @PostMapping("/campaigns/{id}/edit")
    public String edit(@PathVariable Long id,
                       @ModelAttribute("campaign") Campaign data,
                       @SessionAttribute("playerId") Long playerId,
                       RedirectAttributes redirect) {
        campaignService.update(id, playerId, data);
        redirect.addFlashAttribute("message", "Campagne modifiée.");
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/campaigns/{id}/delete")
    public String delete(@PathVariable Long id,
                         @SessionAttribute("playerId") Long playerId,
                         RedirectAttributes redirect) {
        campaignService.delete(id, playerId);
        redirect.addFlashAttribute("message", "Campagne supprimée.");
        return "redirect:/dashboard";
    }

    // ---------- Associer / dissocier des joueurs (relation N-N campaign_player) ----------

    @PostMapping("/campaigns/{id}/players")
    public String addPlayer(@PathVariable Long id,
                            @RequestParam String username,
                            @SessionAttribute("playerId") Long playerId,
                            RedirectAttributes redirect) {
        campaignService.addPlayer(id, playerId, username);
        redirect.addFlashAttribute("message", username + " a rejoint la campagne.");
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/campaigns/{id}/players/{memberId}/remove")
    public String removePlayer(@PathVariable Long id,
                               @PathVariable Long memberId,
                               @SessionAttribute("playerId") Long playerId,
                               RedirectAttributes redirect) {
        campaignService.removePlayer(id, playerId, memberId);
        redirect.addFlashAttribute("message", "Joueur retiré de la campagne.");
        return "redirect:/campaigns/" + id;
    }

    // ---------- Historique (séquence 6, R11) avec recherche ----------

    @GetMapping("/campaigns/{id}/history")
    public String history(@PathVariable Long id,
                          @RequestParam(required = false) String search,
                          @SessionAttribute("playerId") Long playerId,
                          Model model) {
        Campaign campaign = campaignService.getForMember(id, playerId);
        model.addAttribute("campaign", campaign);
        model.addAttribute("isGameMaster", campaign.getGamemaster().getId().equals(playerId));
        model.addAttribute("eventGames", eventGameService.search(id, playerId, search));
        model.addAttribute("characterGames", characterGameService.findByCampaign(id, playerId));
        model.addAttribute("search", search);
        return "history";
    }
}
