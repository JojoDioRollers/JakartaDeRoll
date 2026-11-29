package com.jakartaderoll.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "campaigns")
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(length = 2000)
    private String description;

    // Le créateur de la campagne (R2). Il n'est PAS dans la liste players.
    @ManyToOne
    private Player gameMaster;

    @ManyToMany
    @JoinTable(name = "campaign_players",
            joinColumns = @JoinColumn(name = "campaign_id"),
            inverseJoinColumns = @JoinColumn(name = "player_id"))
    private List<Player> players = new ArrayList<>();

    public Campaign() {
    }

    public Campaign(String name, String description, Player gameMaster) {
        this.name = name;
        this.description = description;
        this.gameMaster = gameMaster;
    }

    // Ajoute un joueur, sauf s'il est déjà membre (ce qui exclut aussi le Game Master).
    public void addPlayer(Player player) {
        if (!isMember(player)) {
            players.add(player);
        }
    }

    public void removePlayer(Player player) {
        players.removeIf(p -> p.getId().equals(player.getId()));
    }

    public boolean isGameMaster(Player player) {
        return gameMaster.getId().equals(player.getId());
    }

    // Membre = Game Master ou joueur inscrit dans la campagne.
    public boolean isMember(Player player) {
        if (isGameMaster(player)) {
            return true;
        }
        for (Player p : players) {
            if (p.getId().equals(player.getId())) {
                return true;
            }
        }
        return false;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Player getGameMaster() {
        return gameMaster;
    }

    public void setGameMaster(Player gameMaster) {
        this.gameMaster = gameMaster;
    }

    public List<Player> getPlayers() {
        return players;
    }
}
