package com.jakartaderoll.controller.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.jakartaderoll.entity.EventGame;
import com.jakartaderoll.service.CampaignService;
import com.jakartaderoll.service.EventGameService;
import com.jakartaderoll.service.SessionService;

// Événements (Game Master) : formulaire event-game-form.html, liens avec les personnages depuis history.html.
@Controller
public class EventGamePageController {

    private final EventGameService eventGameService;
    private final CampaignService campaignService;
    private final SessionService sessionService;

    public EventGamePageController(EventGameService eventGameService,
                               CampaignService campaignService,
                               SessionService sessionService) {
        this.eventGameService = eventGameService;
        this.campaignService = campaignService;
        this.sessionService = sessionService;
    }

    @GetMapping("/campaigns/{id}/event-games/new")
    public String newForm(@PathVariable Long id,
                          @SessionAttribute("playerId") Long playerId,
                          Model model) {
        model.addAttribute("campaign", campaignService.getForGameMaster(id, playerId));
        model.addAttribute("eventGame", new EventGame());
        model.addAttribute("sessions", sessionService.findByCampaign(id, playerId));
        return "event-game-form";
    }

    // Séquence 4 : sessionId vide = événement sans session (relation N-N facultative)
    @PostMapping("/campaigns/{id}/event-games")
    public String create(@PathVariable Long id,
                         @ModelAttribute("eventGame") EventGame data,
                         @RequestParam(required = false) List<Long> sessionId,
                         @SessionAttribute("playerId") Long playerId,
                         RedirectAttributes redirect) {
        eventGameService.create(id, playerId, data, sessionId);
        redirect.addFlashAttribute("message", "Événement ajouté à l'historique.");
        return "redirect:/campaigns/" + id + "/history";
    }

    @GetMapping("/campaigns/{id}/event-games/{eventGameId}/edit")
    public String editForm(@PathVariable Long id,
                           @PathVariable Long eventGameId,
                           @SessionAttribute("playerId") Long playerId,
                           Model model) {
        EventGame eventGame = eventGameService.getForGameMaster(eventGameId, playerId);
        model.addAttribute("campaign", eventGame.getCampaign());
        model.addAttribute("eventGame", eventGame);
        model.addAttribute("sessions", sessionService.findByCampaign(eventGame.getCampaign().getId(), playerId));
        return "event-game-form";
    }

    @PostMapping("/campaigns/{id}/event-games/{eventGameId}/edit")
    public String edit(@PathVariable Long id,
                       @PathVariable Long eventGameId,
                       @ModelAttribute("eventGame") EventGame data,
                       @RequestParam(required = false) List<Long> sessionId,
                       @SessionAttribute("playerId") Long playerId,
                       RedirectAttributes redirect) {
        eventGameService.update(eventGameId, playerId, data, sessionId);
        redirect.addFlashAttribute("message", "Événement modifié.");
        return "redirect:/campaigns/" + id + "/history";
    }

    @PostMapping("/campaigns/{id}/event-games/{eventGameId}/delete")
    public String delete(@PathVariable Long id,
                         @PathVariable Long eventGameId,
                         @SessionAttribute("playerId") Long playerId,
                         RedirectAttributes redirect) {
        eventGameService.delete(eventGameId, playerId);
        redirect.addFlashAttribute("message", "Événement supprimé.");
        return "redirect:/campaigns/" + id + "/history";
    }

    // ---------- Associer / dissocier des personnages (relation N-N event_character, séquence 5) ----------

    @PostMapping("/campaigns/{id}/event-games/{eventGameId}/character-games")
    public String addCharacterGame(@PathVariable Long id,
                               @PathVariable Long eventGameId,
                               @RequestParam Long characterGameId,
                               @SessionAttribute("playerId") Long playerId) {
        eventGameService.addCharacterGame(eventGameId, playerId, characterGameId);
        return "redirect:/campaigns/" + id + "/history";
    }

    @PostMapping("/campaigns/{id}/event-games/{eventGameId}/character-games/{characterGameId}/remove")
    public String removeCharacterGame(@PathVariable Long id,
                                  @PathVariable Long eventGameId,
                                  @PathVariable Long characterGameId,
                                  @SessionAttribute("playerId") Long playerId) {
        eventGameService.removeCharacterGame(eventGameId, playerId, characterGameId);
        return "redirect:/campaigns/" + id + "/history";
    }
}