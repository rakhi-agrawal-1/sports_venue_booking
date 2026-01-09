package com.sportsvenue.booking.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "sports")
public class Sport {

    @Id
    @Column(name = "sport_code")
    private String sportCode;

    @Column(name = "sport_name", nullable = false)
    private String sportName;

    @Column(name = "description")
    private String description;

    public Sport() {}

    public Sport(String sportCode, String sportName, String description) {
        this.sportCode = sportCode;
        this.sportName = sportName;
        this.description = description;
    }

    public Sport(String sportCode, String sportName) {
        this.sportCode = sportCode;
        this.sportName = sportName;
    }

    public String getSportCode() { return sportCode; }
    public void setSportCode(String sportCode) { this.sportCode = sportCode; }

    public String getSportName() { return sportName; }
    public void setSportName(String sportName) { this.sportName = sportName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}