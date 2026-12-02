package com.jakartaderoll.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.jakartaderoll.entity.Session;
import com.jakartaderoll.service.CampaignService;
import com.jakartaderoll.service.SessionService;

// Sessions de jeu (Game Master). Attention : dans les templates, "session" désigne la session HTTP,
// donc la session de jeu s'appelle "gameSession" dans le modèle.
@Controller
public class SessionPageController {

    private final SessionService sessionService;
    private final CampaignService campaignService;

    public SessionPageController(SessionService sessionService, CampaignService campaignService) {
        this.sessionService = sessionService;
        this.campaignService = campaignService;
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
        sessionService.create(id, playerId, data);
        redirect.addFlashAttribute("message", "Session planifiée.");
        return "redirect:/campaigns/" + id;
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
        return "redirect:/campaigns/" + id;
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
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/campaigns/{id}/sessions/{sessionId}/players/{memberId}/remove")
    public String removePlayer(@PathVariable Long id,
                               @PathVariable Long sessionId,
                               @PathVariable Long memberId,
                               @SessionAttribute("playerId") Long playerId) {
        sessionService.removePlayer(sessionId, playerId, memberId);
        return "redirect:/campaigns/" + id;
    }
}