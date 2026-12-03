package com.example.demo.models;


public class Roll_Endu implements Roll {
    private int bonus;
    private CharacterGame character;
    public int roll(){
        return (new Roll_Skill(character,"Body_Development").roll())+bonus;
    }
    public Roll_Endu(CharacterGame character, Res res){
        this.bonus = character.getCharacterSheet().getEndurance();
        this.character = character;
    }
}
