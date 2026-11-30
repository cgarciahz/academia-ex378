package com.redhat.training.mutiny;

public class Producto {
    public Long id;
    public String nombre;
    public double precio;
    public String estado;

    public Producto() {}

    public Producto(Long id, String nombre, double precio, String estado) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.estado = estado;
    }
}
