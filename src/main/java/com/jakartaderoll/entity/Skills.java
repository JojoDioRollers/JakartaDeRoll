package com.jakartaderoll.entity;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data 
public class Skills {
    public static final Map<String, List<Stat>> list = Map.ofEntries(
        Map.entry("Perception", List.of(Stat.INTUITION, Stat.REASONING, Stat.SELF_DISCIPLINE)),
        Map.entry("Tracking", List.of(Stat.INTUITION, Stat.REASONING, Stat.SELF_DISCIPLINE)),
        Map.entry("Body_Development", List.of(Stat.CONSTITUTION, Stat.SELF_DISCIPLINE, Stat.CONSTITUTION)),
        Map.entry("Fortitude", List.of(Stat.CONSTITUTION, Stat.SELF_DISCIPLINE, Stat.SELF_DISCIPLINE)),
        Map.entry("Shield", List.of(Stat.AGILITY, Stat.STRENGTH, Stat.STRENGTH)),
        Map.entry("Unarmed", List.of(Stat.AGILITY, Stat.STRENGTH, Stat.STRENGTH)),
        Map.entry("Navigation", List.of(Stat.INTUITION, Stat.MEMORY, Stat.REASONING)),
        Map.entry("Herbalism", List.of(Stat.INTUITION, Stat.MEMORY, Stat.REASONING)),
        Map.entry("Medicine", List.of(Stat.INTUITION, Stat.MEMORY, Stat.REASONING)),
        Map.entry("Poison_Mastery", List.of(Stat.INTUITION, Stat.MEMORY, Stat.REASONING)),
        Map.entry("Climbing", List.of(Stat.AGILITY, Stat.STRENGTH, Stat.CONSTITUTION)),
        Map.entry("Running", List.of(Stat.AGILITY, Stat.STRENGTH, Stat.CONSTITUTION)),
        Map.entry("Swimming", List.of(Stat.AGILITY, Stat.STRENGTH, Stat.CONSTITUTION)),
        Map.entry("Stalking", List.of(Stat.AGILITY, Stat.SELF_DISCIPLINE, Stat.INTUITION)),
        Map.entry("Trickery", List.of(Stat.AGILITY, Stat.SELF_DISCIPLINE, Stat.INTUITION))
    );
}