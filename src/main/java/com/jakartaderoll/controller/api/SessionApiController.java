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

import com.jakartaderoll.entity.Session;
import com.jakartaderoll.service.SessionService;

@RestController
@RequestMapping("/api/sessions")
public class SessionApiController {

    private final SessionService sessionService;

    public SessionApiController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping("/campaign/{campaignId}")
    public List<Session> getSessionsByCampaign(
            @PathVariable("campaignId") Long campaignId,
            @SessionAttribute("playerId") Long playerId) {
        return sessionService.findByCampaign(campaignId, playerId);
    }

    @GetMapping("/{id}")
    public Session getSessionById(
            @PathVariable("id") Long id,
            @SessionAttribute("playerId") Long playerId) {
        return sessionService.findById(id, playerId);
    }

    @PostMapping("/campaign/{campaignId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Session createSession(
            @PathVariable("campaignId") Long campaignId,
            @SessionAttribute("playerId") Long playerId,
            @RequestBody Session sessionData) {
        return sessionService.create(campaignId, playerId, sessionData);
    }

    @PutMapping("/{id}")
    public Session updateSession(
            @PathVariable("id") Long id,
            @SessionAttribute("playerId") Long playerId,
            @RequestBody Session sessionData) {
        return sessionService.update(id, playerId, sessionData);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSession(
            @PathVariable("id") Long id,
            @SessionAttribute("playerId") Long playerId) {
        sessionService.delete(id, playerId);
    }

    @PostMapping("/{id}/players/{memberId}")
    public Session addPlayerToSession(
            @PathVariable("id") Long id,
            @SessionAttribute("playerId") Long playerId,
            @PathVariable("memberId") Long memberId) {
        return sessionService.addPlayer(id, playerId, memberId);
    }

    @DeleteMapping("/{id}/players/{memberId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removePlayerFromSession(
            @PathVariable("id") Long id,
            @SessionAttribute("playerId") Long playerId,
            @PathVariable("memberId") Long memberId) {
        sessionService.removePlayer(id, playerId, memberId);
    }
}