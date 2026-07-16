package com.davidriascos.familias_api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "progenitores")
public class Progenitores extends Persona{

    protected Progenitores(){

    }

    public Progenitores(String primerNombre, String segundoNombre, String primerApellido, String segundoApellido) {
        super(primerNombre, segundoNombre, primerApellido, segundoApellido);
    }

}
