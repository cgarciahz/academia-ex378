package com.redhat.smartcity;

public class WeatherWarning {
    public String city;
    public String level;
    public String type;

    public WeatherWarning() {}

    public WeatherWarning(String city, String level, String type) {
        this.city = city;
        this.level = level;
        this.type = type;
    }
}
