package com.jakartaderoll.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.jakartaderoll.entity.CharacterGame;
import com.jakartaderoll.entity.CharacterSheet;

@Service
public class DiceService {

    private final Random random = new Random();

    // Lance "count" dés à "faces" faces. Exemple : roll(2, 20) -> { "rolls": [4, 17], "total": 21 }
    public Map<String, Object> roll(int count, int faces) {
        // Limites raisonnables pour éviter une erreur ou une réponse énorme
        if (count < 1 || count > 100 || faces < 2 || faces > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        List<Integer> rolls = new ArrayList<>();
        int total = 0;
        for (int i = 0; i < count; i++) {
            int roll = random.nextInt(faces) + 1;
            rolls.add(roll);
            total += roll;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("rolls", rolls);
        result.put("total", total);
        return result;
    }

    // Test de caractéristique : 1d20 + modificateur, réussi si le total atteint la difficulté.
    // Modificateur = (valeur - 10) / 2 arrondi vers le bas : 8 -> -1, 10 -> 0, 17 -> +3.
    // Un 20 naturel réussit toujours, un 1 naturel échoue toujours.
    public Map<String, Object> abilityCheck(CharacterGame characterGame, String ability, int difficulty) {
        CharacterSheet sheet = characterGame.getSheet();
        int value;
        switch (ability) {
            case "strength" -> value = sheet.getStrength();
            case "dexterity" -> value = sheet.getDexterity();
            case "intelligence" -> value = sheet.getIntelligence();
            case "charisma" -> value = sheet.getCharisma();
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        int modifier = Math.floorDiv(value - 10, 2);
        int roll = random.nextInt(20) + 1;
        int total = roll + modifier;
        boolean success = roll == 20 || (roll != 1 && total >= difficulty);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("characterGame", characterGame.getName());
        result.put("ability", ability);
        result.put("value", value);
        result.put("modifier", modifier);
        result.put("roll", roll);
        result.put("total", total);
        result.put("difficulty", difficulty);
        result.put("success", success);
        return result;
    }
}
