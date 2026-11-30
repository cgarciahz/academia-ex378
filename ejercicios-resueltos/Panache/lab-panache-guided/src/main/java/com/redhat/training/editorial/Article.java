package com.redhat.training.editorial;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

// TODO 1: Convierte Article en una entidad JPA de Panache:
// - Anota la clase con @Entity
// - Haz que la clase extienda de PanacheEntity
@Entity 
public class Article extends PanacheEntity{

    // TODO 1.1: Declara dos campos públicos:
    // - public String title;
    // - public int readingTimeMinutes;

    public String title;
    public int readingTimeMinutes;


}
