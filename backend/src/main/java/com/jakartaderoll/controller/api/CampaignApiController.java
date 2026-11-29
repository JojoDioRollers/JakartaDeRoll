package com.jakartaderoll.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.jakartaderoll.entity.Campaign;
import com.jakartaderoll.service.CampaignService;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignApiController {

    private final CampaignService campaignService;

    public CampaignApiController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    // Les campagnes du joueur connecté (dirigées + jouées)
    @GetMapping
    public List<Campaign> getMyCampaigns(@SessionAttribute("playerId") Long playerId) {
        return campaignService.findMyCampaigns(playerId);
    }

    // Le joueur connecté devient Game Master de la nouvelle campagne (R2)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Campaign createCampaign(@RequestBody Campaign data,
                                   @SessionAttribute("playerId") Long playerId) {
        return campaignService.create(playerId, data.getName(), data.getDescription());
    }

    @GetMapping("/{id}")
    public Campaign getCampaign(@PathVariable Long id,
                                @SessionAttribute("playerId") Long playerId) {
        return campaignService.getForMember(id, playerId);
    }

    @PutMapping("/{id}")
    public Campaign updateCampaign(@PathVariable Long id,
                                   @RequestBody Campaign data,
                                   @SessionAttribute("playerId") Long playerId) {
        return campaignService.update(id, playerId, data);
    }

    @DeleteMapping("/{id}")
    public void deleteCampaign(@PathVariable Long id,
                               @SessionAttribute("playerId") Long playerId) {
        campaignService.delete(id, playerId);
    }
}
