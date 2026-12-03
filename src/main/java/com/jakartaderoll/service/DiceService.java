package com.jakartaderoll.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.jakartaderoll.entity.CharacterGame;
import com.jakartaderoll.entity.Res;
import com.jakartaderoll.entity.Roll;
import com.jakartaderoll.entity.Roll_Dice;
import com.jakartaderoll.entity.Roll_Endu;
import com.jakartaderoll.entity.Roll_Init;
import com.jakartaderoll.entity.Roll_RR;
import com.jakartaderoll.entity.Roll_Skill;
import com.jakartaderoll.entity.Skills;

@Service
public class DiceService {

    // Lance "count" dés à "faces" faces. Exemple : roll(2, 20) -> { "rolls": [4, 17], "total": 21 }
    public Map<String, Object> roll(int count, int faces) {
        // Limites raisonnables pour éviter une erreur ou une réponse énorme
        if (count < 1 || count > 100 || faces < 2 || faces > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        Roll dice = new Roll_Dice(faces);
        List<Integer> rolls = new ArrayList<>();
        int total = 0;
        for (int i = 0; i < count; i++) {
            int roll = dice.roll();
            rolls.add(roll);
            total += roll;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("rolls", rolls);
        result.put("total", total);
        return result;
    }

    // Test d'un personnage, réussi si le total atteint la difficulté.
    // "ability" : une compétence de Skills, une résistance de Res, "ENDURANCE" ou "INITIATIVE".
    public Map<String, Object> abilityCheck(CharacterGame characterGame, String ability, int difficulty) {
        int total = characterGame.roll(findRoll(characterGame, ability));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("characterGame", characterGame.getName());
        result.put("ability", ability);
        result.put("total", total);
        result.put("difficulty", difficulty);
        result.put("success", total >= difficulty);
        return result;
    }

    private Roll findRoll(CharacterGame characterGame, String ability) {
        if (Skills.list.containsKey(ability)) {
            return new Roll_Skill(characterGame, ability);
        }
        for (Res res : Res.values()) {
            if (res.name().equals(ability)) {
                return new Roll_RR(characterGame, res);
            }
        }
        return switch (ability) {
            case "ENDURANCE" -> new Roll_Endu(characterGame);
            case "INITIATIVE" -> new Roll_Init(characterGame);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        };
    }
}
