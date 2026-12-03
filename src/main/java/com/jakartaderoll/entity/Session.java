package com.jakartaderoll.entity;

import java.sql.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity 
public class Session {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //< Session ID

    @Column(name="description", length = 2000)
    private String description; //< Session description

    @Column(name="date")
    private Date date; //< Date of the session

    @JsonIgnore
    @ManyToMany(mappedBy = "sessions")
    private Set<EventGame> events = new HashSet<>(); //< All the events that happened in the session

    @ManyToMany 
    @JoinTable(
        name="session_player",
        joinColumns = @JoinColumn(name="session_id"),
        inverseJoinColumns = @JoinColumn(name="player_id")
    )
    private Set<Player> players = new HashSet<>(); //< All the player involved in a session

    @JsonIgnore
    @ManyToOne 
    @JoinColumn(name="campaign_id")
    private Campaign campaign; //< Campaign associated to this session

    /**
     * Constructor for Session
     * @param players set of players
     * @note The gamemaster should not be in the list as they are already included in the campaign attribute.
     */
    public Session(Set<Player> players) {
        for (Player player : players) {
            this.players.add(player);
        }
    }
    
    /**
     * Constructor for Session
     * @param players list of players
     * @note The gamemaster should not be in the list as they are already included in the campaign attribute.
     */
    public Session(List<Player> players) {
        for (Player player : players) {
            this.players.add(player);
        }
    }

    /**
     * Set the campaign and remove its gamemaster from the players
     * (the campaign is not known yet in the constructors, so the check is done here)
     * @param campaign campaign associated to this session
     */
    public void setCampaign(Campaign campaign) {
        this.campaign = campaign;
        if (campaign != null && this.players.remove(campaign.getGamemaster())) {
            System.out.println("List of players in argument shoudn't include the gamemaster !");
        }
    }

    /**
     * Add a player to the present players
     * @param player player to add
     */
    public void addPlayer(Player player) {
        this.players.add(player);
    }

    
}
