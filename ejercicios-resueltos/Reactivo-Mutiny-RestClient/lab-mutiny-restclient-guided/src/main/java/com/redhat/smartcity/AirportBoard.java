package com.redhat.smartcity;

public class AirportBoard {
    public String city;
    public int delayedCount;
    public boolean alertActive;

    public AirportBoard() {}

    public AirportBoard(String city, int delayedCount, boolean alertActive) {
        this.city = city;
        this.delayedCount = delayedCount;
        this.alertActive = alertActive;
    }

    
}
