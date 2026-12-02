package com.jakartaderoll.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "character_games")
public class CharacterGame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    @Column(length = 2000)
    private String notes;

    // true quand le propriétaire est le Game Master de la campagne (R6).
    private boolean npc;

    @ManyToOne
    private Player owner;

    @JsonIgnore
    @ManyToOne
    private Campaign campaign;

    // La fiche est créée et supprimée avec le personnage (R7).
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private CharacterSheet sheet;

    public CharacterGame() {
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

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isNpc() {
        return npc;
    }

    public void setNpc(boolean npc) {
        this.npc = npc;
    }

    public Player getOwner() {
        return owner;
    }

    public void setOwner(Player owner) {
        this.owner = owner;
    }

    public Campaign getCampaign() {
        return campaign;
    }

    public void setCampaign(Campaign campaign) {
        this.campaign = campaign;
    }

    public CharacterSheet getSheet() {
        return sheet;
    }

    public void setSheet(CharacterSheet sheet) {
        this.sheet = sheet;
    }
}
