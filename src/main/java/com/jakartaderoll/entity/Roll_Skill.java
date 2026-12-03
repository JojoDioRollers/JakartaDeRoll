package com.jakartaderoll.entity;

public class Roll_Skill implements Roll {
    private int bonus;
    public int roll(){
        return (new Roll_OE().roll())+bonus;
    }
    public Roll_Skill(CharacterGame character, String skill){
        this.bonus = character.getCharacterSheet().getBonus(skill);
    }
}
