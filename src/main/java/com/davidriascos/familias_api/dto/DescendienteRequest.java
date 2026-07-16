package com.davidriascos.familias_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public class DescendienteRequest {

    @NotNull(message = "El id del padre es obligatorio")
    private Long padreId;

    @NotNull(message = "El id de la madre es obligatorio")
    private Long madreId;

    @NotBlank(message = "El nombre del hijo es obligatorio")
    private String nombreHijo;

    private String segundoNombreHijo;

    @NotNull(message = "La fecha de nacimiento es obligatoria : AAAA-MM-DD")
    @Past(message = "La fecha de nacimiento debe estar en el pasado : AAAA-MM-DD")
    private LocalDate fechaNacimiento;

    public Long getPadreId() { return padreId; }
    public void setPadreId(Long padreId) { this.padreId = padreId; }

    public Long getMadreId() { return madreId; }
    public void setMadreId(Long madreId) { this.madreId = madreId; }

    public String getNombreHijo() { return nombreHijo; }
    public void setNombreHijo(String nombreHijo) { this.nombreHijo = nombreHijo; }

    public String getSegundoNombreHijo() { return segundoNombreHijo; }
    public void setSegundoNombreHijo(String segundoNombreHijo) { this.segundoNombreHijo = segundoNombreHijo; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
}