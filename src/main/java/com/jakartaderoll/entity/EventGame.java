package com.jakartaderoll.entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OrderBy;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity 
/**
 * Class for ingame events
 */
public class EventGame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //< Event ID

    @Column(name = "name")
    private String name; //< Event name

    @Column(name="description", columnDefinition = "TEXT")
    private String description; //< Event Description

    @JsonIgnore
    @ManyToOne  
    @JoinColumn(name="campaign_id")
    private Campaign campaign; //< Campaign associated to the event

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name="event_id")
    private Set<EventGame> events = new HashSet<>(); //< Potential subevents to this event

    @ManyToMany
    @JoinTable(
        name = "event_character",
        joinColumns = @JoinColumn(name="event_id"),
        inverseJoinColumns = @JoinColumn(name="character_game_id")
    )
    @OrderBy("id")
    private Set<CharacterGame> characters = new LinkedHashSet<>(); //< Characters involved with this event

    @ManyToMany
    @JoinTable(
        name = "event_session",
        joinColumns = @JoinColumn(name="event_id"),
        inverseJoinColumns = @JoinColumn(name="session_id")
    )
    private Set<Session> sessions = new HashSet<>(); //< Sessions where this event appeared
    
    /**
     * Constructor for Event
     * @param name event name
     * @param campaign campaign associated
     */
    public EventGame(String name, Campaign campaign) {
        this.name = name;
        this.campaign = campaign;
    }

    /**
     * Add a session to the set of sessions
     * @param session session to add
     */
    public void addSession(Session session) {
        this.sessions.add(session);
    }

    /**
     * Add a list of characters to the set of characters involved in the event
     * @param characters characters involved
     */
    public void addChars(List<CharacterGame> characters) {
        for (CharacterGame character : characters) {
            this.characters.add(character);
        }
    }

    /**
     * Add a set of characters to the set of characters involved in the event
     * @param characters characters involved
     */
    public void addChars(Set<CharacterGame> characters) {
        for (CharacterGame characterGame : characters) {
            this.characters.add(characterGame);
        }
    }

    /**
     * Add a character to the set of characters involved in the event
     * @param character character involved
     */
    public void addChars(CharacterGame character) {
        this.characters.add(character);
    }

    /**
     * Add a subevent to this event
     * @param name name of the event
     * 
     * The event is created in the method then added to the set of subevents
     */
    public void addEventGame(String name) {
        this.events.add(new EventGame(name, this.campaign));
    }

    /**
     * Returns all the characters involved in the event
     * @return Set of characters involved in the event
     */
    public Set<CharacterGame> getInvolved() {
        return this.characters;
    }

    /**    (non-Javadoc)
     * Redefining the toString method
     * @see java.lang.Object#toString()
     */
    @Override 
    public String toString() {
        String str = "";
        ArrayList<CharacterGame> tmp = new ArrayList<>();

        str += "Event : " + this.name + "\n\nPlayed characters:\n";

        for (CharacterGame character : this.characters) {
            if (!character.getPlayer().equals(this.campaign.getGamemaster())) {
                str += "- " + character.getName() + "\n";
            } else {
                tmp.add(character);
            }
        }

        str += "\nNon playable characters:\n";

        for (CharacterGame character : tmp) {
            str += "- " + character.getName() + "\n";
        }

        str += "\nDescription:\n" + this.description;

        return str;
    }

}
