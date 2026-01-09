package com.sportsvenue.booking.dto;

public class SportDto {

    private String sportCode;
    private String sportName;
    private String description;

    public SportDto() {}

    public SportDto(String sportCode, String sportName, String description) {
        this.sportCode = sportCode;
        this.sportName = sportName;
        this.description = description;
    }

    public String getSportCode() { return sportCode; }
    public void setSportCode(String sportCode) { this.sportCode = sportCode; }

    public String getSportName() { return sportName; }
    public void setSportName(String sportName) { this.sportName = sportName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}