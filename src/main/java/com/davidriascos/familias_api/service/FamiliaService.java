package com.davidriascos.familias_api.service;

import com.davidriascos.familias_api.model.Progenitores;
import com.davidriascos.familias_api.model.Descendientes;
import com.davidriascos.familias_api.repository.ProgenitoresRepository;
import com.davidriascos.familias_api.repository.DescendientesRepository;
import com.davidriascos.familias_api.dto.ProgenitorRequest;
import com.davidriascos.familias_api.dto.DescendienteRequest;
import com.davidriascos.familias_api.custom.exception.ProgenitorNoEncontradoException;
import com.davidriascos.familias_api.custom.exception.DescendienteNoEncontradoException;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FamiliaService {

    private final ProgenitoresRepository progenitoresRepository;
    private final DescendientesRepository descendientesRepository;

    public FamiliaService(ProgenitoresRepository progenitoresRepository, DescendientesRepository descendientesRepository) {
        this.progenitoresRepository = progenitoresRepository;
        this.descendientesRepository = descendientesRepository;
    }

    // ---------- PROGENITORES ----------

    public Progenitores crearProgenitor(ProgenitorRequest request) {
        Progenitores progenitor = new Progenitores(
                request.getPrimerNombre(),
                request.getSegundoNombre(),
                request.getPrimerApellido(),
                request.getSegundoApellido()
        );
        return progenitoresRepository.save(progenitor);
    }

    public List<Progenitores> listarProgenitores() {
        return progenitoresRepository.findAll();
    }

    public Progenitores buscarProgenitorPorId(Long id) {
        return progenitoresRepository.findById(id)
                .orElseThrow(() -> new ProgenitorNoEncontradoException(id));
    }

    public Progenitores actualizarProgenitor(Long id, ProgenitorRequest request) {
        Progenitores progenitor = buscarProgenitorPorId(id); // valida que exista
        progenitor.setPrimerNombre(request.getPrimerNombre());
        progenitor.setSegundoNombre(request.getSegundoNombre());
        progenitor.setPrimerApellido(request.getPrimerApellido());
        progenitor.setSegundoApellido(request.getSegundoApellido());

        return progenitoresRepository.save(progenitor);
    }

    public void eliminarProgenitor(Long id) {
        Progenitores progenitor = buscarProgenitorPorId(id); // valida que exista antes de borrar
        progenitoresRepository.delete(progenitor);
    }

    // ---------- DESCENDIENTES ----------

    public Descendientes agregarHijo(DescendienteRequest request) {
        Progenitores padre = buscarProgenitorPorId(request.getPadreId());
        Progenitores madre = buscarProgenitorPorId(request.getMadreId());

        Descendientes hijo = new Descendientes(
                request.getNombreHijo(),
                request.getSegundoNombreHijo(),
                request.getFechaNacimiento(),
                padre,
                madre
        );
        return descendientesRepository.save(hijo);
    }

    public List<Descendientes> listarDescendientes() {
        return descendientesRepository.findAll();
    }

    public Descendientes buscarDescendientePorId(Long id) {
        return descendientesRepository.findById(id)
                .orElseThrow(() -> new DescendienteNoEncontradoException(id));
    }

    public Descendientes actualizarDescendiente(Long id, DescendienteRequest request) {
        Descendientes descendiente = buscarDescendientePorId(id); // valida que exista

        Progenitores padre = buscarProgenitorPorId(request.getPadreId());
        Progenitores madre = buscarProgenitorPorId(request.getMadreId());

        descendiente.setPrimerNombre(request.getNombreHijo());
        descendiente.setSegundoNombre(request.getSegundoNombreHijo());
        descendiente.setPrimerApellido(padre.getPrimerApellido());
        descendiente.setSegundoApellido(madre.getSegundoApellido());
        descendiente.setFechaNacimiento(request.getFechaNacimiento());
        descendiente.setPadre(padre);
        descendiente.setMadre(madre);

        return descendientesRepository.save(descendiente);
    }

    public void eliminarDescendiente(Long id) {
        Descendientes descendiente = buscarDescendientePorId(id);
        descendientesRepository.delete(descendiente);
    }
}