package com.jakartaderoll.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Data;

@Data 
@Entity 
/**
 * Class for a Characyer
 */
public class CharacterGame {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; //< Character ID

    @Column(name="name")
    private String name; //< Character's name

    @Column(name="description")
    private String description; //< Character's description
    
    @Column(name="notes")
    private String notes; //< Notes about this character

    @ManyToOne
    @JoinColumn(name="campaign_id") 
    private Campaign campaign; //< The campaign the character is in

    @ManyToOne 
    @JoinColumn(name="player_id")
    private Player player; //< Player associated to the character (default=gamemaster)

    @OneToOne 
    @JoinColumn(name="character_sheet_id")
    private CharacterSheet characterSheet; //< Character sheet

    /**
     * Constructor for the Character
     * @param name character's name
     * @param description character's description
     * @param notes notes about the character
     * @param campaign campaign the character is in
     */
    public CharacterGame(String name, String description, String notes, Campaign campaign, CharacterSheet characterSheet) {

        if (campaign == null) {
            throw new IllegalArgumentException("La campagne ne peut pas être null.");
        }

        this.name = name;
        this.description = description;
        this.notes = notes;
        this.campaign = campaign;
        this.characterSheet = characterSheet;

        // Par défaut, le personnage est associé au MJ de la campagne
        setPlayer(campaign.getGamemaster());
    }

    /**
     * Roll a certain type of dice and return its value
     * @param Roll type of role
     * @return value of the rolled dice
     */
    public int roll(Roll type) {

        if (type == null) {
            throw new IllegalArgumentException("Le type de dé ne peut pas être null.");
        }

        return type.roll();
    }

    @Override
    /**    (non-Javadoc)
     * Redefining the toString method
     * @see java.lang.Object#toString()
     */
    public String toString() {
        return "Character name : " + name + '\n' +
                "description : " + description + '\n' +
                "notes : " + notes;
    }
}