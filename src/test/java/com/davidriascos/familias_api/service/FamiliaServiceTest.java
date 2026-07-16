package com.davidriascos.familias_api.service;

import com.davidriascos.familias_api.custom.exception.DescendienteNoEncontradoException;
import com.davidriascos.familias_api.custom.exception.ProgenitorNoEncontradoException;
import com.davidriascos.familias_api.dto.DescendienteRequest;
import com.davidriascos.familias_api.dto.ProgenitorRequest;
import com.davidriascos.familias_api.model.Descendientes;
import com.davidriascos.familias_api.model.Progenitores;
import com.davidriascos.familias_api.repository.DescendientesRepository;
import com.davidriascos.familias_api.repository.ProgenitoresRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FamiliaServiceTest {

    @Mock
    private ProgenitoresRepository progenitoresRepository;

    @Mock
    private DescendientesRepository descendientesRepository;

    @InjectMocks
    private FamiliaService familiaService;

    private Progenitores padre;
    private Progenitores madre;

    @BeforeEach
    void setUp() {
        // Se ejecuta ANTES de cada test -> evita repetir esta creación en cada metodo
        padre = new Progenitores("Carlos", "Andres", "Garcia", "Perez");
        madre = new Progenitores("Laura", "Beatriz", "Martinez", "Ruiz");
    }

    // ---------- PROGENITORES ----------

    @Test
    void crearProgenitor_deberiaGuardarYRetornarElProgenitor() {
        ProgenitorRequest request = new ProgenitorRequest();
        request.setPrimerNombre("Carlos");
        request.setSegundoNombre("Andres");
        request.setPrimerApellido("Garcia");
        request.setSegundoApellido("Perez");

        when(progenitoresRepository.save(any(Progenitores.class))).thenReturn(padre);

        Progenitores resultado = familiaService.crearProgenitor(request);

        assertEquals("Carlos", resultado.getPrimerNombre());
        assertEquals("Garcia", resultado.getPrimerApellido());
        verify(progenitoresRepository, times(1)).save(any(Progenitores.class));
    }

    @Test
    void listarProgenitores_deberiaRetornarTodosLosProgenitores() {
        when(progenitoresRepository.findAll()).thenReturn(List.of(padre, madre));

        List<Progenitores> resultado = familiaService.listarProgenitores();

        assertEquals(2, resultado.size());
        verify(progenitoresRepository, times(1)).findAll();
    }

    @Test
    void buscarProgenitorPorId_cuandoExiste_deberiaRetornarlo() {
        when(progenitoresRepository.findById(1L)).thenReturn(Optional.of(padre));

        Progenitores resultado = familiaService.buscarProgenitorPorId(1L);

        assertEquals("Carlos", resultado.getPrimerNombre());
    }

    @Test
    void buscarProgenitorPorId_cuandoNoExiste_deberiaLanzarExcepcion() {
        when(progenitoresRepository.findById(999L)).thenReturn(Optional.empty());

        ProgenitorNoEncontradoException excepcion = assertThrows(
                ProgenitorNoEncontradoException.class,
                () -> familiaService.buscarProgenitorPorId(999L)
        );

        assertTrue(excepcion.getMessage().contains("999"));
    }

    @Test
    void actualizarProgenitor_cuandoExiste_deberiaActualizarLosDatos() {
        ProgenitorRequest request = new ProgenitorRequest();
        request.setPrimerNombre("Carlos Actualizado");
        request.setSegundoNombre("Andres");
        request.setPrimerApellido("Garcia");
        request.setSegundoApellido("Perez");

        when(progenitoresRepository.findById(1L)).thenReturn(Optional.of(padre));
        when(progenitoresRepository.save(any(Progenitores.class))).thenReturn(padre);

        Progenitores resultado = familiaService.actualizarProgenitor(1L, request);

        assertEquals("Carlos Actualizado", resultado.getPrimerNombre());
        verify(progenitoresRepository, times(1)).save(padre);
    }

    @Test
    void eliminarProgenitor_cuandoExiste_deberiaLlamarDelete() {
        when(progenitoresRepository.findById(1L)).thenReturn(Optional.of(padre));

        familiaService.eliminarProgenitor(1L);

        verify(progenitoresRepository, times(1)).delete(padre);
    }

    @Test
    void eliminarProgenitor_cuandoNoExiste_deberiaLanzarExcepcionYNoLlamarDelete() {
        when(progenitoresRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ProgenitorNoEncontradoException.class, () ->
                familiaService.eliminarProgenitor(999L)
        );

        verify(progenitoresRepository, never()).delete(any());
    }

    // ---------- DESCENDIENTES ----------

    @Test
    void agregarHijo_deberiaConstruirApellidosDelPadreYMadre() {
        DescendienteRequest request = new DescendienteRequest();
        request.setPadreId(1L);
        request.setMadreId(2L);
        request.setNombreHijo("Juan");
        request.setSegundoNombreHijo("David");
        request.setFechaNacimiento(LocalDate.of(2015, 3, 20));

        when(progenitoresRepository.findById(1L)).thenReturn(Optional.of(padre));
        when(progenitoresRepository.findById(2L)).thenReturn(Optional.of(madre));
        when(descendientesRepository.save(any(Descendientes.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0)); // retorna el mismo objeto que se guardó

        Descendientes resultado = familiaService.agregarHijo(request);

        assertEquals("Juan", resultado.getPrimerNombre());
        assertEquals("Garcia", resultado.getPrimerApellido());  // heredado del padre
        assertEquals("Ruiz", resultado.getSegundoApellido());   // heredado de la madre
    }

    @Test
    void agregarHijo_cuandoPadreNoExiste_deberiaLanzarExcepcion() {
        DescendienteRequest request = new DescendienteRequest();
        request.setPadreId(999L);
        request.setMadreId(2L);
        request.setNombreHijo("Juan");
        request.setFechaNacimiento(LocalDate.of(2015, 3, 20));

        when(progenitoresRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ProgenitorNoEncontradoException.class, () ->
                familiaService.agregarHijo(request)
        );

        verify(descendientesRepository, never()).save(any());
    }

    @Test
    void listarDescendientes_deberiaRetornarTodos() {
        Descendientes hijo = new Descendientes("Juan", "David", LocalDate.of(2015, 3, 20), padre, madre);
        when(descendientesRepository.findAll()).thenReturn(List.of(hijo));

        List<Descendientes> resultado = familiaService.listarDescendientes();

        assertEquals(1, resultado.size());
    }

    @Test
    void buscarDescendientePorId_cuandoNoExiste_deberiaLanzarExcepcion() {
        when(descendientesRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(DescendienteNoEncontradoException.class, () ->
                familiaService.buscarDescendientePorId(999L)
        );
    }

    @Test
    void eliminarDescendiente_cuandoExiste_deberiaLlamarDelete() {
        Descendientes hijo = new Descendientes("Juan", "David", LocalDate.of(2015, 3, 20), padre, madre);
        when(descendientesRepository.findById(1L)).thenReturn(Optional.of(hijo));

        familiaService.eliminarDescendiente(1L);

        verify(descendientesRepository, times(1)).delete(hijo);
    }
}