package com.jakartaderoll.controller.web;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.jakartaderoll.entity.EventGame;
import com.jakartaderoll.service.CampaignService;
import com.jakartaderoll.service.CharacterGameService;
import com.jakartaderoll.service.EventGameService;
import com.jakartaderoll.service.SessionService;

@Controller
public class EventGamePageController {

    private final EventGameService eventGameService;
    private final CampaignService campaignService;
    private final SessionService sessionService;
    private final CharacterGameService characterGameService;

    public EventGamePageController(
            EventGameService eventGameService,
            CampaignService campaignService,
            SessionService sessionService,
            CharacterGameService characterGameService) {

        this.eventGameService = eventGameService;
        this.campaignService = campaignService;
        this.sessionService = sessionService;
        this.characterGameService = characterGameService;
    }

    // ---------- Création ----------

    @GetMapping("/campaigns/{id}/event-games/new")
    public String newForm(
            @PathVariable Long id,
            @RequestParam Long sessionId,
            @SessionAttribute("playerId") Long playerId,
            Model model) {

        model.addAttribute("campaign",
                campaignService.getForGameMaster(id, playerId));

        checkSession(id, sessionId, playerId);

        model.addAttribute("eventGame", new EventGame());

        model.addAttribute("sessions",
                sessionService.findByCampaign(id, playerId));

        model.addAttribute("characterGames",
                characterGameService.findByCampaign(id, playerId));

        model.addAttribute("returnSessionId", sessionId);

        return "event-game-form";
    }

    @PostMapping("/campaigns/{id}/event-games")
    public String create(
            @PathVariable Long id,
            @ModelAttribute("eventGame") EventGame data,
            @RequestParam(required = false) List<Long> sessionId,
            @RequestParam(required = false) List<Long> characterId,
            @RequestParam Long returnSessionId,
            @SessionAttribute("playerId") Long playerId,
            RedirectAttributes redirect) {

        checkSession(id, returnSessionId, playerId);

        List<Long> sessionIds = includeCurrentSession(sessionId, returnSessionId);

        eventGameService.create(
                id, playerId, data, sessionIds, characterId);

        redirect.addFlashAttribute("message", "Événement créé.");

        return redirectToSource(id, returnSessionId);
    }

    // ---------- Modification ----------

    @GetMapping("/campaigns/{id}/event-games/{eventGameId}/edit")
    public String editForm(
            @PathVariable Long id,
            @PathVariable Long eventGameId,
            @RequestParam Long returnSessionId,
            @SessionAttribute("playerId") Long playerId,
            Model model) {

        EventGame eventGame = eventGameService.getForGameMaster(eventGameId, playerId);

        Long campaignId = eventGame.getCampaign().getId();

        checkEventCampaign(eventGame, id);
        checkSession(id, returnSessionId, playerId);

        model.addAttribute("campaign", eventGame.getCampaign());

        model.addAttribute("eventGame", eventGame);

        model.addAttribute("sessions",
                sessionService.findByCampaign(campaignId, playerId));

        model.addAttribute("characterGames",
                characterGameService.findByCampaign(campaignId, playerId));

        model.addAttribute("returnSessionId", returnSessionId);

        return "event-game-form";
    }

    @PostMapping("/campaigns/{id}/event-games/{eventGameId}/edit")
    public String edit(
            @PathVariable Long id,
            @PathVariable Long eventGameId,
            @ModelAttribute("eventGame") EventGame data,
            @RequestParam(required = false) List<Long> sessionId,
            @RequestParam(required = false) List<Long> characterId,
            @RequestParam Long returnSessionId,
            @SessionAttribute("playerId") Long playerId,
            RedirectAttributes redirect) {

        EventGame eventGame = eventGameService.getForGameMaster(eventGameId, playerId);

        checkEventCampaign(eventGame, id);
        checkSession(id, returnSessionId, playerId);

        List<Long> sessionIds = includeCurrentSession(sessionId, returnSessionId);

        eventGameService.update(
                eventGameId, playerId, data, sessionIds, characterId);

        redirect.addFlashAttribute("message", "Événement modifié.");

        return redirectToSource(id, returnSessionId);
    }

    // ---------- Suppression ----------

    @PostMapping("/campaigns/{id}/event-games/{eventGameId}/delete")
    public String delete(
            @PathVariable Long id,
            @PathVariable Long eventGameId,
            @RequestParam Long returnSessionId,
            @SessionAttribute("playerId") Long playerId,
            RedirectAttributes redirect) {

        EventGame eventGame = eventGameService.getForGameMaster(eventGameId, playerId);

        checkEventCampaign(eventGame, id);
        checkSession(id, returnSessionId, playerId);

        eventGameService.delete(eventGameId, playerId);

        redirect.addFlashAttribute("message", "Événement supprimé.");

        return redirectToSource(id, returnSessionId);
    }

    // ---------- Associer / dissocier des personnages ----------

    @PostMapping("/campaigns/{id}/event-games/{eventGameId}/character-games")
    public String addCharacterGame(
            @PathVariable Long id,
            @PathVariable Long eventGameId,
            @RequestParam Long characterGameId,
            @RequestParam Long returnSessionId,
            @SessionAttribute("playerId") Long playerId) {

        EventGame eventGame = eventGameService.getForGameMaster(eventGameId, playerId);

        checkEventCampaign(eventGame, id);
        checkSession(id, returnSessionId, playerId);

        eventGameService.addCharacterGame(
                eventGameId, playerId, characterGameId);

        return redirectToSource(id, returnSessionId);
    }

    @PostMapping("/campaigns/{id}/event-games/{eventGameId}/character-games/{characterGameId}/remove")
    public String removeCharacterGame(
            @PathVariable Long id,
            @PathVariable Long eventGameId,
            @PathVariable Long characterGameId,
            @RequestParam Long returnSessionId,
            @SessionAttribute("playerId") Long playerId) {

        EventGame eventGame = eventGameService.getForGameMaster(eventGameId, playerId);

        checkEventCampaign(eventGame, id);
        checkSession(id, returnSessionId, playerId);

        eventGameService.removeCharacterGame(
                eventGameId, playerId, characterGameId);

        return redirectToSource(id, returnSessionId);
    }

    // ---------- Vérification de la session ----------

    private void checkSession(
            Long campaignId, Long sessionId, Long playerId) {

        boolean exists = sessionService.findByCampaign(campaignId, playerId)
                .stream()
                .anyMatch(session -> session.getId().equals(sessionId));

        if (!exists) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    // ---------- Vérification de la campagne ----------

    private void checkEventCampaign(EventGame eventGame, Long campaignId) {

        if (!eventGame.getCampaign().getId().equals(campaignId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    // ---------- Association obligatoire à la session actuelle ----------

    private List<Long> includeCurrentSession(
            List<Long> sessionIds, Long returnSessionId) {

        List<Long> result = sessionIds == null
                ? new ArrayList<>()
                : new ArrayList<>(sessionIds);

        if (!result.contains(returnSessionId)) {
            result.add(returnSessionId);
        }

        return result;
    }

    // ---------- Redirection vers la session ----------

    private String redirectToSource(Long campaignId, Long returnSessionId) {

        return "redirect:/campaigns/" + campaignId
                + "/sessions/" + returnSessionId;
    }
}