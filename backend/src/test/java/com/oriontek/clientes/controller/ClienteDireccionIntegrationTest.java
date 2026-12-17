package com.oriontek.clientes.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oriontek.clientes.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ClienteDireccionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClienteRepository clienteRepository;

    @BeforeEach
    void limpiarBaseDeDatos() {
        clienteRepository.deleteAll();
    }

    @Test
    void flujoCompletoClientesYMultiplesDireccionesCQRS() throws Exception {
        String crearClienteJson = """
                {
                  "nombre": "Laura",
                  "apellido": "Martínez",
                  "documentoIdentidad": "001-5556667-8",
                  "correo": "laura.martinez@oriontek.do",
                  "telefono": "8095558899",
                  "activo": true,
                  "direcciones": [
                    {
                      "tipo": "RESIDENCIAL",
                      "calle": "Av. Sarasota",
                      "numero": "42",
                      "sector": "Bella Vista",
                      "ciudad": "Santo Domingo",
                      "provincia": "Distrito Nacional",
                      "codigoPostal": "10111",
                      "pais": "República Dominicana",
                      "referencia": "Edificio Mirador",
                      "principal": true
                    },
                    {
                      "tipo": "OFICINA",
                      "calle": "Av. 27 de Febrero",
                      "numero": "310",
                      "sector": "Evaristo Morales",
                      "ciudad": "Santo Domingo",
                      "provincia": "Distrito Nacional",
                      "codigoPostal": "10130",
                      "pais": "República Dominicana",
                      "referencia": "Piso 5",
                      "principal": false
                    }
                  ]
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(crearClienteJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre", is("Laura")))
                .andExpect(jsonPath("$.direcciones", hasSize(2)))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long clienteId = createdNode.get("id").asLong();
        long dir1Id = createdNode.get("direcciones").get(0).get("id").asLong();
        long dir2Id = createdNode.get("direcciones").get(1).get("id").asLong();

        // Listar clientes con búsqueda
        mockMvc.perform(get("/api/clientes")
                        .param("search", "Laura")
                        .param("soloActivos", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].totalDirecciones", is(2)));

        // Agregar una tercera dirección
        String terceraDireccionJson = """
                {
                  "tipo": "ENTREGA",
                  "calle": "Calle El Conde",
                  "numero": "15",
                  "sector": "Zona Colonial",
                  "ciudad": "Santo Domingo",
                  "provincia": "Distrito Nacional",
                  "codigoPostal": "10210",
                  "pais": "República Dominicana",
                  "referencia": "Almacén central",
                  "principal": true
                }
                """;

        MvcResult dirResult = mockMvc.perform(post("/api/clientes/{clienteId}/direcciones", clienteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(terceraDireccionJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.principal", is(true)))
                .andReturn();

        long dir3Id = objectMapper.readTree(dirResult.getResponse().getContentAsString()).get("id").asLong();

        // Verificar que el GET individual de la dirección recién creada funciona (consistente con Location)
        mockMvc.perform(get("/api/clientes/{clienteId}/direcciones/{direccionId}", clienteId, dir3Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) dir3Id)))
                .andExpect(jsonPath("$.tipo", is("ENTREGA")));

        // Verificar que hay 3 direcciones y solo la tercera es principal
        mockMvc.perform(get("/api/clientes/{clienteId}/direcciones", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].id", is((int) dir3Id)))
                .andExpect(jsonPath("$[0].principal", is(true)));

        // Cambiar principal hacia dir2
        mockMvc.perform(patch("/api/clientes/{clienteId}/direcciones/{direccionId}/principal", clienteId, dir2Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.principal", is(true)));

        // Actualizar dirección 1
        String actualizarDirJson = """
                {
                  "tipo": "FACTURACION",
                  "calle": "Av. Sarasota",
                  "numero": "42-A",
                  "sector": "Bella Vista",
                  "ciudad": "Santo Domingo",
                  "provincia": "Distrito Nacional",
                  "codigoPostal": "10111",
                  "pais": "República Dominicana",
                  "referencia": "Torre A",
                  "principal": false
                }
                """;
        mockMvc.perform(put("/api/clientes/{clienteId}/direcciones/{direccionId}", clienteId, dir1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(actualizarDirJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo", is("FACTURACION")))
                .andExpect(jsonPath("$.numero", is("42-A")));

        // Eliminar la dirección principal (dir2) y validar que otra pasa a ser principal
        mockMvc.perform(delete("/api/clientes/{clienteId}/direcciones/{direccionId}", clienteId, dir2Id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/clientes/{clienteId}/direcciones", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].principal", is(true)));

        // Actualizar cliente
        String actualizarClienteJson = """
                {
                  "nombre": "Laura Carolina",
                  "apellido": "Martínez",
                  "documentoIdentidad": "001-5556667-8",
                  "correo": "laura.martinez@oriontek.do",
                  "telefono": "8095559900",
                  "activo": true
                }
                """;
        mockMvc.perform(put("/api/clientes/{clienteId}", clienteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(actualizarClienteJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Laura Carolina")));

        // Eliminar cliente
        mockMvc.perform(delete("/api/clientes/{clienteId}", clienteId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/clientes/{clienteId}", clienteId))
                .andExpect(status().isNotFound());
    }

    @Test
    void telefonoConGuionesOLetrasDevuelveErrorDeValidacion() throws Exception {
        String plantilla = """
                {
                  "nombre": "Ana",
                  "apellido": "Pérez",
                  "documentoIdentidad": "001-1000000-1",
                  "correo": "ana@oriontek.do",
                  "telefono": "%s"
                }
                """;
        for (String invalido : new String[]{"809-555-1000", "809 555 1000", "(809)5551000", "80955510ab", "123"}) {
            mockMvc.perform(post("/api/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(plantilla.formatted(invalido)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.telefono",
                            is("El teléfono solo puede contener números, sin guiones ni espacios (entre 7 y 15 dígitos)")));
        }

        MvcResult creado = mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(plantilla.formatted("8095551000")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.telefono", is("8095551000")))
                .andReturn();
        long id = objectMapper.readTree(creado.getResponse().getContentAsString()).get("id").asLong();

        // Al editar también se rechaza un teléfono con guiones
        mockMvc.perform(put("/api/clientes/{clienteId}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(plantilla.formatted("809-555-1000")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.telefono").exists());
    }

    @Test
    void telefonoRepetidoEnOtroClienteDevuelveConflicto() throws Exception {
        String anaJson = """
                {
                  "nombre": "Ana",
                  "apellido": "Pérez",
                  "documentoIdentidad": "001-1000000-1",
                  "correo": "ana@oriontek.do",
                  "telefono": "8095551000"
                }
                """;
        MvcResult anaResult = mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(anaJson))
                .andExpect(status().isCreated())
                .andReturn();
        long anaId = objectMapper.readTree(anaResult.getResponse().getContentAsString()).get("id").asLong();

        // Crear otro cliente con el mismo teléfono (con espacios) -> 409
        String luisMismoTelefono = """
                {
                  "nombre": "Luis",
                  "apellido": "Gómez",
                  "documentoIdentidad": "001-2000000-2",
                  "correo": "luis@oriontek.do",
                  "telefono": "  8095551000  "
                }
                """;
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(luisMismoTelefono))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", is("Ya existe un cliente registrado con el teléfono: 8095551000")))
                .andExpect(jsonPath("$.fieldErrors.telefono").exists());

        // Con un teléfono distinto sí se crea
        String luisJson = luisMismoTelefono.replace("8095551000", "8095552000");
        MvcResult luisResult = mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(luisJson))
                .andExpect(status().isCreated())
                .andReturn();
        long luisId = objectMapper.readTree(luisResult.getResponse().getContentAsString()).get("id").asLong();

        // Editar a Luis poniéndole el teléfono de Ana -> 409
        mockMvc.perform(put("/api/clientes/{clienteId}", luisId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(luisMismoTelefono))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", is("Otro cliente ya utiliza el teléfono: 8095551000")))
                .andExpect(jsonPath("$.fieldErrors.telefono").exists());

        // Editar a Ana conservando su propio teléfono -> 200
        mockMvc.perform(put("/api/clientes/{clienteId}", anaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(anaJson.replace("\"Ana\"", "\"Ana María\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Ana María")))
                .andExpect(jsonPath("$.telefono", is("8095551000")));
    }

    @Test
    void validacionYDuplicadosDevuelvenErroresEstructurados() throws Exception {
        String invalidoJson = """
                {
                  "nombre": "",
                  "apellido": "",
                  "documentoIdentidad": "",
                  "correo": "correo-invalido",
                  "telefono": ""
                }
                """;

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidoJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.nombre").exists())
                .andExpect(jsonPath("$.fieldErrors.correo").exists());

        String validoJson = """
                {
                  "nombre": "Pedro",
                  "apellido": "Castillo",
                  "documentoIdentidad": "001-7778889-0",
                  "correo": "pedro@oriontek.do",
                  "telefono": "8095557788"
                }
                """;

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validoJson))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validoJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));

        // JSON malformado devuelve 400 estructurado
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{json-invalido"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        // Ruta inexistente devuelve 404 estructurado
        mockMvc.perform(get("/api/ruta-inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        // Actuator health responde UP
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));
    }
}
