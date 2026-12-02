package com.example.demo.models;

import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.Data;

@Data 
@Entity 
/**
 * Class for a human player
 */
public class Player {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; //< Player ID

    @Column(name="name")
    private String name; //< Player name
    
    @ManyToMany
    @JoinTable(name="campaign_id")
    private Campaign campaign; //< The campaign the player is playing in

    @ManyToMany
    @JoinTable(name="session_id")
    private Set<Session> sessions; //< All the sessions the player was in

    /**
     * Constructor for Player
     * @param name Player's name
     * @param campaign Campaign the player is in
     */
    public Player(String name, Campaign campaign) {

        if (campaign == null) {
            throw new IllegalArgumentException("La campagne ne peut pas être null.");
        }

        this.name = name;
        this.campaign = campaign;
    }

    @Override
    /**    (non-Javadoc)
     * Redefining toString method
     * @see java.lang.Object#toString()
     */
    public String toString() {
        return "Player name : " + name;
    }
}