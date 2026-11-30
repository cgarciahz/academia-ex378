package com.redhat.exam;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

// TODO 2: Convert this class into a real Panache Active Record Entity.
// - Remove FakePanacheEntity and extend PanacheEntity
// - Add @Entity
// - Keep public fields: name, city, status
// - Implement Panache query methods:
//   * findByCity(String city) -> list("city", city)
//   * findOpenParks() -> list("status", "OPEN")
@Entity 
public class Park extends PanacheEntity {

    public String name;
    public String city;
    public String status;

    // TODO 2b: Map this association with @ManyToOne
    @ManyToOne
    public Region region;

    public static List<Park> findByCity(String city) {
        return Park.find("city", city).list();
    }

    public static List<Park> findOpenParks() {
        return Park.find("status", "OPEN").list();
    }

    // TODO 2c: Query parks by associated Region name (e.g. list("region.name", regionName))
    public static List<Park> findByRegionName(String regionName) {
        return Park.find("region.name", regionName).list();
    }
}
