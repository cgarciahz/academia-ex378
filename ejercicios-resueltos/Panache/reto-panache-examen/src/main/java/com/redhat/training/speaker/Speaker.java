package com.redhat.training.speaker;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

// TODO: Make Speaker a JPA entity using the Panache Active Record pattern
@Entity 
public class Speaker  extends PanacheEntity{

    // TODO: Remove this String id field so it does not conflict with the Panache auto-generated ID
    //public String id;

    public String name;
    public String organization;

    // TODO: Configure a one-to-many relationship to Talk with cascade operations enabled
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    public List<Talk> talks;
}
