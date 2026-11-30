package com.redhat.training.speaker;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

// TODO: Make Talk a JPA entity using the Panache Active Record pattern
@Entity 
public class Talk extends PanacheEntity{

    // TODO: Declare public fields "title" (String) and "duration" (int)
    public String title;
    public int duration;

}
