package com.jakartaderoll.controller.api;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.bind.annotation.RequestParam;


import com.jakartaderoll.entity.CharacterGame;
import com.jakartaderoll.service.DiceService;
import com.jakartaderoll.service.CharacterGameService;

@RestController
@RequestMapping("/api/dice")
public class DiceApiController {

    private final DiceService diceService;
    private final CharacterGameService characterGameService;

    public DiceApiController(DiceService diceService,
            CharacterGameService characterGameService) {
        this.diceService = diceService;
        this.characterGameService = characterGameService;
    }

    @PostMapping("/roll")
    public Map<String, Object> rollDice(
            @RequestParam int count,
            @RequestParam int faces) {
        return diceService.roll(count, faces);
    }

    @PostMapping("/check")
    public Map<String, Object> checkAbility(
            @RequestParam Long characterGameId,
            @SessionAttribute("playerId") Long playerId,
            @RequestParam String ability,
            @RequestParam int difficulty) {

        CharacterGame characterGame = characterGameService.findById(
                characterGameId, playerId);

        return diceService.abilityCheck(
                characterGame, ability, difficulty);
    }
}