package com.jakartaderoll.entity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import lombok.Data;

@Data 
@Entity 
/**
 * Class for a Campaign
 */
public class Campaign {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; //< Campaign ID

    @Column 
    private String name; //< Campaign name

    @ManyToOne 
    @JoinColumn(name="player_id") 
    private Player gamemaster; //< Campaign gamemaster

    @Column 
    private String description; //< Campaign description

    @ManyToMany 
    @JoinTable(
        name = "campaign_player",
        joinColumns = @JoinColumn(name="campaign_id"),
        inverseJoinColumns = @JoinColumn(name="player_id")
    )
    private Set<Player> players; //< All the players in the campaign

    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL)
    private List<Session> sessions;

    @OneToMany(mappedBy = "campaign")
    private Set<CharacterGame> characters;

    /**
     * Constructor for the campaign
     * @param gamemaster gamemaster of the campaign
     * @param name name of the campaign
     */
    public Campaign(Player gamemaster, String name) {

        if (gamemaster == null) {
            throw new IllegalArgumentException("Le gamemaster ne peut pas être null.");
        }

        this.gamemaster = gamemaster;
        this.name = name;
        this.description = "";
    }

    /**
     * Adds a player to the campaign
     * @param player player to add
     */
    public void addPlayer(Player player) {
        if(!player.equals(this.gamemaster)){
            this.players.add(player);
        }
    }

    /**
     * Adds 1 or more players to the campaign
     * @param players players to add
     */
    public void addPlayers(List<Player> players) {
        for(Player player : players){
            addPlayer(player);
        }
    }

    /**
     * Adds 1 or more players to the campaign
     * @param players players to add
     */
    public void addPlayers(Set<Player> players) {
        for(Player player : players){
            addPlayer(player);
        }
    }

    /**
     * Returns all the player except the gamemaster
     * @return set of players
     */
    public Set<Player> getPlayers() {
        Set<Player> playersToReturn = new HashSet<>();

        for (Player player : players) {
            if (!player.equals(gamemaster)) {
                playersToReturn.add(player);
            }
        }
        return playersToReturn;
    }

    @Override
    /**    (non-Javadoc)
     * Redefining toString method
     * @see java.lang.Object#toString()
     */
    public String toString() {
        String str = "";

        str += name + "\n";
        str += "Gamemaster : " + gamemaster.getName() + "\n\n";
        str += "List of players:\n";

        for (Player player : players) {
            if (!player.equals(gamemaster)) {
                str += "- " + player.getName() + "\n";
            }
        }

        str += "\nDescription:\n" + description;
        

        return str;
    }
}
