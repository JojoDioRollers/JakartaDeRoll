package com.jakartaderoll.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.jakartaderoll.entity.Campaign;
import com.jakartaderoll.service.CampaignService;

@Controller
public class DashboardController {

    private final CampaignService campaignService;

    public DashboardController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@SessionAttribute("playerId") Long playerId, Model model) {
        model.addAttribute("gmCampaigns", campaignService.findGameMasterCampaigns(playerId));
        model.addAttribute("playerCampaigns", campaignService.findPlayerCampaigns(playerId));
        return "dashboard";
    }

    // Séquence 1 : création d'une campagne depuis le formulaire du tableau de bord
    @PostMapping("/campaigns")
    public String createCampaign(@RequestParam String name,
                                 @RequestParam(defaultValue = "") String description,
                                 @SessionAttribute("playerId") Long playerId) {
        Campaign campaign = campaignService.create(playerId, name, description);
        return "redirect:/campaigns/" + campaign.getId();
    }
}