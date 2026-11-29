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

import com.jakartaderoll.entity.CharacterGame;
import com.jakartaderoll.service.CharacterGameService;

@RestController
@RequestMapping("/api/characters")
public class CharacterApiController {

    private final CharacterGameService characterGameService;

    public CharacterApiController(CharacterGameService characterGameService) {
        this.characterGameService = characterGameService;
    }

    @PostMapping("/campaign/{campaignId}")
    @ResponseStatus(HttpStatus.CREATED)
    public CharacterGame createCharacterGame(
            @PathVariable Long campaignId,
            @SessionAttribute("playerId") Long playerId,
            @RequestBody CharacterGame characterGameData) {
        return characterGameService.create(campaignId, playerId, characterGameData);
    }

    @PutMapping("/{id}")
    public CharacterGame updateCharacterGame(@PathVariable Long id,
            @SessionAttribute("playerId") Long playerId,
            @RequestBody CharacterGame characterGameData) {
        return characterGameService.update(id, playerId, characterGameData);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCharacterGame(@PathVariable Long id,
            @SessionAttribute("playerId") Long playerId) {
        characterGameService.delete(id, playerId);
    }

    @GetMapping("/{id}")
    public CharacterGame getCharacterGameById(@PathVariable Long id,
            @SessionAttribute("playerId") Long playerId) {
        return characterGameService.findById(id, playerId);
    }

    @GetMapping("/campaign/{id}")
    public List<CharacterGame> getCharacterGameByCampaign(@PathVariable Long id,
            @SessionAttribute("playerId") Long playerId) {
        return characterGameService.findByCampaign(id, playerId);
    }
}
