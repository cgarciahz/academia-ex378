package com.redhat.thermostat;

public class TemperatureReading {
    public String room;
    public double celsius;

    public TemperatureReading() {
    }

    public TemperatureReading(String room, double celsius) {
        this.room = room;
        this.celsius = celsius;
    }
}
