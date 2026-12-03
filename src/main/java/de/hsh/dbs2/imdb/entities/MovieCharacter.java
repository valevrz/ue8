package de.hsh.dbs2.imdb.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "moviecharacter")
public class MovieCharacter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int movCharID;

    @Column(name = "character_name")
    private String character;

    private String alias;

    private int position;

    @ManyToOne
    @JoinColumn(name = "movieID", nullable = false)
    private Movie movie;

    @ManyToOne
    @JoinColumn(name = "personID", nullable = false)
    private Person person;

    public MovieCharacter() {
    }

    public MovieCharacter(String character, String alias, int position, Movie movie, Person person) {
        this.character = character;
        this.alias = alias;
        this.position = position;
        this.movie = movie;
        this.person = person;
    }

    public int getMovCharID() {
        return movCharID;
    }

    public void setMovCharID(int movCharID) {
        this.movCharID = movCharID;
    }

    public String getCharacter() {
        return character;
    }

    public void setCharacter(String character) {
        this.character = character;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public Person getPerson() {
        return person;
    }

    public void setPerson(Person person) {
        this.person = person;
    }
}