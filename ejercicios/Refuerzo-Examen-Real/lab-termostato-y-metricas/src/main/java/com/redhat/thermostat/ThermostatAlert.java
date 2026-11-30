package com.redhat.thermostat;

public class ThermostatAlert {
    public String room;
    public String action;

    public ThermostatAlert() {
    }

    public ThermostatAlert(String room, String action) {
        this.room = room;
        this.action = action;
    }
}
