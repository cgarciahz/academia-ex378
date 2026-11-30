package com.redhat.training.speaker;

import java.util.List;

// TODO 3: Anota la clase como una entidad JPA y haz que extienda de PanacheEntity
public class Speaker {

    // TODO 4: Elimina el campo "public String id;" para usar el ID numérico autogenerado de PanacheEntity
    public String id;

    public String name;
    public String organization;

    // TODO 5: Anota la lista "talks" con una relación uno-a-muchos activando operaciones en cascada (CascadeType.ALL)
    public List<Talk> talks;
}
