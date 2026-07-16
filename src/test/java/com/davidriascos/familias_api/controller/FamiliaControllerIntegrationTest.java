package com.davidriascos.familias_api.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FamiliaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void crearProgenitor_conDatosValidos_deberiaRetornar201() throws Exception {
        String json = """
            {
                "primerNombre": "Carlos",
                "segundoNombre": "Andres",
                "primerApellido": "Garcia",
                "segundoApellido": "Perez"
            }
            """;

        mockMvc.perform(post("/api/familias/progenitores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.primerNombre").value("Carlos"))
                .andExpect(jsonPath("$.primerApellido").value("Garcia"))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void crearProgenitor_conNombreVacio_deberiaRetornar400() throws Exception {
        String json = """
            {
                "primerNombre": "",
                "primerApellido": "Garcia",
                "segundoApellido": "Perez"
            }
            """;

        mockMvc.perform(post("/api/familias/progenitores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.primerNombre").value("El primer nombre es obligatorio"));
    }

    @Test
    void buscarProgenitor_queNoExiste_deberiaRetornar404() throws Exception {
        mockMvc.perform(get("/api/familias/progenitores/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Progenitor con ID: 999999, No encontrado"));
    }

    @Test
    void flujoCompleto_crearPadreMadreEHijo_deberiaConstruirApellidosCorrectos() throws Exception {
        String padreJson = """
            {"primerNombre": "Carlos", "primerApellido": "Garcia", "segundoApellido": "Perez"}
            """;

        String padreRespuesta = mockMvc.perform(post("/api/familias/progenitores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(padreJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long padreId = extraerId(padreRespuesta);

        String madreJson = """
            {"primerNombre": "Laura", "primerApellido": "Martinez", "segundoApellido": "Ruiz"}
            """;

        String madreRespuesta = mockMvc.perform(post("/api/familias/progenitores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(madreJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long madreId = extraerId(madreRespuesta);

        String hijoJson = """
            {
                "padreId": %d,
                "madreId": %d,
                "nombreHijo": "Juan",
                "fechaNacimiento": "2015-03-20"
            }
            """.formatted(padreId, madreId);

        mockMvc.perform(post("/api/familias/descendientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(hijoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.primerNombre").value("Juan"))
                .andExpect(jsonPath("$.primerApellido").value("Garcia"))
                .andExpect(jsonPath("$.segundoApellido").value("Ruiz"));
    }

    // Extrae el "id" de un JSON de respuesta sin depender de ninguna librería externa
    private Long extraerId(String json) {
        String marca = "\"id\":";
        int inicio = json.indexOf(marca) + marca.length();
        int fin = json.indexOf(",", inicio);
        if (fin == -1) fin = json.indexOf("}", inicio);
        return Long.parseLong(json.substring(inicio, fin).trim());
    }
}