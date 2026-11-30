package com.redhat.clinic;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

@Entity
public class Department extends PanacheEntity {

    public String code;
    public String wing;
}
