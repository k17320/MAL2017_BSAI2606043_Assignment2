package com.example.sharedoffice.model;

public class Room {
    public final long id;
    public final String name;
    public final int seats;
    public final String type; // MEETING or SEMINAR

    public Room(long id, String name, int seats, String type) {
        this.id = id;
        this.name = name;
        this.seats = seats;
        this.type = type;
    }
}
