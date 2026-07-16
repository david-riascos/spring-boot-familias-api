package com.davidriascos.familias_api.controller;

import com.davidriascos.familias_api.model.Progenitores;
import com.davidriascos.familias_api.model.Descendientes;
import com.davidriascos.familias_api.dto.ProgenitorRequest;
import com.davidriascos.familias_api.dto.DescendienteRequest;
import com.davidriascos.familias_api.service.FamiliaService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/familias")
public class FamiliaController {

    private final FamiliaService familiaService;

    public FamiliaController(FamiliaService familiaService) {
        this.familiaService = familiaService;
    }

    // ---------- PROGENITORES ----------

    @PostMapping("/progenitores")
    public ResponseEntity<Progenitores> crearProgenitor(@Valid @RequestBody ProgenitorRequest request) {
        Progenitores creado = familiaService.crearProgenitor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping("/progenitores")
    public List<Progenitores> listarProgenitores() {
        return familiaService.listarProgenitores();
    }

    @GetMapping("/progenitores/{id}")
    public Progenitores buscarProgenitor(@PathVariable Long id) {
        return familiaService.buscarProgenitorPorId(id);
    }

    @PutMapping("/progenitores/{id}")
    public Progenitores actualizarProgenitor(@PathVariable Long id, @Valid @RequestBody ProgenitorRequest request) {
        return familiaService.actualizarProgenitor(id, request);
    }

    @DeleteMapping("/progenitores/{id}")
    public ResponseEntity<Void> eliminarProgenitor(@PathVariable Long id) {
        familiaService.eliminarProgenitor(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- DESCENDIENTES ----------

    @PostMapping("/descendientes")
    public ResponseEntity<Descendientes> agregarHijo(@Valid @RequestBody DescendienteRequest request) {
        Descendientes creado = familiaService.agregarHijo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping("/descendientes")
    public List<Descendientes> listarDescendientes() {
        return familiaService.listarDescendientes();
    }

    @GetMapping("/descendientes/{id}")
    public Descendientes buscarDescendiente(@PathVariable Long id) {
        return familiaService.buscarDescendientePorId(id);
    }

    @PutMapping("/descendientes/{id}")
    public Descendientes actualizarDescendiente(@PathVariable Long id, @Valid @RequestBody DescendienteRequest request) {
        return familiaService.actualizarDescendiente(id, request);
    }

    @DeleteMapping("/descendientes/{id}")
    public ResponseEntity<Void> eliminarDescendiente(@PathVariable Long id) {
        familiaService.eliminarDescendiente(id);
        return ResponseEntity.noContent().build();
    }
}