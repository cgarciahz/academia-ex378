package com.redhat.logistics;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

@Entity
public class Warehouse extends PanacheEntity {

    public String code;
    public String country;
}
