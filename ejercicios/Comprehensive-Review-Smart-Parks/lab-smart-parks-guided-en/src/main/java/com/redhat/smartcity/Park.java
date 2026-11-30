package com.redhat.smartcity;

import io.quarkus.hibernate.orm.panache.Panache;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

// TODO 2: Mark this class as a JPA Entity extending PanacheEntity
// Hint: @Entity and extends PanacheEntity
@Entity
public class Park extends PanacheEntity{

    public enum Status {
        CLOSED, OPEN
    }

    public String name;
    public Integer size;
    public String city;
    public Status status;
}
