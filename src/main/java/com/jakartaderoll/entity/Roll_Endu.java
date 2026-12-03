package com.jakartaderoll.entity;

public class Roll_Endu implements Roll {
    private int bonus;
    private CharacterGame character;
    public int roll(){
        return (new Roll_Skill(character,"Body_Development").roll())+bonus;
    }
    public Roll_Endu(CharacterGame character){
        this.bonus = character.getSheet().getEndurance();
        this.character = character;
    }
}
