package com.redhat.smartcity;

public class FlightStatus {
    public String code;
    public String gate;
    public int delayMinutes;
    public String state; // "ON_TIME", "DELAYED", "CANCELLED"

    public FlightStatus() {}

    public FlightStatus(String code, String gate, int delayMinutes, String state) {
        this.code = code;
        this.gate = gate;
        this.delayMinutes = delayMinutes;
        this.state = state;
    }
}
