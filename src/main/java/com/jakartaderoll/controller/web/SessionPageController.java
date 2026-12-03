package com.jakartaderoll.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.jakartaderoll.entity.Session;
import com.jakartaderoll.service.CampaignService;
import com.jakartaderoll.service.SessionService;
import com.jakartaderoll.service.EventGameService; // AJOUT

// Sessions de jeu (Game Master). Attention : dans les templates, "session" désigne la session HTTP,
// donc la session de jeu s'appelle "gameSession" dans le modèle.
@Controller
public class SessionPageController {

    private final SessionService sessionService;
    private final CampaignService campaignService;
    private final EventGameService eventGameService; // AJOUT

    // MODIFICATION : ajout de EventGameService
    public SessionPageController(SessionService sessionService,
                                 CampaignService campaignService,
                                 EventGameService eventGameService) {
        this.sessionService = sessionService;
        this.campaignService = campaignService;
        this.eventGameService = eventGameService;
    }

    // AJOUT : accéder à une session
    @GetMapping("/campaigns/{id}/sessions/{sessionId}")
    public String session(@PathVariable Long id,
                          @PathVariable Long sessionId,
                          @SessionAttribute("playerId") Long playerId,
                          Model model) {

        Session gameSession = sessionService.findById(sessionId, playerId);

        if (!gameSession.getCampaign().getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        model.addAttribute("campaign", gameSession.getCampaign());
        model.addAttribute("gameSession", gameSession);

        model.addAttribute("isGameMaster",
                gameSession.getCampaign().getGameMaster().getId().equals(playerId));

        model.addAttribute("eventGames",
                eventGameService.getHistory(id, playerId)
                        .stream()
                        .filter(event -> event.getSession() != null
                                && event.getSession().getId().equals(sessionId))
                        .toList());

        return "session";
    }

    @GetMapping("/campaigns/{id}/sessions/new")
    public String newForm(@PathVariable Long id,
                          @SessionAttribute("playerId") Long playerId,
                          Model model) {
        model.addAttribute("campaign", campaignService.getForGameMaster(id, playerId));
        model.addAttribute("gameSession", new Session());
        return "session-form";
    }

    @PostMapping("/campaigns/{id}/sessions")
    public String create(@PathVariable Long id,
                         @ModelAttribute("gameSession") Session data,
                         @SessionAttribute("playerId") Long playerId,
                         RedirectAttributes redirect) {

        // Récupère la session créée
        Session gameSession = sessionService.create(id, playerId, data);

        redirect.addFlashAttribute("message", "Session créée.");

        // Redirige vers la session
        return "redirect:/campaigns/" + id + "/sessions/" + gameSession.getId();
    }

    @GetMapping("/campaigns/{id}/sessions/{sessionId}/edit")
    public String editForm(@PathVariable Long sessionId,
                           @SessionAttribute("playerId") Long playerId,
                           Model model) {
        Session gameSession = sessionService.getForGameMaster(sessionId, playerId);
        model.addAttribute("campaign", gameSession.getCampaign());
        model.addAttribute("gameSession", gameSession);
        return "session-form";
    }

    @PostMapping("/campaigns/{id}/sessions/{sessionId}/edit")
    public String edit(@PathVariable Long id,
                       @PathVariable Long sessionId,
                       @ModelAttribute("gameSession") Session data,
                       @SessionAttribute("playerId") Long playerId,
                       RedirectAttributes redirect) {
        sessionService.update(sessionId, playerId, data);
        redirect.addFlashAttribute("message", "Session modifiée.");

        // Redirige vers la session
        return "redirect:/campaigns/" + id + "/sessions/" + sessionId;
    }

    @PostMapping("/campaigns/{id}/sessions/{sessionId}/delete")
    public String delete(@PathVariable Long id,
                         @PathVariable Long sessionId,
                         @SessionAttribute("playerId") Long playerId,
                         RedirectAttributes redirect) {
        sessionService.delete(sessionId, playerId);
        redirect.addFlashAttribute("message", "Session supprimée.");
        return "redirect:/campaigns/" + id;
    }

    // ---------- Noter un joueur présent / absent (relation N-N session_players, R8) ----------

    @PostMapping("/campaigns/{id}/sessions/{sessionId}/players/{memberId}")
    public String addPlayer(@PathVariable Long id,
                            @PathVariable Long sessionId,
                            @PathVariable Long memberId,
                            @SessionAttribute("playerId") Long playerId) {
        sessionService.addPlayer(sessionId, playerId, memberId);

        // Redirige vers la session
        return "redirect:/campaigns/" + id + "/sessions/" + sessionId;
    }

    @PostMapping("/campaigns/{id}/sessions/{sessionId}/players/{memberId}/remove")
    public String removePlayer(@PathVariable Long id,
                               @PathVariable Long sessionId,
                               @PathVariable Long memberId,
                               @SessionAttribute("playerId") Long playerId) {
        sessionService.removePlayer(sessionId, playerId, memberId);

        // Redirige vers la session
        return "redirect:/campaigns/" + id + "/sessions/" + sessionId;
    }
}
