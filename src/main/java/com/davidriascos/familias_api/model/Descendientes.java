package com.davidriascos.familias_api.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "descendientes")
public class Descendientes extends Persona {

    @Column(name = "fecha_nacimiento", nullable = false)
    protected LocalDate fechaNacimiento;

    @ManyToOne
    @JoinColumn(name = "padre_id")
    protected Progenitores padre;

    @ManyToOne
    @JoinColumn(name = "madre_id")
    protected Progenitores madre;

    protected Descendientes() {
    }

    public Descendientes(String primerNombre, String segundoNombre, LocalDate fechaNacimiento,
                         Progenitores padre, Progenitores madre) {
        super(primerNombre, segundoNombre, padre.getPrimerApellido(), madre.getSegundoApellido());
        this.fechaNacimiento = fechaNacimiento;
        this.padre = padre;
        this.madre = madre;
    }

    public Progenitores getPadre() {
        return padre;
    }

    public void setPadre(Progenitores padre) {
        this.padre = padre;
    }

    public Progenitores getMadre() {
        return madre;
    }

    public void setMadre(Progenitores madre) {
        this.madre = madre;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }
}