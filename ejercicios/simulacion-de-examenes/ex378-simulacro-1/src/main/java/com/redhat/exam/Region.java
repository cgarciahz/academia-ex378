package com.redhat.exam;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

@Entity
public class Region extends PanacheEntity {

    public String name;
    public String country;

    @OneToMany(mappedBy = "region")
    @JsonIgnore
    public List<Park> parks;
}
