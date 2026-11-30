package com.redhat.smartcity;

public class WeatherWarning {
    public String city;
    public String level; // "Red", "Orange", "Green"
    public String type;  // "Storm", "Sunny"

    public WeatherWarning() {}

    public WeatherWarning(String city, String level, String type) {
        this.city = city;
        this.level = level;
        this.type = type;
    }
}
