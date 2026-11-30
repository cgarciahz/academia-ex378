package com.redhat.smartcity;

public class Park {
    public Long id;
    public String name;
    public String city;
    public String status; // "OPEN" o "CLOSED"

    public Park() {}

    public Park(Long id, String name, String city, String status) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.status = status;
    }
}
