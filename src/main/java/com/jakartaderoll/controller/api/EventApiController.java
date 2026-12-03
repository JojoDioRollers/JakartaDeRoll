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
import org.springframework.web.bind.annotation.RequestParam;

import com.jakartaderoll.entity.EventGame;
import com.jakartaderoll.service.EventGameService;

@RestController
@RequestMapping("/api/events")
public class EventApiController {

    private final EventGameService eventGameService;

    public EventApiController(EventGameService eventGameService) {
        this.eventGameService = eventGameService;
    }

    @GetMapping("/campaign/{campaignId}")
    public List<EventGame> getHistory(
            @PathVariable Long campaignId,
            @SessionAttribute("playerId") Long playerId) {
        return eventGameService.getHistory(campaignId, playerId);
    }

    @GetMapping("/campaign/{campaignId}/search")
    public List<EventGame> searchEventGame(
            @PathVariable Long campaignId,
            @SessionAttribute("playerId") Long playerId,
            @RequestParam(required = false) String text) {
        return eventGameService.search(campaignId, playerId, text);
    }

    @GetMapping("/{id}")
    public EventGame getEventGameById(
            @PathVariable Long id,
            @SessionAttribute("playerId") Long playerId) {
        return eventGameService.findById(id, playerId);
    }

    @PostMapping("/campaign/{campaignId}")
    @ResponseStatus(HttpStatus.CREATED)
    public EventGame createEventGame(
            @PathVariable Long campaignId,
            @SessionAttribute("playerId") Long playerId,
            @RequestBody EventGame eventGameData,
            @RequestParam(required = false) List<Long> sessionId) {
        return eventGameService.create(
                campaignId, playerId, eventGameData, sessionId);
    }

    @PutMapping("/{id}")
    public EventGame updateEventGame(
            @PathVariable Long id,
            @SessionAttribute("playerId") Long playerId,
            @RequestBody EventGame eventGameData,
            @RequestParam(required = false) List<Long> sessionId) {
        return eventGameService.update(
                id, playerId, eventGameData, sessionId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEventGame(
            @PathVariable Long id,
            @SessionAttribute("playerId") Long playerId) {
        eventGameService.delete(id, playerId);
    }

    @PostMapping("/{id}/characters/{characterId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addCharacterGame(
            @PathVariable Long id,
            @SessionAttribute("playerId") Long playerId,
            @PathVariable Long characterId) {
        eventGameService.addCharacterGame(id, playerId, characterId);
    }

    @DeleteMapping("/{id}/characters/{characterId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeCharacterGame(
            @PathVariable Long id,
            @SessionAttribute("playerId") Long playerId,
            @PathVariable Long characterId) {
        eventGameService.removeCharacterGame(id, playerId, characterId);
    }
}