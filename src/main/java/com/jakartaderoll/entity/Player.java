package com.jakartaderoll.entity;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity 
/**
 * Class for a human player
 */
public class Player {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //< Player ID

    @Column(name="name", nullable = false, unique = true)
    private String name; //< Player name
    
    @Column(nullable = false, unique = true)
    private String email; //< Player email (login)

    @JsonIgnore
    @Column(nullable = false)
    private String password; //< BCrypt hash, never sent in the JSON

    @JsonIgnore
    @ManyToMany(mappedBy = "players")
    private Set<Campaign> campaigns = new HashSet<>(); //< The campaigns the player is playing in

    @JsonIgnore
    @ManyToMany(mappedBy = "players")
    private Set<Session> sessions = new HashSet<>(); //< All the sessions the player was in

    @JsonIgnore
    @OneToMany(mappedBy = "player")
    private Set<CharacterGame> characters = new HashSet<>();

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
        this.campaigns.add(campaign);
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