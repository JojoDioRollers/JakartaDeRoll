package com.jakartaderoll.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Transient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.PostLoad;
import lombok.Data;
import lombok.Setter;

import lombok.AccessLevel;

@Data 
@Entity 
public class CharacterSheet {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @OneToOne(mappedBy = "characterSheet", cascade = CascadeType.ALL)
    private CharacterGame character;

    @Column
    private int level;

    @ElementCollection
    @OrderColumn (name = "order_stats")
    @Setter(AccessLevel.NONE)
    private List<Integer> base_stats;

    public void setBaseStats(List<Integer> baseStats) {
        this.base_stats.clear();
        if (baseStats != null) this.base_stats.addAll(baseStats);
    }

    @ElementCollection
    @OrderColumn(name = "order_stats")
    @Setter(AccessLevel.NONE)
    private List<Integer> base_res;

    public void setBaseRes(List<Integer> baseRes) {
        this.base_res.clear();
        if (baseRes != null) this.base_res.addAll(baseRes);
    }

    @Column
    private int base_hits;

    @Column
    private int hits_current;

    @Column
    private int endurance;

    @Column
    private double recovery;

    @Column
    private int size; // category

    @Column
    private int stride; // feet

    @Column
    private int height; // inches

    @Column
    private int weight; // lbs

    @ElementCollection
    @CollectionTable(name = "trained_skills", joinColumns = @JoinColumn(name = "sheet_id"))
    @MapKeyColumn(name = "skill")   // Column for the key
    @Column(name = "ranks")         // Column for the value
    @Setter(AccessLevel.NONE)
    private Map<String, Integer> training; // the string will be one of the skill's name ( which is also its key )

    public void setTraining(Map<String, Integer> training) {
        this.training.clear();
        if (training != null) this.training.putAll(training);
    }

    // following are derived values, thus not stored in DB

    @Transient 
    private int hits_max;

    @Transient 
    private List<Integer> statistics;

    @Transient
    private List<Integer> resistances;

    @Transient 
    private Map<String, Integer> skills; // the string will be one of the skill's name ( which is also its key )

    
    public int getStat(Stat stat){
        return statistics.get(stat.ordinal());
    }
    
    public int getRes(Res res){
        return resistances.get(res.ordinal());
    }

    public void heal(int amount){
        this.hits_current = Math.max(this.hits_current + amount,this.hits_max);
    }

    public void take_hits(int amount){
        this.hits_current -= amount;
    }

    public int getBonus(String skill){
        return skills.get(skill);
    }

    public CharacterSheet(CharacterGame character,int level,List<Integer> base_stats,List<Integer> base_res,int base_hits, int endurance, double recovery, int size, int stride, int height, int weight, Map<String, Integer> training){
        this.character = character;
        this.level = level;
        this.base_stats = new ArrayList<>();
        setBaseStats(base_stats);
        this.base_res = new ArrayList<>();
        setBaseRes(base_res);
        this.base_hits = base_hits;
        this.endurance = endurance;
        this.recovery = recovery;
        this.size = size;
        this.stride = stride;
        this.height = height;
        this.weight = weight;
        this.training = new HashMap<>();
        setTraining(training);
        computeDerivedAttributes();
    }

    public CharacterSheet(CharacterGame character){
        this.character = character;
        this.level = 0;
        this.base_stats = new ArrayList<>();
        setBaseStats(List.of(50,50,50,50,50,50,50,50,50,50));
        this.base_res = new ArrayList<>();
        setBaseRes(List.of(0,0,0,0,0));
        this.base_hits = 20;
        this.endurance = 0;
        this.recovery = 1;
        this.size = 0;
        this.stride = 0;
        this.height = 70;
        this.weight = 185;
        this.training = new HashMap<>();
        setTraining(Map.of("Perception", 1, "Body_Development", 1, "Unarmed", 1, "Climbing", 1, "Running", 1));
        computeDerivedAttributes();
    }

    private int statBonus(int base){
        int bonus = switch(Integer.valueOf(base)){
            case Integer b when b.compareTo(95) >= 0 -> b.intValue()-85;
            case Integer b when b.compareTo(93) == 0 || b.compareTo(94) == 0 -> 9;
            case Integer b when b.compareTo(84) >= 0 && b.compareTo(92) <= 0 -> 6+((b.intValue()-84)/3);
            case Integer b when b.compareTo(54) >= 0 && b.compareTo(83) <= 0 -> 1+((b.intValue()-54)/6);
            case Integer b when b.compareTo(48) >= 0 && b.compareTo(53) <= 0 -> 0;
            default -> -statBonus(101-base);
        };
        return bonus;
    }

    private int skillBonus(int ranks){
        int bonus = 0;
        for(int i = 0; i<ranks; i++){
            bonus += switch(Integer.valueOf(i)){
                case Integer j when j.compareTo(10) < 0 -> 5;
                case Integer j when j.compareTo(20) < 0 -> 3;
                case Integer j when j.compareTo(30) < 0 -> 2;
                default -> 1;
            };
        }

        return bonus;
    }

    public void computeSkills(){
        for(String s : Skills.list.keySet()){
            int statbonus = 0;
            for(Stat st : Skills.list.get(s)){
                statbonus += getStat(st);
            }
            skills.put(s,(training.containsKey(s) ? skillBonus(training.get(s))+statbonus : statbonus-25));
        }
    }

    public void computeResistances(){
        resistances = new ArrayList<>();
        for(int i : base_res){
            resistances.add(i+level*2);
        }
        resistances.set(Res.PHYSICAL.ordinal(),getRes(Res.PHYSICAL)+getStat(Stat.CONSTITUTION));
        resistances.set(Res.FEAR.ordinal(),getRes(Res.FEAR)+getStat(Stat.SELF_DISCIPLINE));
        resistances.set(Res.CHANNELING.ordinal(),getRes(Res.CHANNELING)+getStat(Stat.INTUITION));
        resistances.set(Res.ESSENCE.ordinal(),getRes(Res.ESSENCE)+getStat(Stat.EMPATHY));
        resistances.set(Res.MENTALISM.ordinal(),getRes(Res.MENTALISM)+getStat(Stat.PRESENCE));
    }

    public void computeStatistics(){
        statistics = new ArrayList<>();
        for(int i : base_stats){
            statistics.add(statBonus(i));
        }
    }

    private double sizeFactor(){
        double factor = switch(Integer.valueOf(size)){
            case Integer s when s.equals(0) -> 1.0;
            case Integer s when s.equals(1) -> 1.5;
            case Integer s when s.equals(-1) -> 0.75;
            case Integer s when s.equals(-2) -> 0.67;
            case Integer s when s.equals(-3) -> 0.5;
            case Integer s when s.equals(-4) -> 0.25;
            case Integer s when s.compareTo(1) > 0 -> s;
            default -> 0.0;
        };
        return factor;
    }

    public void computeMaxHits(){
        this.hits_max = (int) Math.round((this.base_hits + getBonus("Body_Development"))*sizeFactor());
    }

    @PostLoad
    public void computeDerivedAttributes(){
        computeStatistics();
        computeResistances();
        computeSkills();
        computeMaxHits();
    }
}