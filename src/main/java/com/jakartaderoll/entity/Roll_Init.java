package com.jakartaderoll.entity;

public class Roll_Init implements Roll {
    private int bonus;
    public int roll(){
        return (new Roll_10().roll())+(new Roll_10().roll())+bonus;
    }
    public Roll_Init(CharacterGame character){
        this.bonus = character.getCharacterSheet().getStat(Stat.QUICKNESS);
    }
}
