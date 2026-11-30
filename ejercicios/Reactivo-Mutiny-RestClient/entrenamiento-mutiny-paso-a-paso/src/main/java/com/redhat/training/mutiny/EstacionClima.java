package com.redhat.training.mutiny;

public class EstacionClima {
    public String ciudad;
    public String alertaCalor; // "NORMAL" o "ALTA"

    public EstacionClima(String ciudad) {
        this.ciudad = ciudad;
        this.alertaCalor = "NORMAL";
    }
}
