package com.redhat.training.planas;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

@Entity
public class RegistroEvento extends PanacheEntity {
    public String codigo;
    public String texto;

    public RegistroEvento() {}

    public RegistroEvento(String codigo, String texto) {
        this.codigo = codigo;
        this.texto = texto;
    }
}
