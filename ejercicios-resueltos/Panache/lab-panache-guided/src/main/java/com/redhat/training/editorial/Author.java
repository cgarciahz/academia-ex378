package com.redhat.training.editorial;

import java.util.List;

import org.hibernate.engine.internal.Cascade;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;

// TODO 2: Convierte Author en una entidad JPA de Panache:
// - Anota la clase con @Entity
// - Haz que la clase extienda de PanacheEntity
@Entity 
public class Author  extends PanacheEntity{

    // TODO 2.1: ¡TRAMPA CLÁSICA DEL EXAMEN!
    // PanacheEntity ya incluye "public Long id;" autogenerado.
    // ELIMINA o comenta la siguiente línea "public String id;" para no chocar con PanacheEntity:
    //public String id;

    public String name;
    public String department;

    // TODO 2.2: Anota la lista "articles" con una relación uno-a-muchos en cascada:
    // - @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    public List<Article> articles;
}
