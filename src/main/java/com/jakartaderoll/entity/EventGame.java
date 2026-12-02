package com.jakartaderoll.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
import jakarta.persistence.Table;

@Entity
@Table(name = "event_games")
public class EventGame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(length = 2000)
    private String description;

    private LocalDateTime createdAt;

    @JsonIgnore
    @ManyToOne
    private Campaign campaign;

    // Session pendant laquelle l'événement a eu lieu (peut être null).
    @ManyToOne
    private Session session;

    @ManyToMany
    @JoinTable(name = "event_game_character_games",
            joinColumns = @JoinColumn(name = "event_game_id"),
            inverseJoinColumns = @JoinColumn(name = "character_game_id"))
    private List<CharacterGame> characterGames = new ArrayList<>();

    public EventGame() {
    }

    public EventGame(String name, String description, Campaign campaign, Session session) {
        this.name = name;
        this.description = description;
        this.campaign = campaign;
        this.session = session;
    }

    // Ajoute un personnage impliqué, sans doublon.
    public void addCharacterGame(CharacterGame characterGame) {
        for (CharacterGame c : characterGames) {
            if (c.getId().equals(characterGame.getId())) {
                return;
            }
        }
        characterGames.add(characterGame);
    }

    public void removeCharacterGame(CharacterGame characterGame) {
        characterGames.removeIf(c -> c.getId().equals(characterGame.getId()));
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Campaign getCampaign() {
        return campaign;
    }

    public void setCampaign(Campaign campaign) {
        this.campaign = campaign;
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    public List<CharacterGame> getCharacterGames() {
        return characterGames;
    }
}
